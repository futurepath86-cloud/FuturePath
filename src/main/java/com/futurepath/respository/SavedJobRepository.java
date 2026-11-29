
package com.futurepath.repository;

import com.futurepath.model.SavedJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SavedJobRepository extends JpaRepository<SavedJob, Long> {

    List<SavedJob> findByStudent_IdOrderBySavedAtDesc(Long studentId);

    Optional<SavedJob> findByStudent_IdAndJob_Id(
            Long studentId,
            Long jobId
    );

    boolean existsByStudent_IdAndJob_Id(Long studentId, Long jobId);

    void deleteByStudent_IdAndJob_Id(Long studentId, Long jobId);
}
