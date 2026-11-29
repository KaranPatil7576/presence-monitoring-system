package com.wce.presence.entity;
import jakarta.persistence.*; import java.time.*;
@Entity @Table(name="class_sessions",indexes=@Index(name="idx_class_date_division",columnList="class_date,division"))
public class ClassSession {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,length=120) public String subject;
 @Column(nullable=false,length=24) public String subjectCode;
 @Column(nullable=false,length=20) public String division;
 @ManyToOne @JoinColumn(name="gateway_id") public Gateway gateway;
 @Column(name="class_date",nullable=false) public LocalDate date;
 @Column(name="scheduled_start",nullable=false) public Instant scheduledStart;
 @Column(name="scheduled_end",nullable=false) public Instant scheduledEnd;
 @Column(name="actual_start") public Instant actualStart;
 @Column(name="actual_end") public Instant actualEnd;
 @Column(nullable=false,length=20) public String status="SCHEDULED";
 public ClassSession(){}
}
