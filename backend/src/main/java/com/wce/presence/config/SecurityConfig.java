package com.wce.presence.config;
import com.wce.presence.repository.FacultyRepository; import org.springframework.context.annotation.*; import org.springframework.security.config.Customizer; import org.springframework.security.config.annotation.web.builders.HttpSecurity; import org.springframework.security.core.userdetails.*; import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean UserDetailsService userDetailsService(FacultyRepository repo){return email->repo.findByEmail(email).filter(f->f.active).map(f->User.withUsername(f.email).password(f.passwordHash).roles(f.role).build()).orElseThrow(()->new UsernameNotFoundException("Faculty account not found"));}
 @Bean SecurityFilterChain filterChain(HttpSecurity http) throws Exception {return http.csrf(c->c.disable()).cors(Customizer.withDefaults()).authorizeHttpRequests(a->a.requestMatchers("/api/v1/observations","/ws/**","/actuator/health").permitAll().anyRequest().authenticated()).httpBasic(Customizer.withDefaults()).build();}
}
