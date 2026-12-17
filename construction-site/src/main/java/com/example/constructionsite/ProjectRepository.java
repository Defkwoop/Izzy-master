package com.example.constructionsite;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByVisibleTrueOrderByIdAsc();

    List<Project> findByVisibleTrueOrderByDisplayOrderAscIdAsc();
    interface Card {
        Long getId();
        String getName();
        String getDescription();
        String getImageContentType();
        String getImagePosition();
        Integer getImageHeight();
    }

    List<Card> findTop3ByVisibleTrueAndFeaturedTrueOrderByDisplayOrderAscIdAsc();

    List<Card> findAllByVisibleTrueOrderByDisplayOrderAscIdAsc();

    java.util.Optional<Project> findByIdAndVisibleTrue(Long id);
}
