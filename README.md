# 💼 HireHub: Simple Job Portal

A job portal where recruiters post openings and candidates browse, search and apply.
Built with a **Spring Boot** REST backend, **MySQL** storage and a plain **HTML, CSS and JavaScript** frontend.

## Features
- Register and log in as a **Candidate** or a **Recruiter** (passwords are stored hashed with BCrypt)
- Recruiters: post, edit and delete their own job openings and view the applicants of each job
- Candidates: browse and search jobs by title and location, apply with a short form, and see every job they applied to on the **My Applications** page
- Role-based access is enforced on the server, not only in the UI
- Data stored in MySQL through Spring Data JPA

## Tech stack
Java 17 · Spring Boot · Spring Data JPA (Hibernate) · MySQL · HTML · CSS · JavaScript

## Run locally
1. Install **JDK 17+** and **MySQL**, and start MySQL.
2. Open `src/main/resources/application.properties` and set your MySQL password.
3. Run `HirehubApplication.java` (or `mvn spring-boot:run`).
4. Open **http://localhost:8080** (open it through this address, not by double-clicking the HTML files).

The `hirehub` database and its tables are created automatically, along with sample jobs and two demo accounts:

| Role | Email | Password |
|:---|:---|:---|
| Recruiter | recruiter@hirehub.com | recruiter123 |
| Candidate | candidate@hirehub.com | candidate123 |

## REST API
| Method | Endpoint | Who | Description |
|:---|:---|:---|:---|
| POST | `/api/auth/register` | anyone | Create an account (and log in) |
| POST | `/api/auth/login` | anyone | Log in |
| POST | `/api/auth/logout` | logged in | Log out |
| GET | `/api/auth/me` | anyone | Current user (204 if nobody) |
| GET | `/api/jobs?title=&location=` | anyone | List / search jobs |
| GET | `/api/jobs/{id}` | anyone | Get one job |
| POST | `/api/jobs` | recruiter | Create a job |
| PUT | `/api/jobs/{id}` | job owner | Update a job |
| DELETE | `/api/jobs/{id}` | job owner | Delete a job and its applications |
| POST | `/api/jobs/{id}/applications` | candidate | Apply to a job (once per job) |
| GET | `/api/jobs/{id}/applications` | job owner | List applicants of a job |
| GET | `/api/my-applications` | candidate | Jobs I applied to |

## Project structure
```
src/main/java/com/udayan/hirehub
├── controller   REST controllers
├── service      business logic and access rules
├── repository   Spring Data JPA repositories
├── model        User, Job, JobApplication entities
├── dto          request / response objects
└── config       password encoder, error handling, sample data
src/main/resources
├── application.properties
└── static       index.html, login.html, my-applications.html, css/, js/
```
