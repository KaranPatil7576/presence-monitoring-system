package com.wce.presence.entity;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="presence_sessions",indexes=@Index(name="idx_session_device_start",columnList="device_id,started_at"))
public class PresenceSession {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) @JoinColumn(name="device_id") public BleDevice device;
 @Column(name="started_at",nullable=false) public Instant startedAt;
 @Column(name="ended_at") public Instant endedAt;
 protected PresenceSession(){} public PresenceSession(BleDevice d,Instant t){device=d;startedAt=t;}
}
