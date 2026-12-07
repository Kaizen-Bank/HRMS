package HRMS.app.dtos.response;

import java.util.List;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds,
        Long userId, List<String> roles) {

}
