package com.wce.presence.repository;
import com.wce.presence.entity.BleDevice; import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.jpa.repository.Lock; import org.springframework.data.jpa.repository.Query; import jakarta.persistence.LockModeType; import java.util.Optional;
public interface DeviceRepository extends JpaRepository<BleDevice,String> {
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select d from BleDevice d where d.id=:id") Optional<BleDevice> findLockedById(String id);
}
