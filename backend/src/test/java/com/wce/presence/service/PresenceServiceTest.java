package com.wce.presence.service;

import com.wce.presence.entity.*;
import com.wce.presence.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import java.time.Instant;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PresenceServiceTest {
 @Test void rejectsMalformedHardwareIdBeforeDatabaseWrites(){
  DeviceRepository devices=mock(DeviceRepository.class); PresenceService s=new PresenceService(devices,mock(GatewayRepository.class),mock(AssignmentRepository.class),mock(DevicePresenceRepository.class),mock(PresenceSessionRepository.class),mock(PresenceEventRepository.class),mock(SimpMessagingTemplate.class));
  assertThrows(IllegalArgumentException.class,()->s.observe(new PresenceService.Observation("not-a-tag","RPI1",Instant.now(),-50)));
  verifyNoInteractions(devices);
 }
 @Test void ignoresUnknownDevicesWithoutCreatingPresence(){
  DeviceRepository devices=mock(DeviceRepository.class); when(devices.findLockedById("0123456789ABCDEF")).thenReturn(Optional.empty()); DevicePresenceRepository presences=mock(DevicePresenceRepository.class);
  PresenceService s=new PresenceService(devices,mock(GatewayRepository.class),mock(AssignmentRepository.class),presences,mock(PresenceSessionRepository.class),mock(PresenceEventRepository.class),mock(SimpMessagingTemplate.class));
  assertDoesNotThrow(()->s.observe(new PresenceService.Observation("0123456789abcdef","RPI1",Instant.now(),-52)));
  verifyNoInteractions(presences);
 }
}
