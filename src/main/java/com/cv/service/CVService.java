package com.cv.service;

import com.cv.dto.CVDto;
import com.cv.dto.CreateCVRequest;
import com.cv.dto.UpdateCVRequest;
import com.cv.entity.CV;
import com.cv.entity.User;
import com.cv.repository.CVRepository;
import com.cv.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CVService {

    private final CVRepository cvRepository;
    private final UserRepository userRepository;

    public CVDto createCV(String email, CreateCVRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        CV cv = new CV();
        cv.setTitle(request.getTitle());
        cv.setRole(request.getRole());
        cv.setStatus(request.getStatus() != null ? request.getStatus() : "private");
        cv.setViews(0);
        cv.setUpdatedAt(LocalDateTime.now());
        cv.setUser(user);

        CV savedCV = cvRepository.save(cv);
        return mapToDto(savedCV);
    }

    public List<CVDto> getAllUserCVs(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<CV> cvs = cvRepository.findByUserId(user.getId());
        return cvs.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public CVDto getCVById(UUID cvId) {
        CV cv = cvRepository.findById(cvId)
                .orElseThrow(() -> new RuntimeException("CV not found"));
        return mapToDto(cv);
    }

    public List<CVDto> getCVsByUserId(UUID userId, String email) {
        // Kiểm tra: chỉ có thể xem CV của mình hoặc CV công khai của người khác
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getEmail().equals(email)) {
            // Xem tất cả CV của mình
            List<CV> cvs = cvRepository.findByUserId(userId);
            return cvs.stream().map(this::mapToDto).collect(Collectors.toList());
        } else {
            // Xem chỉ CV công khai của user khác
            List<CV> cvs = cvRepository.findByUserIdAndStatus(userId, "public");
            return cvs.stream().map(this::mapToDto).collect(Collectors.toList());
        }
    }

    public List<CVDto> getPublicCVs() {
        List<CV> cvs = cvRepository.findByStatus("public");
        return cvs.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public CVDto updateCV(UUID cvId, String email, UpdateCVRequest request) {
        CV cv = cvRepository.findById(cvId)
                .orElseThrow(() -> new RuntimeException("CV not found"));

        // Kiểm tra owner: CV phải thuộc về user đó
        if (!cv.getUser().getEmail().equals(email)) {
            throw new RuntimeException("Unauthorized: You can only update your own CVs");
        }

        if (request.getTitle() != null) {
            cv.setTitle(request.getTitle());
        }
        if (request.getRole() != null) {
            cv.setRole(request.getRole());
        }
        if (request.getStatus() != null) {
            cv.setStatus(request.getStatus());
        }
        cv.setUpdatedAt(LocalDateTime.now());

        CV updatedCV = cvRepository.save(cv);
        return mapToDto(updatedCV);
    }

    public void deleteCV(UUID cvId, String email) {
        CV cv = cvRepository.findById(cvId)
                .orElseThrow(() -> new RuntimeException("CV not found"));

        // Kiểm tra owner
        if (!cv.getUser().getEmail().equals(email)) {
            throw new RuntimeException("Unauthorized: You can only delete your own CVs");
        }

        cvRepository.deleteById(cvId);
    }

    public CVDto incrementViewCount(UUID cvId, String email) {
        CV cv = cvRepository.findById(cvId)
                .orElseThrow(() -> new RuntimeException("CV not found"));

        // Kiểm tra owner
        if (!cv.getUser().getEmail().equals(email)) {
            throw new RuntimeException("Unauthorized: Only CV owner can update view count");
        }

        cv.setViews(cv.getViews() + 1);
        CV updatedCV = cvRepository.save(cv);
        return mapToDto(updatedCV);
    }

    private CVDto mapToDto(CV cv) {
        return new CVDto(
                cv.getId(),
                cv.getTitle(),
                cv.getRole(),
                cv.getUpdatedAt(),
                cv.getStatus(),
                cv.getViews());
    }
}
