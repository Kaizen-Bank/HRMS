package HRMS.app.dtos.response;

import java.time.LocalDateTime;
import java.util.List;

public record UserResponse(
        Long id,
        String username,
        boolean enabled,
        LocalDateTime lastLogin,
        List<String> roles
) {}
