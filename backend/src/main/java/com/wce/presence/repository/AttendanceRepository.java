package com.wce.presence.repository;
import com.wce.presence.entity.Attendance; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface AttendanceRepository extends JpaRepository<Attendance,Long> { List<Attendance> findByClassSessionId(Long id); List<Attendance> findByStudentId(String id); }
