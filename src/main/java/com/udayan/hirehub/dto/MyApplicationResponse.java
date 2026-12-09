package com.udayan.hirehub.dto;

import java.time.LocalDateTime;

// One row of the candidate's "My Applications" page
public record MyApplicationResponse(
        Long applicationId,
        Long jobId,
        String jobTitle,
        String company,
        String location,
        String jobType,
        String salary,
        String coverLetter,
        LocalDateTime appliedAt) {
}
