package com.wce.presence.entity;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="presence_events",indexes={@Index(name="idx_event_observed",columnList="observed_at"),@Index(name="idx_event_device",columnList="device_id")},uniqueConstraints=@UniqueConstraint(name="uq_event_dedup",columnNames={"device_id","gateway_id","observed_at"}))
public class PresenceEvent {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) @JoinColumn(name="device_id") public BleDevice device;
 @ManyToOne(optional=false) @JoinColumn(name="gateway_id") public Gateway gateway;
 @Column(name="observed_at",nullable=false) public Instant observedAt;
 public Integer rssi;
 protected PresenceEvent(){} public PresenceEvent(BleDevice d,Gateway g,Instant t,Integer r){device=d;gateway=g;observedAt=t;rssi=r;}
}
