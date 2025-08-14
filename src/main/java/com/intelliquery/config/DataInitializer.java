package com.intelliquery.config;

import com.intelliquery.models.Role;
import com.intelliquery.models.User;
import com.intelliquery.repositories.RoleRepository;
import com.intelliquery.repositories.UserRepository;
import com.intelliquery.services.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final PasswordEncoder passwordEncoder;

    @Bean
    ApplicationRunner init(RoleRepository roleRepo,
                           UserRepository userRepo,
                           DocumentService documentService) {
        return args -> {
            Role userRole = roleRepo.findByName("ROLE_USER")
                    .orElseGet(() -> roleRepo.save(new Role(null, "ROLE_USER")));
            Role adminRole = roleRepo.findByName("ROLE_ADMIN")
                    .orElseGet(() -> roleRepo.save(new Role(null, "ROLE_ADMIN")));

            Optional<User> admin = userRepo.findByUsername("admin");
            if (admin.isEmpty()) {
                User u = new User();
                u.setUsername("admin");
                u.setPassword(passwordEncoder.encode("password"));
                u.setRoles(Set.of(adminRole, userRole));
                userRepo.save(u);
            }

            // Ingest PDFs at startup (if any under classpath:/docs)
            documentService.ingestPdfs();
        };
    }
}
