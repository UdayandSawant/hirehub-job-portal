package com.udayan.hirehub.controller;

import com.udayan.hirehub.dto.MyApplicationResponse;
import com.udayan.hirehub.model.Role;
import com.udayan.hirehub.model.User;
import com.udayan.hirehub.service.AuthService;
import com.udayan.hirehub.service.JobApplicationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/my-applications")
public class MyApplicationsController {

    private final JobApplicationService applicationService;
    private final AuthService authService;

    public MyApplicationsController(JobApplicationService applicationService,
                                    AuthService authService) {
        this.applicationService = applicationService;
        this.authService = authService;
    }

    // Candidates only: the jobs I applied to
    @GetMapping
    public List<MyApplicationResponse> myApplications(HttpSession session) {
        User candidate = authService.requireRole(session, Role.CANDIDATE);
        return applicationService.getMyApplications(candidate);
    }
}
