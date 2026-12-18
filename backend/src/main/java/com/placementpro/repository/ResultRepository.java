package com.placementpro.repository;

import com.placementpro.entity.TestResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ResultRepository
        extends JpaRepository<TestResult, Long> {

    List<TestResult> findByUsername(String username);

    List<TestResult> findByUsernameAndTopicIgnoreCase(
            String username, String topic);

    List<TestResult> findByUsernameOrderBySubmittedAtDesc(
            String username);

    long countByUsername(String username);
}