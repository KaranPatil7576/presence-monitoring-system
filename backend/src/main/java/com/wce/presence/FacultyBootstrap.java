
package com.wce.presence;

import com.wce.presence.entity.Faculty;
import com.wce.presence.repository.FacultyRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class FacultyBootstrap {

    @Bean
    CommandLineRunner createInitialFaculty(
            FacultyRepository repository,
            PasswordEncoder encoder) {

        return args -> {
            String email = "admin@wce.edu";
            String password = "Admin@123";

            if (repository.findByEmail(email).isEmpty()) {

                Faculty faculty = new Faculty(
                    email,
                    encoder.encode(password),
                    "FACULTY"
                );

                repository.save(faculty);

                System.out.println(
                    "Initial faculty account created successfully!"
                );
            } else {
                System.out.println(
                    "Faculty account already exists."
                );
            }
        };
    }
}
