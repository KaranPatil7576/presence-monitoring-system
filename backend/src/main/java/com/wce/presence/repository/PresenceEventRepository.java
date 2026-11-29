package com.wce.presence.repository;
import com.wce.presence.entity.PresenceEvent; import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
public interface PresenceEventRepository extends JpaRepository<PresenceEvent,Long> { boolean existsByDeviceIdAndGatewayIdAndObservedAt(String deviceId,String gatewayId,Instant observedAt); }
