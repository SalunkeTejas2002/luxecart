package com.luxecart.auth.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponse {

    private UUID id;
    private String email;
    private boolean emailVerified;
    private List<String> roles;
    private Instant createdAt;
}
