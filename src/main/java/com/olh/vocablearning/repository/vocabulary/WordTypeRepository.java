package com.olh.vocablearning.repository.vocabulary;

import com.olh.vocablearning.entity.vocabulary.WordType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WordTypeRepository extends JpaRepository<WordType, Integer> {
}