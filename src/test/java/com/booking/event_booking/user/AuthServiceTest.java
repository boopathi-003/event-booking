package com.booking.event_booking.user;

import com.booking.event_booking.common.ConflictException;
import com.booking.event_booking.common.InvalidRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    // Real BCrypt, but with the lowest strength (4) so the tests stay fast
    final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);

    @Mock UserRepository repository;
    @Mock TokenService tokenService;

    AuthService service;

    @BeforeEach
    void setUp() {
        service = new AuthService(repository, passwordEncoder, tokenService, Clock.systemUTC());
    }

    @Test
    void register_storesAHash_neverThePassword_andAlwaysACustomer() {
        when(repository.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

        User user = service.register(new RegisterRequest("Asha@Example.com", "correct-horse"));

        assertThat(user.getEmail()).isEqualTo("asha@example.com");
        assertThat(user.getPasswordHash()).doesNotContain("correct-horse").startsWith("$2");
        assertThat(user.getRole()).isEqualTo(Role.CUSTOMER);
    }

    @Test
    void register_takenEmail_isConflict() {
        when(repository.existsByEmail("asha@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.register(new RegisterRequest("asha@example.com", "correct-horse")))
                .isInstanceOf(ConflictException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void register_passwordOver72Bytes_isRejected() {
        String twentyEmojis = "\uD83D\uDD10".repeat(20);      // 40 chars, but 80 bytes

        assertThatThrownBy(() -> service.register(new RegisterRequest("asha@example.com", twentyEmojis)))
                .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void login_withTheRightPassword_givesAToken() {
        User asha = existingUser();
        TokenResponse token = new TokenResponse("abc", "Bearer", 3600);
        when(tokenService.createToken(asha)).thenReturn(token);

        assertThat(service.login(new LoginRequest("ASHA@example.com", "correct-horse"))).isEqualTo(token);
    }

    @Test
    void login_wrongPasswordAndUnknownEmail_failTheSameWay() {
        existingUser();
        when(repository.findByEmail("nobody@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(new LoginRequest("asha@example.com", "wrong")))
                .isInstanceOf(InvalidCredentialsException.class).hasMessage("Wrong email or password");
        assertThatThrownBy(() -> service.login(new LoginRequest("nobody@example.com", "correct-horse")))
                .isInstanceOf(InvalidCredentialsException.class).hasMessage("Wrong email or password");
        verifyNoInteractions(tokenService);
    }

    private User existingUser() {
        User asha = new User("asha@example.com", passwordEncoder.encode("correct-horse"), Role.CUSTOMER, LocalDateTime.now());
        when(repository.findByEmail("asha@example.com")).thenReturn(Optional.of(asha));
        return asha;
    }
}
