package com.cv.dto;

public record UpdateUserRequest(
        String fullName,
        String phone,
        String location,
        String avatar) {
}
