
package com.futurepath.service;

import com.futurepath.model.Job;
import com.futurepath.model.SavedJob;
import com.futurepath.model.Student;
import com.futurepath.repository.JobRepository;
import com.futurepath.repository.SavedJobRepository;
import com.futurepath.repository.StudentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SavedJobService {

    private final SavedJobRepository savedJobRepository;
    private final JobRepository jobRepository;
    private final StudentRepository studentRepository;

    public SavedJobService(
            SavedJobRepository savedJobRepository,
            JobRepository jobRepository,
            StudentRepository studentRepository) {

        this.savedJobRepository = savedJobRepository;
        this.jobRepository = jobRepository;
        this.studentRepository = studentRepository;
    }

    // SAVE A JOB
    @Transactional
    public SavedJob saveJob(Long studentId, Long jobId) {

        if (savedJobRepository.existsByStudent_IdAndJob_Id(
                studentId, jobId)) {

            throw new IllegalArgumentException(
                    "You have already saved this job."
            );
        }

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Student not found."
                        )
                );

        Job job = jobRepository.findById(jobId)
                .filter(j ->
                        "PUBLISHED".equalsIgnoreCase(j.getStatus())
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Published job not found."
                        )
                );

        SavedJob savedJob = new SavedJob();
        savedJob.setStudent(student);
        savedJob.setJob(job);

        return savedJobRepository.save(savedJob);
    }

    // VIEW STUDENT SAVED JOBS
    public List<SavedJob> getSavedJobs(Long studentId) {

        return savedJobRepository
                .findByStudent_IdOrderBySavedAtDesc(studentId);
    }

    // REMOVE A SAVED JOB
    @Transactional
    public void removeSavedJob(Long studentId, Long jobId) {

        SavedJob savedJob = savedJobRepository
                .findByStudent_IdAndJob_Id(studentId, jobId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Saved job not found."
                        )
                );

        savedJobRepository.delete(savedJob);
    }
}
