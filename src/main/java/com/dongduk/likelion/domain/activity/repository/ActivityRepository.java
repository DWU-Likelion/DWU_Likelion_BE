package com.dongduk.likelion.domain.activity.repository;

import com.dongduk.likelion.domain.activity.entity.Activity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ActivityRepository extends JpaRepository<Activity, Long> {

    @Query("""
            select a from Activity a join fetch a.category c left join fetch a.generation g
            where (:category is null or c.code = :category)
              and (:generation is null or g.number = :generation)
            order by g.number desc nulls last, c.displayOrder, a.displayOrder, a.id
            """)
    List<Activity> findForDisplay(@Param("category") String category, @Param("generation") Integer generation);

    @Override
    @EntityGraph(attributePaths = {"category", "generation"})
    Optional<Activity> findById(Long id);
}
