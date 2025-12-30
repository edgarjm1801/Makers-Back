package com.banco.prestamos.infrastructure.persistence.mapper;

import com.banco.prestamos.domain.model.User;
import com.banco.prestamos.infrastructure.persistence.entity.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("UserMapper Tests")
class UserMapperTest {

    private UserMapper userMapper;

    @BeforeEach
    void setUp() {
        userMapper = new UserMapper();
    }

    @Nested
    @DisplayName("toDomain Tests")
    class ToDomainTests {

        @Test
        @DisplayName("Should map client entity to domain correctly")
        void shouldMapClientEntityToDomain_whenValidEntity() {
            // Arrange
            LocalDateTime now = LocalDateTime.now();
            UserEntity entity = UserEntity.builder()
                    .id(1L)
                    .username("testuser")
                    .password("encodedPassword123")
                    .email("test@example.com")
                    .fullName("Test User")
                    .role(UserEntity.RoleType.CLIENTE)
                    .createdAt(now)
                    .updatedAt(now)
                    .build();

            // Act
            User domain = userMapper.toDomain(entity);

            // Assert
            assertThat(domain).isNotNull();
            assertThat(domain.getId()).isEqualTo(1L);
            assertThat(domain.getUsername()).isEqualTo("testuser");
            assertThat(domain.getPassword()).isEqualTo("encodedPassword123");
            assertThat(domain.getEmail()).isEqualTo("test@example.com");
            assertThat(domain.getFullName()).isEqualTo("Test User");
            assertThat(domain.getRole()).isEqualTo(User.Role.CLIENTE);
            assertThat(domain.getCreatedAt()).isEqualTo(now);
            assertThat(domain.getUpdatedAt()).isEqualTo(now);
        }

        @Test
        @DisplayName("Should map admin entity to domain correctly")
        void shouldMapAdminEntityToDomain_whenValidEntity() {
            // Arrange
            UserEntity entity = UserEntity.builder()
                    .id(2L)
                    .username("admin")
                    .password("encodedPassword456")
                    .email("admin@example.com")
                    .fullName("Admin User")
                    .role(UserEntity.RoleType.ADMINISTRADOR)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            // Act
            User domain = userMapper.toDomain(entity);

            // Assert
            assertThat(domain).isNotNull();
            assertThat(domain.getRole()).isEqualTo(User.Role.ADMINISTRADOR);
        }

        @Test
        @DisplayName("Should return null when entity is null")
        void shouldReturnNull_whenEntityIsNull() {
            // Arrange
            UserEntity entity = null;

            // Act
            User domain = userMapper.toDomain(entity);

            // Assert
            assertThat(domain).isNull();
        }
    }

    @Nested
    @DisplayName("toEntity Tests")
    class ToEntityTests {

        @Test
        @DisplayName("Should map client domain to entity correctly")
        void shouldMapClientDomainToEntity_whenValidDomain() {
            // Arrange
            LocalDateTime now = LocalDateTime.now();
            User domain = User.builder()
                    .id(1L)
                    .username("testuser")
                    .password("encodedPassword123")
                    .email("test@example.com")
                    .fullName("Test User")
                    .role(User.Role.CLIENTE)
                    .createdAt(now)
                    .updatedAt(now)
                    .build();

            // Act
            UserEntity entity = userMapper.toEntity(domain);

            // Assert
            assertThat(entity).isNotNull();
            assertThat(entity.getId()).isEqualTo(1L);
            assertThat(entity.getUsername()).isEqualTo("testuser");
            assertThat(entity.getPassword()).isEqualTo("encodedPassword123");
            assertThat(entity.getEmail()).isEqualTo("test@example.com");
            assertThat(entity.getFullName()).isEqualTo("Test User");
            assertThat(entity.getRole()).isEqualTo(UserEntity.RoleType.CLIENTE);
            assertThat(entity.getCreatedAt()).isEqualTo(now);
            assertThat(entity.getUpdatedAt()).isEqualTo(now);
        }

        @Test
        @DisplayName("Should map admin domain to entity correctly")
        void shouldMapAdminDomainToEntity_whenValidDomain() {
            // Arrange
            User domain = User.builder()
                    .id(2L)
                    .username("admin")
                    .password("encodedPassword456")
                    .email("admin@example.com")
                    .fullName("Admin User")
                    .role(User.Role.ADMINISTRADOR)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            // Act
            UserEntity entity = userMapper.toEntity(domain);

            // Assert
            assertThat(entity).isNotNull();
            assertThat(entity.getRole()).isEqualTo(UserEntity.RoleType.ADMINISTRADOR);
        }

        @Test
        @DisplayName("Should return null when domain is null")
        void shouldReturnNull_whenDomainIsNull() {
            // Arrange
            User domain = null;

            // Act
            UserEntity entity = userMapper.toEntity(domain);

            // Assert
            assertThat(entity).isNull();
        }
    }

    @Nested
    @DisplayName("Bidirectional Mapping Tests")
    class BidirectionalMappingTests {

        @Test
        @DisplayName("Should maintain data integrity in round-trip conversion")
        void shouldMaintainDataIntegrity_whenRoundTripConversion() {
            // Arrange
            LocalDateTime createdAt = LocalDateTime.of(2025, 12, 30, 10, 0);
            LocalDateTime updatedAt = LocalDateTime.of(2025, 12, 30, 11, 0);

            User originalDomain = User.builder()
                    .id(1L)
                    .username("testuser")
                    .password("encodedPassword123")
                    .email("test@example.com")
                    .fullName("Test User")
                    .role(User.Role.CLIENTE)
                    .createdAt(createdAt)
                    .updatedAt(updatedAt)
                    .build();

            // Act
            UserEntity entity = userMapper.toEntity(originalDomain);
            User resultDomain = userMapper.toDomain(entity);

            // Assert
            assertThat(resultDomain).isNotNull();
            assertThat(resultDomain.getId()).isEqualTo(originalDomain.getId());
            assertThat(resultDomain.getUsername()).isEqualTo(originalDomain.getUsername());
            assertThat(resultDomain.getPassword()).isEqualTo(originalDomain.getPassword());
            assertThat(resultDomain.getEmail()).isEqualTo(originalDomain.getEmail());
            assertThat(resultDomain.getFullName()).isEqualTo(originalDomain.getFullName());
            assertThat(resultDomain.getRole()).isEqualTo(originalDomain.getRole());
            assertThat(resultDomain.getCreatedAt()).isEqualTo(originalDomain.getCreatedAt());
            assertThat(resultDomain.getUpdatedAt()).isEqualTo(originalDomain.getUpdatedAt());
        }
    }
}

