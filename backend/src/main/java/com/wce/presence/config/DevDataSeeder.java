package com.wce.presence.config;
import com.wce.presence.entity.*; import com.wce.presence.repository.*; import org.springframework.beans.factory.annotation.Value; import org.springframework.boot.CommandLineRunner; import org.springframework.context.annotation.*; import org.springframework.security.crypto.password.PasswordEncoder; import java.security.*; import java.util.*;
/** Explicitly opt-in development fixtures. No demo password or gateway key is shipped. */
@Configuration @Profile("dev") public class DevDataSeeder {
 @Bean CommandLineRunner seedDevelopmentData(StudentRepository students,DeviceRepository devices,AssignmentRepository assignments,GatewayRepository gateways,FacultyRepository faculty,PasswordEncoder encoder,@Value("${FACULTY_EMAIL:}")String email,@Value("${FACULTY_PASSWORD:}")String password,@Value("${GATEWAY_ID:}")String gatewayId,@Value("${GATEWAY_API_KEY:}")String gatewayKey){return args->{
  if(students.count()==0){for(int n=1;n<=10;n++){String sid=String.format("DEV%03d",n),did=String.format("F0F0F0F0F0F0%04X",n);Student s=students.save(new Student(sid,"Development Student "+n,"Engineering",n<=5?"A":"B"));BleDevice d=devices.save(new BleDevice(did));assignments.save(new DeviceAssignment(d,s));}}
  if(!email.isBlank()&&!password.isBlank()&&faculty.findByEmail(email).isEmpty())faculty.save(new Faculty(email,encoder.encode(password),"FACULTY"));
  if(!gatewayId.isBlank()&&!gatewayKey.isBlank()&&!gateways.existsById(gatewayId))gateways.save(new Gateway(gatewayId,"Development Pi Gateway","Development only",sha256(gatewayKey)));
 };}
 private static String sha256(String value){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8)));}catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}}
}
