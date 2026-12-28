package com.booking.event_booking.user;

import com.booking.event_booking.common.ConflictException;
import com.booking.event_booking.common.InvalidRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final int BCRYPT_MAX_BYTES = 72;

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final Clock clock;
    private final String dummyHash;

    public AuthService(UserRepository repository, PasswordEncoder passwordEncoder, TokenService tokenService, Clock clock) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.clock = clock;
        this.dummyHash = passwordEncoder.encode("nobody has this password");
    }

    public User register(RegisterRequest request) {
        // @Size counts characters, BCrypt counts bytes (an emoji is 4)
        if (request.password().getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            throw new InvalidRequestException("The password is too long");
        }
        String email = normalize(request.email());
        if (repository.existsByEmail(email)) {
            throw emailTaken();
        }
        User user = new User(email, passwordEncoder.encode(request.password()), Role.CUSTOMER, LocalDateTime.now(clock));
        try {
            return repository.save(user);
        } catch (DataIntegrityViolationException e) {        // two registrations at once: the UNIQUE rule decides
            throw emailTaken();
        }
    }

    public TokenResponse login(LoginRequest request) {
        Optional<User> user = repository.findByEmail(normalize(request.email()));
        // Check a dummy hash for an unknown email, so both failures take equally long.
        String hash = user.map(User::getPasswordHash).orElse(dummyHash);
        boolean passwordMatches = passwordEncoder.matches(request.password(), hash);

        if (user.isEmpty() || !passwordMatches) {
            // WARN: harmless once, but hundreds in a row mean someone is guessing passwords. No email, no password.
            log.warn("Login failed ({})", user.isEmpty() ? "unknown email" : "wrong password for user " + user.get().getId());
            throw new InvalidCredentialsException();
        }
        return tokenService.createToken(user.get());
    }

    private static String normalize(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private static ConflictException emailTaken() {
        return new ConflictException("This email is already registered");
    }
}
