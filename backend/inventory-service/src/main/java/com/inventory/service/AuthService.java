package com.inventory.service;

import com.inventory.dto.AuthResponse;
import com.inventory.dto.LoginRequest;
import com.inventory.dto.RegisterRequest;
import com.inventory.dto.UserSummaryResponse;
import com.inventory.exception.DuplicateEmailException;
import com.inventory.exception.InvalidCredentialsException;
import com.inventory.model.Role;
import com.inventory.model.UserAccount;
import com.inventory.repository.UserAccountRepository;
import com.inventory.security.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailNotificationService emailNotificationService;

    public AuthService(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            EmailNotificationService emailNotificationService
    ) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.emailNotificationService = emailNotificationService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest registerRequest) {
        String normalizedEmail = UserAccount.normalizeEmail(registerRequest.email());
        if (userAccountRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateEmailException(normalizedEmail);
        }

        UserAccount newUser = userAccountRepository.save(new UserAccount(
                registerRequest.fullName(),
                normalizedEmail,
                passwordEncoder.encode(registerRequest.password()),
                registerRequest.organizationName(),
                Role.CUSTOMER,
                registerRequest.inventoryType()
        ));

        String emailStatus = emailNotificationService.sendRegistrationDetails(newUser);
        String token = jwtService.generateToken(newUser);
        log.info("Registered user email={} org='{}' vertical={} emailStatus={}",
                newUser.getEmail(), newUser.getOrganizationName(), newUser.getInventoryType(), emailStatus);
        return new AuthResponse(token, UserSummaryResponse.from(newUser), emailStatus);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest loginRequest) {
        String normalizedEmail = UserAccount.normalizeEmail(loginRequest.email());
        UserAccount user = userAccountRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(loginRequest.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        String token = jwtService.generateToken(user);
        log.info("User signed in email={} role={} vertical={}",
                user.getEmail(), user.getRole(), user.getInventoryType());
        return new AuthResponse(token, UserSummaryResponse.from(user), "NOT_APPLICABLE");
    }
}
