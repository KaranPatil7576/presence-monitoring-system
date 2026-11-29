package com.wce.presence.entity;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="gateways")
public class Gateway {
 @Id @Column(length=64) public String id;
 @Column(nullable=false,length=120) public String name;
 @Column(nullable=false,length=160) public String location;
 @Column(name="api_key_hash",nullable=false,length=64) public String apiKeyHash;
 @Column(name="last_seen_at") public Instant lastSeenAt;
 @Column(nullable=false) public boolean active=true;
 protected Gateway(){} public Gateway(String id,String name,String location,String keyHash){this.id=id;this.name=name;this.location=location;apiKeyHash=keyHash;}
}
