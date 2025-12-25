package com.cv.controller;

import com.cv.dto.CVDto;
import com.cv.dto.CreateCVRequest;
import com.cv.dto.UpdateCVRequest;
import com.cv.service.CVService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/cv")
@RequiredArgsConstructor
public class CVController {

    private final CVService cvService;

    @PostMapping
    public ResponseEntity<CVDto> createCV(@RequestBody CreateCVRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName(); // email từ JWT token
        CVDto cv = cvService.createCV(email, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(cv);
    }

    @GetMapping
    public ResponseEntity<List<CVDto>> getAllUserCVs() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        List<CVDto> cvs = cvService.getAllUserCVs(email);
        return ResponseEntity.ok(cvs);
    }

    @GetMapping("/{cvId}")
    public ResponseEntity<CVDto> getCVById(@PathVariable UUID cvId) {
        CVDto cv = cvService.getCVById(cvId);
        return ResponseEntity.ok(cv);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<CVDto>> getCVsByUserId(@PathVariable UUID userId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        List<CVDto> cvs = cvService.getCVsByUserId(userId, email);
        return ResponseEntity.ok(cvs);
    }

    @GetMapping("/public/all")
    public ResponseEntity<List<CVDto>> getPublicCVs() {
        List<CVDto> cvs = cvService.getPublicCVs();
        return ResponseEntity.ok(cvs);
    }

    @PutMapping("/{cvId}")
    public ResponseEntity<CVDto> updateCV(@PathVariable UUID cvId, @RequestBody UpdateCVRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName(); // email từ JWT token
        CVDto cv = cvService.updateCV(cvId, email, request);
        return ResponseEntity.ok(cv);
    }

    @DeleteMapping("/{cvId}")
    public ResponseEntity<Void> deleteCV(@PathVariable UUID cvId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        cvService.deleteCV(cvId, email);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{cvId}/view")
    public ResponseEntity<CVDto> incrementViewCount(@PathVariable UUID cvId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        CVDto cv = cvService.incrementViewCount(cvId, email);
        return ResponseEntity.ok(cv);
    }
}
