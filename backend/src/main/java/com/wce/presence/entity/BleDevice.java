package com.wce.presence.entity;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="devices")
public class BleDevice {
 @Id @Column(length=16) public String id;
 @Column(nullable=false) public boolean active=true;
 @Column(nullable=false) public Instant registeredAt=Instant.now();
 protected BleDevice(){} public BleDevice(String id){this.id=id;}
}
