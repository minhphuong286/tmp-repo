package com.example.tmp.service.impl;

import com.example.tmp.converter.DocumentConverter;
import com.example.tmp.entity.DocumentEntity;
import com.example.tmp.enums.Status;
import com.example.tmp.payload.request.DocumentCreationRequest;
import com.example.tmp.payload.request.DocumentFilterRequest;
import com.example.tmp.payload.request.DocumentUpdateRequest;
import com.example.tmp.payload.response.DocumentResponse;
import com.example.tmp.payload.response.PageResponse;
import com.example.tmp.repository.DocumentRepository;
import com.example.tmp.service.DocumentService;
import com.example.tmp.service.S3Service;
import com.example.tmp.util.FileValidationUtils;
import com.example.tmp.util.SecurityUtils;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.example.tmp.util.SecurityUtils.isAdmin;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentServiceImpl implements DocumentService {
    private final DocumentRepository repository;
    private final S3Service s3Service;

    private static final long MAX_DOC_SIZE = 10 * 1024 * 1024L; //  10 MB
    private static final String DOC_FOLDER = "documents";

    @Override
    public List<DocumentResponse> getAllDocuments() {
        if (isAdmin()) {
            return DocumentConverter.toResponses(repository.findAll());
        }
        Long currentUserId = SecurityUtils.getCurrentUserId();
        return DocumentConverter.toResponses(repository.findAllByCreatedBy(currentUserId));
    }

    @Override
    public PageResponse<DocumentResponse> getDocuments(DocumentFilterRequest filter) {
        Sort sort = filter.sortDir().equalsIgnoreCase("asc")
                ? Sort.by(filter.sortBy()).ascending()
                : Sort.by(filter.sortBy()).descending();

        Pageable pageable = PageRequest.of(filter.page(), filter.size(), sort);

        Specification<DocumentEntity> spec = buildSpecification(filter);

        Page<DocumentEntity> page = repository.findAll(spec, pageable);

        List<DocumentResponse> content = DocumentConverter.toResponses(page.getContent());

        return new PageResponse<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Override
    public DocumentResponse getDocumentById(Long id) {
        if (isAdmin()) {
            return repository.findById(id)
                    .map(entity -> {
                        String signedUrl = s3Service.generatePresignedUrl(entity.getS3Key(), Duration.ofMinutes(5));
                        return DocumentConverter.toResponse(entity, signedUrl);
                    })
                    .orElseThrow(() -> new RuntimeException("Document not found"));
        }
        Long currentUserId = SecurityUtils.getCurrentUserId();
        return repository.findByIdAndCreatedBy(id, currentUserId)
                .map(entity -> {
                    String signedUrl = s3Service.generatePresignedUrl(entity.getS3Key(), Duration.ofMinutes(5));
                    return DocumentConverter.toResponse(entity, signedUrl);
                })
                .orElseThrow(() -> new AccessDeniedException("Document not found or access denied"));
    }

    @Override
    public DocumentResponse createDoc(DocumentCreationRequest request) {
        Long currentUserId = SecurityUtils.getCurrentUserId();

        DocumentEntity entity = new DocumentEntity();
        entity.setCode(request.code());
        entity.setTitle(request.title());
        entity.setDescription(request.description());
        entity.setCategory(request.category());
        entity.setStatus(Status.DRAFT);
        entity.setCreatedBy(currentUserId);
        entity.setCreatedAt(LocalDateTime.now());

        MultipartFile file = request.file();
        final String validFileName = FileValidationUtils.sanitizeFileName(file.getOriginalFilename());
        entity.setFileName(validFileName);

        FileValidationUtils.validateMimeType(file, Set.of(
                "text/plain",
                "application/pdf",
                "application/msword",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        ));
        FileValidationUtils.validateFileSize(file, MAX_DOC_SIZE);
        String s3Key = s3Service.uploadFile(file, DOC_FOLDER);

        try {
            entity.setS3Key(s3Key);
            var document = repository.save(entity);
            log.info("Document created: {}", document.getId());
            return DocumentConverter.toResponse(document, null);
        } catch (Exception e) {
            log.error("Failed to save new file for key={}, rolling back S3 upload", s3Key, e);
            deleteUploadedDoc(s3Key); // compensate — remove the just-uploaded file
            throw new RuntimeException("Failed to update file, please try again", e);
        }
    }

    private void deleteUploadedDoc(String oldKey) {
        if (oldKey == null || oldKey.isBlank()) {
            return;
        }
        try {
            s3Service.deleteFile(oldKey);
            log.info("Deleted old file from S3, key={}", oldKey);
        } catch (Exception e) {
            // Can be cleaned up later via a scheduled S3 orphan cleanup job
            log.warn("Failed to delete old file from S3, key={}. Will require manual cleanup.", oldKey, e);
        }
    }

    @Transactional
    @Override
    public void updateDoc(Long id, DocumentUpdateRequest request) {
        if (isAdmin()) {
            Optional<DocumentEntity> docOpt = repository.findById(id);
            if (docOpt.isEmpty()) {
                throw new RuntimeException("Document not found");
            }
            DocumentEntity entity = docOpt.get();
            prvUpdateDoc(entity, request);
            saveAndUpdatedDoc(entity);
        }
        Long currentUserId = SecurityUtils.getCurrentUserId();
        Optional<DocumentEntity> docOpt = repository.findByIdAndCreatedBy(id, currentUserId);
        if (docOpt.isEmpty()) {
            throw new AccessDeniedException("Document not found or access denied");
        }
        DocumentEntity entity = docOpt.get();
        prvUpdateDoc(entity, request);
        saveAndUpdatedDoc(entity);
    }

    @Transactional
    @Override
    public void deleteDoc(Long id) {
        Optional<DocumentEntity> docOpt = repository.findById(id);
        if (docOpt.isEmpty()) {
            return;
        }
        DocumentEntity entity = docOpt.get();
        repository.delete(entity);
        String s3Key = entity.getS3Key();
        try {
            deleteUploadedDoc(s3Key);
            log.info("Document deleted with id: {}", id);
        } catch (Exception e) {
            log.warn("Failed to delete S3 object for document {}: key={}", id, s3Key, e);
        }
    }

    private Specification<DocumentEntity> buildSpecification(DocumentFilterRequest filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Ownership: STAFF can only see their own documents
            if (!isAdmin()) {
                Long currentUserId = SecurityUtils.getCurrentUserId();
                predicates.add(cb.equal(root.get("createdBy"), currentUserId));
            }

            // Filter by status
            if (filter.status() != null) {
                predicates.add(cb.equal(root.get("status"), filter.status()));
            }

            // Filter by category
            if (filter.category() != null && !filter.category().isBlank()) {
                predicates.add(cb.equal(
                        cb.lower(root.get("category")),
                        filter.category().toLowerCase()
                ));
            }

            // Search by title OR code (case-insensitive)
            if (filter.search() != null && !filter.search().isBlank()) {
                String keyword = "%" + filter.search().toLowerCase() + "%";
                Predicate titleMatch = cb.like(cb.lower(root.get("title")), keyword);
                Predicate codeMatch = cb.like(cb.lower(root.get("code")), keyword);
                predicates.add(cb.or(titleMatch, codeMatch));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }


    private void prvUpdateDoc(DocumentEntity entity, DocumentUpdateRequest request) {
        if (!entity.getTitle().equals(request.title())) {
            entity.setTitle(request.title());
        }
        if (!entity.getDescription().equals(request.description())) {
            entity.setDescription(request.description());
        }
        if (!entity.getStatus().equals(request.status())) {
            entity.setStatus(request.status());
        }
        if (!entity.getFileName().equals(request.fileName())) {
            entity.setFileName(request.fileName());
        }
    }

    private void saveAndUpdatedDoc(DocumentEntity updatedDoc) {
        var entity = repository.save(updatedDoc);
        log.info("Document updated: {}", entity.getId());
    }
}
