
package com.example.tmp.controller;

import com.example.tmp.enums.Status;
import com.example.tmp.payload.request.DocumentCreationRequest;
import com.example.tmp.payload.request.DocumentUpdateRequest;
import com.example.tmp.payload.response.DocumentResponse;
import com.example.tmp.payload.response.PageResponse;
import com.example.tmp.service.DocumentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static com.example.tmp.util.RestEndPoint.DOCUMENT_BASE;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DocumentController.class)
class DocumentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DocumentService documentService;

    // -------------------------------------------------------------------------
    // GET /documents
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("GET /documents - ADMIN can retrieve paginated documents")
    @WithMockUser(authorities = "ADMIN")
    void getDocuments_asAdmin_returnsOk() throws Exception {
        var docResponse = buildDocumentResponse(1L, "DOC-001", "Invoice", Status.DRAFT);
        var pageResponse = new PageResponse<>(List.of(docResponse), 0, 10, 1L, 1);

        when(documentService.getDocuments(any())).thenReturn(pageResponse);

        mockMvc.perform(get(DOCUMENT_BASE)
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].code").value("DOC-001"))
                .andExpect(jsonPath("$.data.content[0].title").value("Invoice"));

        verify(documentService, times(1)).getDocuments(any());
    }

    @Test
    @DisplayName("GET /documents - STAFF can retrieve paginated documents with status filter")
    @WithMockUser(authorities = "STAFF")
    void getDocuments_asStaff_withStatusFilter_returnsOk() throws Exception {
        var docResponse = buildDocumentResponse(2L, "DOC-002", "Report", Status.APPROVED);
        var pageResponse = new PageResponse<>(List.of(docResponse), 0, 10, 1L, 1);

        when(documentService.getDocuments(any())).thenReturn(pageResponse);

        mockMvc.perform(get(DOCUMENT_BASE)
                        .param("status", "APPROVED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].status").value("APPROVED"));
    }

    @Test
    @DisplayName("GET /documents - unauthenticated user receives 401")
    void getDocuments_unauthenticated_returnsUnauthorized() throws Exception {
        mockMvc.perform(get(DOCUMENT_BASE))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /documents - USER role receives 403")
    @WithMockUser(authorities = "USER")
    void getDocuments_asUser_returnsForbidden() throws Exception {
        mockMvc.perform(get(DOCUMENT_BASE))
                .andExpect(status().isForbidden());
    }

    // -------------------------------------------------------------------------
    // GET /documents/{id}
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("GET /documents/{id} - ADMIN retrieves document by ID")
    @WithMockUser(authorities = "ADMIN")
    void getDocument_asAdmin_returnsOk() throws Exception {
        var docResponse = buildDocumentResponse(1L, "DOC-001", "Invoice", Status.DRAFT);

        when(documentService.getDocumentById(1L)).thenReturn(docResponse);

        mockMvc.perform(get(DOCUMENT_BASE + "/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.code").value("DOC-001"));

        verify(documentService, times(1)).getDocumentById(1L);
    }

    @Test
    @DisplayName("GET /documents/{id} - unauthenticated user receives 401")
    void getDocument_unauthenticated_returnsUnauthorized() throws Exception {
        mockMvc.perform(get(DOCUMENT_BASE + "/{id}", 1L))
                .andExpect(status().isUnauthorized());
    }

    // -------------------------------------------------------------------------
    // POST /documents
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("POST /documents - ADMIN creates document and returns 200")
    @WithMockUser(authorities = "ADMIN")
    void createDocument_asAdmin_returnsOk() throws Exception {
        var request = new DocumentCreationRequest("DOC-003", "Contract", "A contract", "Legal", "contract.pdf");
        var docResponse = buildDocumentResponse(3L, "DOC-003", "Contract", Status.DRAFT);

        when(documentService.createDoc(any(DocumentCreationRequest.class))).thenReturn(docResponse);

        mockMvc.perform(post(DOCUMENT_BASE)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.code").value("DOC-003"))
                .andExpect(jsonPath("$.data.title").value("Contract"));

        verify(documentService, times(1)).createDoc(any(DocumentCreationRequest.class));
    }

    @Test
    @DisplayName("POST /documents - STAFF creates document and returns 200")
    @WithMockUser(authorities = "STAFF")
    void createDocument_asStaff_returnsOk() throws Exception {
        var request = new DocumentCreationRequest("DOC-004", "Memo", "A memo", "HR", "memo.pdf");
        var docResponse = buildDocumentResponse(4L, "DOC-004", "Memo", Status.DRAFT);

        when(documentService.createDoc(any(DocumentCreationRequest.class))).thenReturn(docResponse);

        mockMvc.perform(post(DOCUMENT_BASE)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.code").value("DOC-004"));
    }

    @Test
    @DisplayName("POST /documents - USER role receives 403")
    @WithMockUser(authorities = "USER")
    void createDocument_asUser_returnsForbidden() throws Exception {
        var request = new DocumentCreationRequest("DOC-005", "Note", "A note", "General", "note.pdf");

        mockMvc.perform(post(DOCUMENT_BASE)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    // -------------------------------------------------------------------------
    // PATCH /documents/{id}
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("PATCH /documents/{id} - ADMIN updates document and returns success message")
    @WithMockUser(authorities = "ADMIN")
    void updateDocument_asAdmin_returnsOk() throws Exception {
        var request = new DocumentUpdateRequest("Updated Title", "Updated Desc", Status.APPROVED, "updated.pdf");

        doNothing().when(documentService).updateDoc(eq(1L), any(DocumentUpdateRequest.class));

        mockMvc.perform(patch(DOCUMENT_BASE + "/{id}", 1L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("Document updated successfully"));

        verify(documentService, times(1)).updateDoc(eq(1L), any(DocumentUpdateRequest.class));
    }

    @Test
    @DisplayName("PATCH /documents/{id} - unauthenticated user receives 401")
    void updateDocument_unauthenticated_returnsUnauthorized() throws Exception {
        var request = new DocumentUpdateRequest("Title", "Desc", Status.DRAFT, "file.pdf");

        mockMvc.perform(patch(DOCUMENT_BASE + "/{id}", 1L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    // -------------------------------------------------------------------------
    // DELETE /documents/{id}
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("DELETE /documents/{id} - ADMIN deletes document and returns success message")
    @WithMockUser(authorities = "ADMIN")
    void deleteDocument_asAdmin_returnsOk() throws Exception {
        doNothing().when(documentService).deleteDoc(1L);

        mockMvc.perform(delete(DOCUMENT_BASE + "/{id}", 1L)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("Document deleted successfully"));

        verify(documentService, times(1)).deleteDoc(1L);
    }

    @Test
    @DisplayName("DELETE /documents/{id} - STAFF receives 403")
    @WithMockUser(authorities = "STAFF")
    void deleteDocument_asStaff_returnsForbidden() throws Exception {
        mockMvc.perform(delete(DOCUMENT_BASE + "/{id}", 1L)
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("DELETE /documents/{id} - unauthenticated user receives 401")
    void deleteDocument_unauthenticated_returnsUnauthorized() throws Exception {
        mockMvc.perform(delete(DOCUMENT_BASE + "/{id}", 1L)
                        .with(csrf()))
                .andExpect(status().isUnauthorized());
    }

    // -------------------------------------------------------------------------
    // Helper
    // -------------------------------------------------------------------------

    private DocumentResponse buildDocumentResponse(Long id, String code, String title, Status status) {
        return new DocumentResponse(id, code, title, "Description", "General", status, title.toLowerCase() + ".pdf", LocalDateTime.now(), 1L);
    }
}
