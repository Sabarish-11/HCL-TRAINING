package auth_service.dto;

import auth_service.entity.AppUser;
import auth_service.entity.UserStatus;

public record AppUserDto(
        Long id,
        String username,
        String email,
        UserStatus status
) {
    public static AppUserDto from(AppUser user) {
        return new AppUserDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getStatus()
        );
    }
}