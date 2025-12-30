package com.banco.prestamos.application.service;

import com.banco.prestamos.application.dto.AuthResponse;
import com.banco.prestamos.application.dto.LoginRequest;
import com.banco.prestamos.application.dto.RegisterRequest;
import com.banco.prestamos.domain.exception.ResourceNotFoundException;
import com.banco.prestamos.domain.exception.UserAlreadyExistsException;
import com.banco.prestamos.domain.model.User;
import com.banco.prestamos.domain.port.out.UserRepositoryPort;
import com.banco.prestamos.infrastructure.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Tests")
class AuthServiceTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest validClientRegisterRequest;
    private RegisterRequest validAdminRegisterRequest;
    private LoginRequest validLoginRequest;
    private User savedClientUser;
    private User savedAdminUser;

    @BeforeEach
    void setUp() {
        validClientRegisterRequest = RegisterRequest.builder()
                .username("testuser")
                .password("password123")
                .email("test@example.com")
                .fullName("Test User")
                .build();

        validAdminRegisterRequest = RegisterRequest.builder()
                .username("admin")
                .password("admin123")
                .email("admin@example.com")
                .fullName("Admin User")
                .build();

        validLoginRequest = LoginRequest.builder()
                .username("testuser")
                .password("password123")
                .build();

        savedClientUser = User.builder()
                .id(1L)
                .username("testuser")
                .password("encodedPassword")
                .email("test@example.com")
                .fullName("Test User")
                .role(User.Role.CLIENTE)
                .build();

        savedAdminUser = User.builder()
                .id(2L)
                .username("admin")
                .password("encodedPassword")
                .email("admin@example.com")
                .fullName("Admin User")
                .role(User.Role.ADMINISTRADOR)
                .build();
    }

    @Nested
    @DisplayName("Register Tests")
    class RegisterTests {

        @Test
        @DisplayName("Should register client successfully when valid request")
        void shouldRegisterClient_whenValidRequest() {
            // Arrange
            when(userRepositoryPort.existsByUsername("testuser")).thenReturn(false);
            when(userRepositoryPort.existsByEmail("test@example.com")).thenReturn(false);
            when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
            when(userRepositoryPort.save(any(User.class))).thenReturn(savedClientUser);
            when(jwtService.generateToken(any(UserDetails.class), anyString())).thenReturn("jwt.token.here");

            // Act
            AuthResponse response = authService.register(validClientRegisterRequest);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getUsername()).isEqualTo("testuser");
            assertThat(response.getRole()).isEqualTo("CLIENTE");
            assertThat(response.getToken()).isEqualTo("jwt.token.here");
            assertThat(response.getFullName()).isEqualTo("Test User");

            verify(userRepositoryPort).existsByUsername("testuser");
            verify(userRepositoryPort).existsByEmail("test@example.com");
            verify(passwordEncoder).encode("password123");
            verify(userRepositoryPort).save(any(User.class));
            verify(jwtService).generateToken(any(UserDetails.class), eq("CLIENTE"));
        }

        @Test
        @DisplayName("Should register admin successfully when username contains 'admin'")
        void shouldRegisterAdmin_whenUsernameContainsAdmin() {
            // Arrange
            when(userRepositoryPort.existsByUsername("admin")).thenReturn(false);
            when(userRepositoryPort.existsByEmail("admin@example.com")).thenReturn(false);
            when(passwordEncoder.encode("admin123")).thenReturn("encodedPassword");
            when(userRepositoryPort.save(any(User.class))).thenReturn(savedAdminUser);
            when(jwtService.generateToken(any(UserDetails.class), anyString())).thenReturn("jwt.token.here");

            // Act
            AuthResponse response = authService.register(validAdminRegisterRequest);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getUsername()).isEqualTo("admin");
            assertThat(response.getRole()).isEqualTo("ADMINISTRADOR");
            assertThat(response.getToken()).isNotNull();

            verify(jwtService).generateToken(any(UserDetails.class), eq("ADMINISTRADOR"));
        }

        @Test
        @DisplayName("Should throw UserAlreadyExistsException when username exists")
        void shouldThrowException_whenUsernameExists() {
            // Arrange
            when(userRepositoryPort.existsByUsername("testuser")).thenReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> authService.register(validClientRegisterRequest))
                    .isInstanceOf(UserAlreadyExistsException.class)
                    .hasMessage("El nombre de usuario ya existe");

            verify(userRepositoryPort).existsByUsername("testuser");
            verify(userRepositoryPort, never()).existsByEmail(anyString());
            verify(userRepositoryPort, never()).save(any(User.class));
        }

        @Test
        @DisplayName("Should throw UserAlreadyExistsException when email exists")
        void shouldThrowException_whenEmailExists() {
            // Arrange
            when(userRepositoryPort.existsByUsername("testuser")).thenReturn(false);
            when(userRepositoryPort.existsByEmail("test@example.com")).thenReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> authService.register(validClientRegisterRequest))
                    .isInstanceOf(UserAlreadyExistsException.class)
                    .hasMessage("El email ya está registrado");

            verify(userRepositoryPort).existsByUsername("testuser");
            verify(userRepositoryPort).existsByEmail("test@example.com");
            verify(userRepositoryPort, never()).save(any(User.class));
        }

        @Test
        @DisplayName("Should encode password before saving user")
        void shouldEncodePassword_beforeSavingUser() {
            // Arrange
            when(userRepositoryPort.existsByUsername("testuser")).thenReturn(false);
            when(userRepositoryPort.existsByEmail("test@example.com")).thenReturn(false);
            when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
            when(userRepositoryPort.save(any(User.class))).thenAnswer(invocation -> {
                User user = invocation.getArgument(0);
                assertThat(user.getPassword()).isEqualTo("encodedPassword");
                return savedClientUser;
            });
            when(jwtService.generateToken(any(UserDetails.class), anyString())).thenReturn("jwt.token.here");

            // Act
            authService.register(validClientRegisterRequest);

            // Assert
            verify(passwordEncoder).encode("password123");
        }

        @Test
        @DisplayName("Should assign CLIENTE role when username does not contain 'admin'")
        void shouldAssignClientRole_whenUsernameDoesNotContainAdmin() {
            // Arrange
            RegisterRequest request = RegisterRequest.builder()
                    .username("regularuser")
                    .password("password123")
                    .email("user@example.com")
                    .fullName("Regular User")
                    .build();

            when(userRepositoryPort.existsByUsername("regularuser")).thenReturn(false);
            when(userRepositoryPort.existsByEmail("user@example.com")).thenReturn(false);
            when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
            when(userRepositoryPort.save(any(User.class))).thenAnswer(invocation -> {
                User user = invocation.getArgument(0);
                assertThat(user.getRole()).isEqualTo(User.Role.CLIENTE);
                return user;
            });
            when(jwtService.generateToken(any(UserDetails.class), anyString())).thenReturn("jwt.token.here");

            // Act
            authService.register(request);

            // Assert
            verify(userRepositoryPort).save(any(User.class));
        }

        @Test
        @DisplayName("Should assign ADMINISTRADOR role when username contains 'admin' in uppercase")
        void shouldAssignAdminRole_whenUsernameContainsAdminInUppercase() {
            // Arrange
            RegisterRequest request = RegisterRequest.builder()
                    .username("ADMIN123")
                    .password("password123")
                    .email("admin123@example.com")
                    .fullName("Admin User 123")
                    .build();

            when(userRepositoryPort.existsByUsername("ADMIN123")).thenReturn(false);
            when(userRepositoryPort.existsByEmail("admin123@example.com")).thenReturn(false);
            when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
            when(userRepositoryPort.save(any(User.class))).thenAnswer(invocation -> {
                User user = invocation.getArgument(0);
                assertThat(user.getRole()).isEqualTo(User.Role.ADMINISTRADOR);
                return user;
            });
            when(jwtService.generateToken(any(UserDetails.class), anyString())).thenReturn("jwt.token.here");

            // Act
            authService.register(request);

            // Assert
            verify(userRepositoryPort).save(any(User.class));
        }
    }

    @Nested
    @DisplayName("Login Tests")
    class LoginTests {

        @Test
        @DisplayName("Should login successfully when valid credentials")
        void shouldLogin_whenValidCredentials() {
            // Arrange
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(null);
            when(userRepositoryPort.findByUsername("testuser")).thenReturn(Optional.of(savedClientUser));
            when(jwtService.generateToken(any(UserDetails.class), anyString())).thenReturn("jwt.token.here");

            // Act
            AuthResponse response = authService.login(validLoginRequest);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getUsername()).isEqualTo("testuser");
            assertThat(response.getRole()).isEqualTo("CLIENTE");
            assertThat(response.getToken()).isEqualTo("jwt.token.here");
            assertThat(response.getFullName()).isEqualTo("Test User");

            verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
            verify(userRepositoryPort).findByUsername("testuser");
            verify(jwtService).generateToken(any(UserDetails.class), eq("CLIENTE"));
        }

        @Test
        @DisplayName("Should throw BadCredentialsException when invalid password")
        void shouldThrowException_whenInvalidPassword() {
            // Arrange
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenThrow(new BadCredentialsException("Bad credentials"));

            // Act & Assert
            assertThatThrownBy(() -> authService.login(validLoginRequest))
                    .isInstanceOf(BadCredentialsException.class)
                    .hasMessage("Bad credentials");

            verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
            verify(userRepositoryPort, never()).findByUsername(anyString());
            verify(jwtService, never()).generateToken(any(), anyString());
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when user not found after authentication")
        void shouldThrowException_whenUserNotFoundAfterAuth() {
            // Arrange
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(null);
            when(userRepositoryPort.findByUsername("testuser")).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> authService.login(validLoginRequest))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("Usuario no encontrado");

            verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
            verify(userRepositoryPort).findByUsername("testuser");
            verify(jwtService, never()).generateToken(any(), anyString());
        }

        @Test
        @DisplayName("Should generate JWT token with correct role")
        void shouldGenerateToken_withCorrectRole() {
            // Arrange
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(null);
            when(userRepositoryPort.findByUsername("testuser")).thenReturn(Optional.of(savedClientUser));
            when(jwtService.generateToken(any(UserDetails.class), anyString())).thenReturn("jwt.token.here");

            // Act
            authService.login(validLoginRequest);

            // Assert
            verify(jwtService).generateToken(any(UserDetails.class), eq("CLIENTE"));
        }

        @Test
        @DisplayName("Should authenticate admin user successfully")
        void shouldAuthenticateAdmin_successfully() {
            // Arrange
            LoginRequest adminLogin = LoginRequest.builder()
                    .username("admin")
                    .password("admin123")
                    .build();

            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(null);
            when(userRepositoryPort.findByUsername("admin")).thenReturn(Optional.of(savedAdminUser));
            when(jwtService.generateToken(any(UserDetails.class), anyString())).thenReturn("admin.jwt.token");

            // Act
            AuthResponse response = authService.login(adminLogin);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getUsername()).isEqualTo("admin");
            assertThat(response.getRole()).isEqualTo("ADMINISTRADOR");
            assertThat(response.getToken()).isEqualTo("admin.jwt.token");

            verify(jwtService).generateToken(any(UserDetails.class), eq("ADMINISTRADOR"));
        }
    }

    @Nested
    @DisplayName("Integration Tests")
    class IntegrationTests {

        @Test
        @DisplayName("Should register and login user in sequence")
        void shouldRegisterAndLogin_inSequence() {
            // Arrange - Register
            when(userRepositoryPort.existsByUsername("testuser")).thenReturn(false);
            when(userRepositoryPort.existsByEmail("test@example.com")).thenReturn(false);
            when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
            when(userRepositoryPort.save(any(User.class))).thenReturn(savedClientUser);
            when(jwtService.generateToken(any(UserDetails.class), anyString())).thenReturn("register.token");

            // Act - Register
            AuthResponse registerResponse = authService.register(validClientRegisterRequest);

            // Assert - Register
            assertThat(registerResponse.getUsername()).isEqualTo("testuser");

            // Arrange - Login
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(null);
            when(userRepositoryPort.findByUsername("testuser")).thenReturn(Optional.of(savedClientUser));
            when(jwtService.generateToken(any(UserDetails.class), anyString())).thenReturn("login.token");

            // Act - Login
            AuthResponse loginResponse = authService.login(validLoginRequest);

            // Assert - Login
            assertThat(loginResponse.getUsername()).isEqualTo("testuser");
            assertThat(loginResponse.getToken()).isEqualTo("login.token");
        }
    }
}

