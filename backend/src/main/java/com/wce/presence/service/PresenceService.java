package com.wce.presence.service;
import org.springframework.scheduling.annotation.Scheduled;import com.wce.presence.entity.*; import com.wce.presence.repository.*; import org.springframework.beans.factory.annotation.Value; import org.springframework.messaging.simp.SimpMessagingTemplate; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.time.*; import java.util.*;
@Service public class PresenceService {
 private final DeviceRepository devices; private final GatewayRepository gateways; private final AssignmentRepository assignments; private final DevicePresenceRepository presences; private final PresenceSessionRepository sessions; private final PresenceEventRepository events; private final SimpMessagingTemplate ws;
 @Value("${app.presence.timeout-seconds:30}") long timeout;
 public PresenceService(DeviceRepository d,GatewayRepository g,AssignmentRepository a,DevicePresenceRepository p,PresenceSessionRepository s,PresenceEventRepository e,SimpMessagingTemplate w){devices=d;gateways=g;assignments=a;presences=p;sessions=s;events=e;ws=w;}
 public record Observation(String deviceId,String gatewayId,Instant observedAt,Integer rssi){}
 public record State(String studentId,String studentName,String deviceId,String status,String gatewayId,Instant lastSeenAt,Integer rssi){}
 @Transactional public void observe(Observation o){
  String id=o.deviceId().replace(":","").replace("-","").toUpperCase(Locale.ROOT); if(!id.matches("[0-9A-F]{16}")) throw new IllegalArgumentException("deviceId must be 16 hexadecimal characters");
  BleDevice d=devices.findLockedById(id).filter(x->x.active).orElse(null); Gateway g=gateways.findById(o.gatewayId()).filter(x->x.active).orElse(null); if(d==null||g==null)return;
  Instant t=o.observedAt()==null?Instant.now():o.observedAt(); if(t.isAfter(Instant.now().plusSeconds(60))||t.isBefore(Instant.now().minus(Duration.ofHours(24)))) throw new IllegalArgumentException("observedAt must be within the last 24 hours");
  DevicePresence p=presences.findByDeviceIdAndGatewayId(id,g.id).orElseGet(()->new DevicePresence(d,g,t,o.rssi())); if(t.isAfter(p.lastSeenAt)){p.lastSeenAt=t;p.rssi=o.rssi();} presences.save(p); if(!events.existsByDeviceIdAndGatewayIdAndObservedAt(id,g.id,t))events.save(new PresenceEvent(d,g,t,o.rssi())); g.lastSeenAt=Instant.now();gateways.save(g);
  if(assignments.activeForDevice(id).isEmpty())return;
  boolean wasPresent=sessions.activeForDevice(id).isPresent(); boolean nowPresent=presences.findByDeviceId(id).stream().anyMatch(x->x.lastSeenAt.isAfter(Instant.now().minusSeconds(timeout)));
  if(nowPresent&&!wasPresent){sessions.save(new PresenceSession(d,t));publish(d,"PRESENT",g,t,o.rssi());}
 }
 @Scheduled(fixedDelay = 5000)
@Transactional
public void expire() {
    Instant cutoff = Instant.now().minusSeconds(timeout);

    for (PresenceSession s : sessions.findByEndedAtIsNull()) {
        boolean alive = presences.findByDeviceId(s.device.id)
                .stream()
                .anyMatch(p -> p.lastSeenAt.isAfter(cutoff));

        if (!alive) {
            Instant last = presences.findByDeviceId(s.device.id)
                    .stream()
                    .map(p -> p.lastSeenAt)
                    .max(Instant::compareTo)
                    .orElse(cutoff);

            s.endedAt = last.plusSeconds(timeout);
            sessions.save(s);

            publish(s.device, "ABSENT", null, s.endedAt, null);
        }
    }
}
 public List<State> currentStates(){List<State> out=new ArrayList<>(); for(DeviceAssignment a:assignments.findAll().stream().filter(x->x.unassignedAt==null).toList()){List<DevicePresence> ps=presences.findByDeviceId(a.device.id);DevicePresence latest=ps.stream().max(Comparator.comparing(p->p.lastSeenAt)).orElse(null);boolean present=ps.stream().anyMatch(p->p.lastSeenAt.isAfter(Instant.now().minusSeconds(timeout)));out.add(new State(a.student.id,a.student.name,a.device.id,present?"PRESENT":"ABSENT",latest==null?null:latest.gateway.id,latest==null?null:latest.lastSeenAt,latest==null?null:latest.rssi));}return out;}
 private void publish(BleDevice d,String status,Gateway g,Instant at,Integer rssi){assignments.activeForDevice(d.id).ifPresent(a->ws.convertAndSend("/topic/presence",new State(a.student.id,a.student.name,d.id,status,g==null?null:g.id,at,rssi)));}
}
