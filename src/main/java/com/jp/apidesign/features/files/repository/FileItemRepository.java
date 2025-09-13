package com.jp.apidesign.features.files.repository;

import com.jp.apidesign.features.files.entity.FileItem;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FileItemRepository extends JpaRepository<FileItem, Long>, JpaSpecificationExecutor<FileItem> {

    // Fetch FileItem along with tags to avoid LazyInitializationException
    @Query("SELECT DISTINCT f FROM FileItem f LEFT JOIN FETCH f.tags")
    List<FileItem> findAllWithTags(Pageable pageable);
}
