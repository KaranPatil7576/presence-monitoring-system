package com.wce.presence.entity;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="attendance",uniqueConstraints=@UniqueConstraint(name="uq_attendance_class_student",columnNames={"class_session_id","student_id"}))
public class Attendance {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) @JoinColumn(name="class_session_id") public ClassSession classSession;
 @ManyToOne(optional=false) @JoinColumn(name="student_id") public Student student;
 @Column(name="present_seconds",nullable=false) public long presentSeconds;
 @Column(name="first_entry_at") public Instant firstEntryAt;
 @Column(name="last_exit_at") public Instant lastExitAt;
 @Column(name="attendance_percent",nullable=false) public double attendancePercent;
 @Column(nullable=false,length=20) public String status;
 @Column(name="review_note",length=500) public String reviewNote;
 @Column(name="reviewed_at") public Instant reviewedAt;
 public Attendance(){}
}
