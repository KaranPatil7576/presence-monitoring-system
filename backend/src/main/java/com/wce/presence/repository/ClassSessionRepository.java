package com.wce.presence.repository;
import com.wce.presence.entity.ClassSession; import org.springframework.data.jpa.repository.JpaRepository; import java.time.LocalDate; import java.util.List;
public interface ClassSessionRepository extends JpaRepository<ClassSession,Long> { List<ClassSession> findByDateBetweenOrderByScheduledStart(LocalDate from,LocalDate to); }
