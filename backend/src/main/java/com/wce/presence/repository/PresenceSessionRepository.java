package com.wce.presence.repository;
import com.wce.presence.entity.PresenceSession; import org.springframework.data.jpa.repository.*; import java.util.*;
public interface PresenceSessionRepository extends JpaRepository<PresenceSession,Long> {
 @Query("select s from PresenceSession s where s.device.id=:id and s.endedAt is null") Optional<PresenceSession> activeForDevice(String id);
 List<PresenceSession> findByEndedAtIsNull();
}
