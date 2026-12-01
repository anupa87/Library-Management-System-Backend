package com.rest_api.fs14backend.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the first admin from ADMIN_EMAIL / ADMIN_PASSWORD, since public sign-up only creates users. */
@Component
public class AdminSeeder implements ApplicationRunner {

  private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final String email;
  private final String password;

  public AdminSeeder(
          UserRepository userRepository,
          PasswordEncoder passwordEncoder,
          @Value("${app.admin.email:}") String email,
          @Value("${app.admin.password:}") String password
  ) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.email = email;
    this.password = password;
  }

  @Override
  public void run(ApplicationArguments args) {
    if (email.isBlank() || password.isBlank() || userRepository.findByEmail(email) != null) {
      return;
    }
    userRepository.save(new User("Library", "Admin", email, passwordEncoder.encode(password), User.Role.ADMIN));
    log.info("Created admin account {}", email);
  }
}
