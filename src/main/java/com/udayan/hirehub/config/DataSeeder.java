package com.udayan.hirehub.config;

import com.udayan.hirehub.model.Job;
import com.udayan.hirehub.model.Role;
import com.udayan.hirehub.model.User;
import com.udayan.hirehub.repository.JobRepository;
import com.udayan.hirehub.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// On startup: makes sure two demo accounts exist and adds sample jobs
// on the very first run, so the app is not empty.
//
//   Recruiter: recruiter@hirehub.com / recruiter123
//   Candidate: candidate@hirehub.com / candidate123
@Component
public class DataSeeder implements CommandLineRunner {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(JobRepository jobRepository,
                      UserRepository userRepository,
                      PasswordEncoder passwordEncoder) {
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        User recruiter = userRepository.findByEmail("recruiter@hirehub.com")
                .orElseGet(() -> createUser("Demo Recruiter", "recruiter@hirehub.com",
                        "recruiter123", Role.RECRUITER));
        userRepository.findByEmail("candidate@hirehub.com")
                .orElseGet(() -> createUser("Demo Candidate", "candidate@hirehub.com",
                        "candidate123", Role.CANDIDATE));

        // Jobs created before login existed have no owner: give them to the demo recruiter
        for (Job job : jobRepository.findAll()) {
            if (job.getRecruiterId() == null) {
                job.setRecruiterId(recruiter.getId());
                jobRepository.save(job);
            }
        }

        if (jobRepository.count() == 0) {
            jobRepository.save(newJob(recruiter, "Junior Java Developer", "Nimbus Tech", "Pune",
                    "Full-time", "4 - 6 LPA",
                    "Build and maintain REST APIs using Java and Spring Boot. Good knowledge of OOP, Collections and SQL is expected."));
            jobRepository.save(newJob(recruiter, "Full Stack Developer (Spring Boot)", "BrightWave Solutions", "Mumbai",
                    "Full-time", "6 - 9 LPA",
                    "Work on both the Spring Boot backend and the HTML, CSS and JavaScript frontend of our customer portal."));
            jobRepository.save(newJob(recruiter, "Java Intern", "CodeCraft Labs", "Remote",
                    "Internship", "15,000 / month",
                    "Learn on the job while building small features in Java and MySQL under the guidance of senior developers."));
        }
    }

    private User createUser(String name, String email, String password, Role role) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(role);
        return userRepository.save(user);
    }

    private Job newJob(User recruiter, String title, String company, String location,
                       String jobType, String salary, String description) {
        Job job = new Job();
        job.setRecruiterId(recruiter.getId());
        job.setTitle(title);
        job.setCompany(company);
        job.setLocation(location);
        job.setJobType(jobType);
        job.setSalary(salary);
        job.setDescription(description);
        return job;
    }
}
