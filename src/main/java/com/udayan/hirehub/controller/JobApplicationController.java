package com.udayan.hirehub.controller;

import com.udayan.hirehub.model.JobApplication;
import com.udayan.hirehub.model.Role;
import com.udayan.hirehub.model.User;
import com.udayan.hirehub.service.AuthService;
import com.udayan.hirehub.service.JobApplicationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs/{jobId}/applications")
public class JobApplicationController {

    private final JobApplicationService applicationService;
    private final AuthService authService;

    public JobApplicationController(JobApplicationService applicationService,
                                    AuthService authService) {
        this.applicationService = applicationService;
        this.authService = authService;
    }

    // Candidates only: apply to a job
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JobApplication apply(@PathVariable Long jobId,
                                @RequestBody JobApplication body,
                                HttpSession session) {
        User candidate = authService.requireRole(session, Role.CANDIDATE);
        return applicationService.apply(jobId, body, candidate);
    }

    // Recruiter who owns the job only: see the applicants
    @GetMapping
    public List<JobApplication> getApplications(@PathVariable Long jobId, HttpSession session) {
        User recruiter = authService.requireRole(session, Role.RECRUITER);
        return applicationService.getApplicationsForJob(jobId, recruiter);
    }
}
