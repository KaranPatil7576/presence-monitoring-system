package com.wce.presence.entity;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="device_assignments",indexes=@Index(name="idx_assignment_student",columnList="student_id,assigned_at"))
public class DeviceAssignment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) @JoinColumn(name="device_id") public BleDevice device;
 @ManyToOne(optional=false) @JoinColumn(name="student_id") public Student student;
 @Column(name="assigned_at",nullable=false) public Instant assignedAt=Instant.now();
 @Column(name="unassigned_at") public Instant unassignedAt;
 protected DeviceAssignment(){} public DeviceAssignment(BleDevice d,Student s){device=d;student=s;}
}
