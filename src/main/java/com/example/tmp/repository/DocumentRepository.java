package com.example.tmp.repository;

import com.example.tmp.entity.DocumentEntity;
import com.example.tmp.enums.Status;
import com.example.tmp.repository.projection.DocCountByStatusProj;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DocumentRepository extends JpaRepository<DocumentEntity, Long>,
        JpaSpecificationExecutor<DocumentEntity> {

    Optional<DocumentEntity> findByIdAndCreatedBy(Long id, Long currentUserId);

    List<DocumentEntity> findAllByCreatedBy(Long currentUserId);

    @Query("""
        SELECT
            d.status AS status,
            count(d) AS count
        FROM DocumentEntity d
        WHERE
            (:createdBy IS NULL OR d.createdBy = :createdBy)
            AND (:status IS NULL OR d.status = :status)
        GROUP BY d.status
    """)
    List<DocCountByStatusProj> countByStatus(Status status, Long createdBy);
}
