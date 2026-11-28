package com.mootcourtclub.web.repository;

import com.mootcourtclub.web.entity.MediaFile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MediaFileRepository extends JpaRepository<MediaFile, Integer> {

    @EntityGraph(attributePaths = {"uploadedBy"})
    Page<MediaFile> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
