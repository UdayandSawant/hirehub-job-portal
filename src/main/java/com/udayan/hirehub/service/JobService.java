package com.udayan.hirehub.service;

import com.udayan.hirehub.model.Job;
import com.udayan.hirehub.model.User;
import com.udayan.hirehub.repository.JobApplicationRepository;
import com.udayan.hirehub.repository.JobRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;

    public JobService(JobRepository jobRepository,
                      JobApplicationRepository applicationRepository) {
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
    }

    public List<Job> search(String title, String location) {
        return jobRepository.search(nullToEmpty(title), nullToEmpty(location));
    }

    public Job getById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Job not found with id " + id));
    }

    public Job create(Job job, User recruiter) {
        job.setId(null); // make sure a new row is always created
        job.setRecruiterId(recruiter.getId());
        return jobRepository.save(job);
    }

    public Job update(Long id, Job updated, User recruiter) {
        Job existing = getById(id);
        ensureOwner(existing, recruiter);
        existing.setTitle(updated.getTitle());
        existing.setCompany(updated.getCompany());
        existing.setLocation(updated.getLocation());
        existing.setJobType(updated.getJobType());
        existing.setSalary(updated.getSalary());
        existing.setDescription(updated.getDescription());
        return jobRepository.save(existing);
    }

    @Transactional
    public void delete(Long id, User recruiter) {
        Job job = getById(id);
        ensureOwner(job, recruiter);
        applicationRepository.deleteByJobId(id); // remove its applications first
        jobRepository.delete(job);
    }

    /** Only the recruiter who posted a job may manage it. */
    public void ensureOwner(Job job, User user) {
        if (!Objects.equals(job.getRecruiterId(), user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only manage jobs that you posted");
        }
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
