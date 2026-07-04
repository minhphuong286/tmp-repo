package com.example.tmp.converter;

import com.example.tmp.entity.DocumentEntity;
import com.example.tmp.payload.response.DocCountedByStatusResponse;
import com.example.tmp.payload.response.DocumentResponse;
import com.example.tmp.repository.projection.DocCountByStatusProj;

import java.util.List;

public final class DocumentConverter {
    public static DocumentResponse toResponse(DocumentEntity entity) {
        return new DocumentResponse(
                entity.getId(),
                entity.getCode(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getCategory(),
                entity.getStatus(),
                entity.getFileName(),
                entity.getCreatedAt(),
                entity.getCreatedBy()
        );
    }

    public static List<DocumentResponse> toResponses(List<DocumentEntity> entities) {
        return entities.stream().map(DocumentConverter::toResponse).toList();
    }

    public static List<DocCountedByStatusResponse> countedByStatuses(List<DocCountByStatusProj> result) {
        return result.stream().map(r -> new DocCountedByStatusResponse(r.getStatus(), r.getCount())).toList();
    }
}
