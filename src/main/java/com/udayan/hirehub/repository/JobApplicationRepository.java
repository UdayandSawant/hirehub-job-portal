package com.udayan.hirehub.repository;

import com.udayan.hirehub.model.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    List<JobApplication> findByJobIdOrderByAppliedAtDesc(Long jobId);

    List<JobApplication> findByUserIdOrderByAppliedAtDesc(Long userId);

    boolean existsByJobIdAndUserId(Long jobId, Long userId);

    void deleteByJobId(Long jobId);
}
