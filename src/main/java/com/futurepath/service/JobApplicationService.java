
package com.futurepath.service;

import com.futurepath.model.Job;
import com.futurepath.model.JobApplication;
import com.futurepath.model.Student;
import com.futurepath.repository.JobApplicationRepository;
import com.futurepath.repository.JobRepository;
import com.futurepath.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class JobApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final StudentRepository studentRepository;

    public JobApplicationService(
            JobApplicationRepository applicationRepository,
            JobRepository jobRepository,
            StudentRepository studentRepository
    ) {
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional
    public JobApplication applyForJob(Long studentId, Long jobId) {

        if (applicationRepository.existsByStudent_IdAndJob_Id(studentId, jobId)) {
            throw new IllegalArgumentException(
                    "You have already tracked this job application."
            );
        }

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found.")
                );

        Job job = jobRepository.findById(jobId)
                .filter(j -> "PUBLISHED".equalsIgnoreCase(j.getStatus()))
                .orElseThrow(() ->
                        new IllegalArgumentException("Published job not found.")
                );

        JobApplication application = new JobApplication();
        application.setStudent(student);
        application.setJob(job);
        application.setApplicationStatus("INTERESTED");

        return applicationRepository.save(application);
    }

    public List<JobApplication> getStudentApplications(Long studentId) {
        return applicationRepository
                .findByStudent_IdOrderByAppliedAtDesc(studentId);
    }

    @Transactional
    public JobApplication updateApplicationStatus(
            Long studentId,
            Long applicationId,
            String newStatus
    ) {
        JobApplication application = applicationRepository.findById(applicationId)
                .filter(a -> a.getStudent().getId().equals(studentId))
                .orElseThrow(() ->
                        new IllegalArgumentException("Application not found.")
                );

        List<String> allowedStatuses = List.of(
                "INTERESTED",
                "APPLIED",
                "INTERVIEW",
                "ACCEPTED",
                "REJECTED"
        );

        if (newStatus == null ||
                !allowedStatuses.contains(newStatus.toUpperCase())) {
            throw new IllegalArgumentException("Invalid application status.");
        }

        application.setApplicationStatus(newStatus.toUpperCase());

        return applicationRepository.save(application);
    }

    @Transactional
    public void removeApplication(Long studentId, Long applicationId) {
        JobApplication application = applicationRepository.findById(applicationId)
                .filter(a -> a.getStudent().getId().equals(studentId))
                .orElseThrow(() ->
                        new IllegalArgumentException("Application not found.")
                );

        applicationRepository.delete(application);
    }
}
