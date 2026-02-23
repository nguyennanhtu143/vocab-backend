package com.olh.vocablearning.repository.custom.impl;

import com.olh.vocablearning.dto.request.exercise.ExerciseFilterRequest;
import com.olh.vocablearning.entity.exercise.Exercise;
import com.olh.vocablearning.repository.custom.ExerciseCustomRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class ExerciseCustomRepositoryImpl implements ExerciseCustomRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<Exercise> findExercisesWithFilter(ExerciseFilterRequest filter, Pageable pageable) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Exercise> query = cb.createQuery(Exercise.class);
        Root<Exercise> root = query.from(Exercise.class);

        List<Predicate> predicates = buildPredicates(cb, root, filter);
        query.where(predicates.toArray(new Predicate[0]));

        TypedQuery<Exercise> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());

        List<Exercise> exercises = typedQuery.getResultList();
        Long total = countExercisesWithFilter(filter);

        return new PageImpl<>(exercises, pageable, total);
    }

    @Override
    public Long countExercisesWithFilter(ExerciseFilterRequest filter) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = cb.createQuery(Long.class);
        Root<Exercise> root = query.from(Exercise.class);

        List<Predicate> predicates = buildPredicates(cb, root, filter);
        query.select(cb.count(root));
        query.where(predicates.toArray(new Predicate[0]));

        return entityManager.createQuery(query).getSingleResult();
    }

    private List<Predicate> buildPredicates(CriteriaBuilder cb, Root<Exercise> root, ExerciseFilterRequest filter) {
        List<Predicate> predicates = new ArrayList<>();

        if (filter.getTopicId() != null) {
            predicates.add(cb.equal(root.get("topicId"), filter.getTopicId()));
        }

        if (filter.getLevelId() != null) {
            predicates.add(cb.equal(root.get("levelId"), filter.getLevelId()));
        }

        if (filter.getIsActive() != null) {
            predicates.add(cb.equal(root.get("isActive"), filter.getIsActive()));
        }

        if (filter.getTitle() != null && !filter.getTitle().trim().isEmpty()) {
            predicates.add(cb.like(cb.lower(root.get("title")), "%" + filter.getTitle().toLowerCase() + "%"));
        }

        return predicates;
    }
} 