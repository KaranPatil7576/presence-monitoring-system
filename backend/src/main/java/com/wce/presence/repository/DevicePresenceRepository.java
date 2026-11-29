package com.wce.presence.repository;
import com.wce.presence.entity.*; import org.springframework.data.jpa.repository.*; import java.time.Instant; import java.util.*;
public interface DevicePresenceRepository extends JpaRepository<DevicePresence,Long> {
 Optional<DevicePresence> findByDeviceIdAndGatewayId(String device,String gateway);
 List<DevicePresence> findByDeviceId(String device);
 @Query("select p from DevicePresence p where p.lastSeenAt < :cutoff") List<DevicePresence> stale(Instant cutoff);
}
