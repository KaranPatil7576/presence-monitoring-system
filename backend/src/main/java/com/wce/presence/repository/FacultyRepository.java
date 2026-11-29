package com.wce.presence.repository;
import com.wce.presence.entity.Faculty; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface FacultyRepository extends JpaRepository<Faculty,Long> { Optional<Faculty> findByEmail(String email); }
