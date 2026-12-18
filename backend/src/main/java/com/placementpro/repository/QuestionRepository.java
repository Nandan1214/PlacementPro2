package com.placementpro.repository;

import com.placementpro.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface QuestionRepository
        extends JpaRepository<Question, Long> {

    List<Question> findByTopicIgnoreCase(String topic);

    long countByTopicIgnoreCase(String topic);
}