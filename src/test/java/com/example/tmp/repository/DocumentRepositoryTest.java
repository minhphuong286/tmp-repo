package com.example.tmp.repository;

import com.example.tmp.entity.DocumentEntity;
import com.example.tmp.enums.Status;
import com.example.tmp.repository.projection.DocCountByStatusProj;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class DocumentRepositoryTest {

    @Autowired
    private DocumentRepository documentRepository;

    private DocumentEntity doc1;
    private DocumentEntity doc2;
    private DocumentEntity doc3;

    private static final Long USER_ID_1 = 1L;
    private static final Long USER_ID_2 = 2L;

    @BeforeEach
    void setUp() {
        doc1 = buildDocument("DOC-001", "Invoice", Status.DRAFT, USER_ID_1);
        doc2 = buildDocument("DOC-002", "Report", Status.APPROVED, USER_ID_1);
        doc3 = buildDocument("DOC-003", "Contract", Status.APPROVED, USER_ID_2);

        documentRepository.saveAll(List.of(doc1, doc2, doc3));
    }

    // -------------------------------------------------------------------------
    // findByIdAndCreatedBy
    // -------------------------------------------------------------------------

    @Test
    void findByIdAndCreatedBy_shouldReturnDocument_whenMatchFound() {
        Optional<DocumentEntity> result =
                documentRepository.findByIdAndCreatedBy(doc1.getId(), USER_ID_1);

        assertThat(result).isPresent();
        assertThat(result.get().getCode()).isEqualTo("DOC-001");
    }

    @Test
    void findByIdAndCreatedBy_shouldReturnEmpty_whenCreatedByDoesNotMatch() {
        Optional<DocumentEntity> result =
                documentRepository.findByIdAndCreatedBy(doc1.getId(), USER_ID_2);

        assertThat(result).isEmpty();
    }

    @Test
    void findByIdAndCreatedBy_shouldReturnEmpty_whenIdDoesNotExist() {
        Optional<DocumentEntity> result =
                documentRepository.findByIdAndCreatedBy(999L, USER_ID_1);

        assertThat(result).isEmpty();
    }

    // -------------------------------------------------------------------------
    // findAllByCreatedBy
    // -------------------------------------------------------------------------

    @Test
    void findAllByCreatedBy_shouldReturnAllDocumentsForUser() {
        List<DocumentEntity> results = documentRepository.findAllByCreatedBy(USER_ID_1);

        assertThat(results).hasSize(2);
        assertThat(results).extracting(DocumentEntity::getCode)
                .containsExactlyInAnyOrder("DOC-001", "DOC-002");
    }

    @Test
    void findAllByCreatedBy_shouldReturnEmpty_whenUserHasNoDocuments() {
        List<DocumentEntity> results = documentRepository.findAllByCreatedBy(999L);

        assertThat(results).isEmpty();
    }

    // -------------------------------------------------------------------------
    // countByStatus
    // -------------------------------------------------------------------------

    @Test
    void countByStatus_shouldReturnCountsForAllStatuses_whenBothParamsNull() {
        List<DocCountByStatusProj> results =
                documentRepository.countByStatus(null, null);

        assertThat(results).isNotEmpty();
        int total = results.stream().mapToInt(DocCountByStatusProj::getCount).sum();
        assertThat(total).isEqualTo(3);
    }

    @Test
    void countByStatus_shouldFilterByStatus_whenStatusProvided() {
        List<DocCountByStatusProj> results =
                documentRepository.countByStatus(Status.APPROVED, null);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getStatus()).isEqualTo(Status.APPROVED);
        assertThat(results.get(0).getCount()).isEqualTo(2);
    }

    @Test
    void countByStatus_shouldFilterByCreatedBy_whenCreatedByProvided() {
        List<DocCountByStatusProj> results =
                documentRepository.countByStatus(null, USER_ID_1);

        int total = results.stream().mapToInt(DocCountByStatusProj::getCount).sum();
        assertThat(total).isEqualTo(2);
    }

    @Test
    void countByStatus_shouldFilterByBothStatusAndCreatedBy() {
        List<DocCountByStatusProj> results =
                documentRepository.countByStatus(Status.APPROVED, USER_ID_1);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getCount()).isEqualTo(1);
    }

    // -------------------------------------------------------------------------
    // Helper
    // -------------------------------------------------------------------------

    private DocumentEntity buildDocument(String code, String title, Status status, Long createdBy) {
        DocumentEntity doc = new DocumentEntity();
        doc.setCode(code);
        doc.setTitle(title);
        doc.setFileName(title.toLowerCase() + ".pdf");
        doc.setDescription("Description of " + title);
        doc.setCategory("General");
        doc.setStatus(status);
        doc.setCreatedAt(LocalDateTime.now());
        doc.setCreatedBy(createdBy);
        return doc;
    }
}
