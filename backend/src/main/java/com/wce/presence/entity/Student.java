package com.wce.presence.entity;
import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="students", indexes=@Index(name="idx_student_group", columnList="department,division"))
public class Student {
 @Id @Column(length=32) public String id;
 @Column(nullable=false,length=120) public String name;
 @Column(nullable=false,length=120) public String department;
 @Column(nullable=false,length=20) public String division;
 @Column(nullable=false) public boolean active=true;
 @Column(nullable=false) public Instant createdAt=Instant.now();
 protected Student() {}
 public Student(String id,String name,String department,String division){this.id=id;this.name=name;this.department=department;this.division=division;}
}
