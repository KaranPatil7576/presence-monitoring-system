package com.wce.presence.scheduler;
import com.wce.presence.service.PresenceService; import org.springframework.scheduling.annotation.Scheduled; import org.springframework.stereotype.Component;
@Component public class PresenceTimeoutScheduler { private final PresenceService presence; public PresenceTimeoutScheduler(PresenceService p){presence=p;} @Scheduled(fixedDelayString="${app.presence.expiry-check-ms:5000}") public void expire(){presence.expire();} }
