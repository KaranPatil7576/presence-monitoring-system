package com.wce.presence.repository;
import com.wce.presence.entity.*; import org.springframework.data.jpa.repository.*; import java.util.*;
public interface AssignmentRepository extends JpaRepository<DeviceAssignment,Long> {
 @Query("select a from DeviceAssignment a where a.device.id=:id and a.unassignedAt is null") Optional<DeviceAssignment> activeForDevice(String id);
 @Query("select a from DeviceAssignment a where a.student.id=:id and a.unassignedAt is null") List<DeviceAssignment> activeForStudent(String id);
 List<DeviceAssignment> findByDeviceIdOrderByAssignedAtDesc(String id);
}
