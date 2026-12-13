package com.buildtrack.buildtrakbakend.project.repository;

import com.buildtrack.buildtrakbakend.project.entity.ProjectImage;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectImageRepository extends JpaRepository<ProjectImage, Long> {

    List<ProjectImage> findByProjectId(Long projectId);

    Optional<ProjectImage> findByIdAndProjectId(Long id, Long projectId);

}