package com.skillgap.config;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.skillgap.dao.SkillRepository;
import com.skillgap.dao.UserRepository;
import com.skillgap.entity.AppUser;
import com.skillgap.entity.Skill;
import com.skillgap.entity.enums.UserRole;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component 
@RequiredArgsConstructor 
@Slf4j 
public class InitAccountSeeder {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SkillRepository skillRepository;
    private static final Set<String> DEFAULT_DEMO_SKILLS = Set.of("Java", "Git", "SQL");

    @Value("${app.acc.admin.email}")
    private String adminEmail;

    @Value("${app.acc.admin.password}")
    private String adminPassword;

    @Value("${app.acc.demo-user.email}")
    private String demoUserEmail;

    @Value("${app.acc.demo-user.password}")
    private String demoUserPassword;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional 
    public void createInitialAccounts() {
        seedAdminAccount();
        seedDemoUserAccount();
    
    }

    private void seedAdminAccount() {
        
        if (userRepository.existsByEmail(adminEmail)) {
            log.info("Admin account already exists, skipping creation");
            return;
        }

        userRepository.save(new AppUser(adminEmail, passwordEncoder.encode(adminPassword), UserRole.ROLE_ADMIN));
        log.info("Default admin account created: {}", adminEmail);

    }

    private void seedDemoUserAccount() {

        if (userRepository.existsByEmail(demoUserEmail)) {
            log.info("Demo User account already exists, skipping creation");
            return;
        }

        AppUser demoUser = new AppUser(demoUserEmail, passwordEncoder.encode(demoUserPassword), UserRole.ROLE_USER);
        Set<Skill> initialSkills = skillRepository.findAllByNameInIgnoreCase(DEFAULT_DEMO_SKILLS)
                                                    .stream()
                                                    .collect(Collectors.toSet());

        demoUser.addSkills(initialSkills);
        
        userRepository.save(demoUser);
        log.info("Demo User account created: {} with {} initial skills", adminEmail, initialSkills.size());
    }

}
