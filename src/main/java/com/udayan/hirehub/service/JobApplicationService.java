package com.udayan.hirehub.service;

import com.udayan.hirehub.dto.MyApplicationResponse;
import com.udayan.hirehub.model.Job;
import com.udayan.hirehub.model.JobApplication;
import com.udayan.hirehub.model.User;
import com.udayan.hirehub.repository.JobApplicationRepository;
import com.udayan.hirehub.repository.JobRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class JobApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final JobService jobService;

    public JobApplicationService(JobApplicationRepository applicationRepository,
                                 JobRepository jobRepository,
                                 JobService jobService) {
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.jobService = jobService;
    }

    /** A candidate applies to a job (only once per job). */
    public JobApplication apply(Long jobId, JobApplication request, User candidate) {
        jobService.getById(jobId); // 404 if the job doesn't exist

        if (applicationRepository.existsByJobIdAndUserId(jobId, candidate.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "You have already applied for this job");
        }

        JobApplication application = new JobApplication();
        application.setJobId(jobId);
        application.setUserId(candidate.getId());
        application.setApplicantName(candidate.getName());
        application.setEmail(candidate.getEmail());
        application.setPhone(request.getPhone());
        application.setCoverLetter(request.getCoverLetter());
        return applicationRepository.save(application);
    }

    /** A recruiter views the applicants of one of their own jobs. */
    public List<JobApplication> getApplicationsForJob(Long jobId, User recruiter) {
        Job job = jobService.getById(jobId);
        jobService.ensureOwner(job, recruiter);
        return applicationRepository.findByJobIdOrderByAppliedAtDesc(jobId);
    }

    /** A candidate views every job they applied to. */
    public List<MyApplicationResponse> getMyApplications(User candidate) {
        List<JobApplication> applications =
                applicationRepository.findByUserIdOrderByAppliedAtDesc(candidate.getId());

        List<Long> jobIds = applications.stream().map(JobApplication::getJobId).distinct().toList();
        Map<Long, Job> jobsById = jobRepository.findAllById(jobIds).stream()
                .collect(Collectors.toMap(Job::getId, Function.identity()));

        return applications.stream()
                .filter(a -> jobsById.containsKey(a.getJobId()))
                .map(a -> {
                    Job job = jobsById.get(a.getJobId());
                    return new MyApplicationResponse(
                            a.getId(), job.getId(), job.getTitle(), job.getCompany(),
                            job.getLocation(), job.getJobType(), job.getSalary(),
                            a.getCoverLetter(), a.getAppliedAt());
                })
                .toList();
    }
}
