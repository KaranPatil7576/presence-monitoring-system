package com.wce.presence.entity;
import jakarta.persistence.*;
@Entity @Table(name="faculty")
public class Faculty {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,unique=true,length=190) public String email;
 @Column(name="password_hash",nullable=false,length=100) public String passwordHash;
 @Column(nullable=false,length=30) public String role="FACULTY";
 @Column(nullable=false) public boolean active=true;
 protected Faculty(){} public Faculty(String e,String p,String r){email=e;passwordHash=p;role=r;}
}
