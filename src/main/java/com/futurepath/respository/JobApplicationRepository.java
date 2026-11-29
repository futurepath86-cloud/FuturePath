
package com.futurepath.repository;

import com.futurepath.model.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobApplicationRepository
        extends JpaRepository<JobApplication, Long> {

    List<JobApplication> findByStudent_IdOrderByAppliedAtDesc(Long studentId);

    Optional<JobApplication> findByStudent_IdAndJob_Id(
            Long studentId,
            Long jobId
    );

    boolean existsByStudent_IdAndJob_Id(Long studentId, Long jobId);
}
