package com.olh.vocablearning.repository;

import com.olh.vocablearning.entity.roadmap.Roadmap;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
 
public interface RoadmapRepository extends JpaRepository<Roadmap, Long> {
    List<Roadmap> findByIsActive(Byte isActive);
    List<Roadmap> findByIsFeaturedAndIsActive(Boolean isFeatured, Byte isActive);
} 