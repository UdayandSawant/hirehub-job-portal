package com.udayan.hirehub.controller;

import com.udayan.hirehub.model.Job;
import com.udayan.hirehub.model.Role;
import com.udayan.hirehub.model.User;
import com.udayan.hirehub.service.AuthService;
import com.udayan.hirehub.service.JobService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;
    private final AuthService authService;

    public JobController(JobService jobService, AuthService authService) {
        this.jobService = jobService;
        this.authService = authService;
    }

    // Anyone can browse: GET /api/jobs  or  /api/jobs?title=java&location=pune
    @GetMapping
    public List<Job> getJobs(@RequestParam(required = false) String title,
                             @RequestParam(required = false) String location) {
        return jobService.search(title, location);
    }

    @GetMapping("/{id}")
    public Job getJob(@PathVariable Long id) {
        return jobService.getById(id);
    }

    // Recruiters only
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Job createJob(@Valid @RequestBody Job job, HttpSession session) {
        User recruiter = authService.requireRole(session, Role.RECRUITER);
        return jobService.create(job, recruiter);
    }

    // Recruiter who owns the job only
    @PutMapping("/{id}")
    public Job updateJob(@PathVariable Long id, @Valid @RequestBody Job job, HttpSession session) {
        User recruiter = authService.requireRole(session, Role.RECRUITER);
        return jobService.update(id, job, recruiter);
    }

    // Recruiter who owns the job only
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteJob(@PathVariable Long id, HttpSession session) {
        User recruiter = authService.requireRole(session, Role.RECRUITER);
        jobService.delete(id, recruiter);
    }
}
