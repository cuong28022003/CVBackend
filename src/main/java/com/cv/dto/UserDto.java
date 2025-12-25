package com.cv.dto;

import java.util.UUID;

public record UserDto(
                UUID id,
                String email,
                String fullName,
                String phone,
                String location,
                String avatar) {
}
