package com.cv.dto;

public record LoginResponse(
                UserDto user,
                String token) {
}
