package com.example.constructionsite;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByVisibleTrueOrderByIdAsc();

    List<Project> findByVisibleTrueOrderByDisplayOrderAscIdAsc();
}
