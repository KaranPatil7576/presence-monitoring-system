package com.wce.presence.entity;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="device_presence",uniqueConstraints=@UniqueConstraint(name="uq_presence_device_gateway",columnNames={"device_id","gateway_id"}),indexes=@Index(name="idx_presence_seen",columnList="last_seen_at"))
public class DevicePresence {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) @JoinColumn(name="device_id") public BleDevice device;
 @ManyToOne(optional=false) @JoinColumn(name="gateway_id") public Gateway gateway;
 @Column(name="last_seen_at",nullable=false) public Instant lastSeenAt;
 public Integer rssi;
 protected DevicePresence(){} public DevicePresence(BleDevice d,Gateway g,Instant t,Integer r){device=d;gateway=g;lastSeenAt=t;rssi=r;}
}
