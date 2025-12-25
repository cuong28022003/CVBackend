package com.cv.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CVDto {
    private UUID id;
    private String title;
    private String role;
    private LocalDateTime updatedAt;
    private String status;
    private Integer views;
}
