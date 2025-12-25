package com.cv.repository;

import com.cv.entity.CV;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CVRepository extends JpaRepository<CV, UUID> {
    List<CV> findByUserId(UUID userId);

    List<CV> findByUserIdAndStatus(UUID userId, String status);

    List<CV> findByStatus(String status);
}
