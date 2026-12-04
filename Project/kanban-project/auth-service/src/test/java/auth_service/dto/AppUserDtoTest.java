package auth_service.dto;

import auth_service.entity.AppUser;
import auth_service.entity.UserStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AppUserDtoTest {

    @Test
    void shouldConvertAppUserToDto() {
        AppUser user = new AppUser();
        user.setUsername("sabarish");
        user.setEmail("sabarish@example.com");
        user.setStatus(UserStatus.ACTIVE);

        AppUserDto dto = AppUserDto.from(user);

        assertEquals("sabarish", dto.username());
        assertEquals("sabarish@example.com", dto.email());
        assertEquals(UserStatus.ACTIVE, dto.status());
    }
}