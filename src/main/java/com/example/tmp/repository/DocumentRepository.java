package com.example.tmp.repository;

import com.example.tmp.entity.DocumentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface DocumentRepository extends JpaRepository<DocumentEntity, Long>,
        JpaSpecificationExecutor<DocumentEntity> {

    Optional<DocumentEntity> findByIdAndCreatedBy(Long id, Long currentUserId);

    List<DocumentEntity> findAllByCreatedBy(Long currentUserId);
}
