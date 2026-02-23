package com.olh.vocablearning.repository.vocabulary;

import com.olh.vocablearning.dto.meaning.MeaningDTO;
import com.olh.vocablearning.entity.vocabulary.VocabularyMeaning;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VocabularyMeaningRepository extends JpaRepository<VocabularyMeaning, Integer> {

  @Query("SELECT vm FROM VocabularyMeaning vm " +
        "LEFT JOIN FETCH WordType wt ON vm.wordTypeId = wt.id " +
        "WHERE vm.vocabularyId = :vocabularyId")
  List<VocabularyMeaning> findAllByVocabularyIdWithWordType(@Param("vocabularyId") Integer vocabularyId);

  @Query("""
        SELECT new com.olh.vocablearning.dto.meaning.MeaningDTO(
                vm.id,
                new com.olh.vocablearning.dto.wordtype.WordTypeDTO(wt.id, wt.name, wt.displayName),
                vm.meaningEnglish,
                vm.meaningVietnamese,
                vm.vocabularyId
        )
        FROM VocabularyMeaning vm
        JOIN WordType wt ON vm.wordTypeId = wt.id
        WHERE vm.vocabularyId = :vocabularyId
        """)
  List<MeaningDTO> findMeaningsByVocabularyId(@Param("vocabularyId") Integer vocabularyId);

  @Query("""
        SELECT new com.olh.vocablearning.dto.meaning.MeaningDTO(
                vm.id,
                new com.olh.vocablearning.dto.wordtype.WordTypeDTO(wt.id, wt.name, wt.displayName),
                vm.meaningEnglish,
                vm.meaningVietnamese,
                vm.vocabularyId
        )
        FROM VocabularyMeaning vm
        JOIN WordType wt ON vm.wordTypeId = wt.id
        WHERE vm.vocabularyId IN :vocabularyIds
        """)
  List<MeaningDTO> findMeaningsByVocabularyIds(@Param("vocabularyIds") List<Integer> vocabularyIds);
  
  @Modifying
  @Query("DELETE FROM VocabularyMeaning vm WHERE vm.vocabularyId = :vocabularyId")
  void deleteByVocabularyId(@Param("vocabularyId") Integer vocabularyId);
}
