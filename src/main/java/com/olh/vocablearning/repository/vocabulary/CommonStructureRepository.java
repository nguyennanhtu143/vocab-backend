package com.olh.vocablearning.repository.vocabulary;

import com.olh.vocablearning.dto.commonstructure.CommonStructureDTO;
import com.olh.vocablearning.entity.vocabulary.CommonStructure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommonStructureRepository extends JpaRepository<CommonStructure, Integer> {
  List<CommonStructure> findByVocabularyId(Integer vocabularyId);

  @Query("SELECT new com.olh.vocablearning.dto.commonstructure.CommonStructureDTO(" +
        "cs.id, cs.structureEnglish, cs.structureVietnamese) " +
        "FROM CommonStructure cs " +
        "WHERE cs.vocabularyId = :vocabularyId")
  List<CommonStructureDTO> findStructuresByVocabularyId(@Param("vocabularyId") Integer vocabularyId);
  
  @Modifying
  void deleteByVocabularyId(Integer vocabularyId);
}
