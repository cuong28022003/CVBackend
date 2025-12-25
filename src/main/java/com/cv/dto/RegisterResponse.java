package com.cv.dto;

import java.util.UUID;

public record RegisterResponse(
                UUID id,
                String fullName,
                String email,
                String phone,
                String location,
                String avatar) {
}
