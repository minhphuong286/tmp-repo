package com.example.tmp.controller;

import com.example.tmp.enums.Status;
import com.example.tmp.payload.request.DocumentCreationRequest;
import com.example.tmp.payload.request.DocumentFilterRequest;
import com.example.tmp.payload.request.DocumentUpdateRequest;
import com.example.tmp.payload.response.DocumentResponse;
import com.example.tmp.payload.response.PageResponse;
import com.example.tmp.service.DocumentService;
import com.example.tmp.util.ApiResponse;
import com.example.tmp.util.ResponseHandler;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static com.example.tmp.util.RestEndPoint.DOCUMENT_BASE;
import static com.example.tmp.util.RestEndPoint.DOCUMENT_BY_ID;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = DOCUMENT_BASE)
public class DocumentController {
    private final DocumentService documentService;

    @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF')")
    @GetMapping()
    public ResponseEntity<ApiResponse<PageResponse<DocumentResponse>>> getDocuments(
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        var filter = new DocumentFilterRequest(status, category, search, page, size, sortBy, sortDir);
        var response = documentService.getDocuments(filter);
        return ResponseEntity.ok(ResponseHandler.successResponse(response));
    }


    @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF')")
    @GetMapping(DOCUMENT_BY_ID)
    public ResponseEntity<ApiResponse<DocumentResponse>> getDocument(@PathVariable Long id) {
        return ResponseEntity.ok(ResponseHandler.successResponse(documentService.getDocumentById(id)));
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF')")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<DocumentResponse>> createDocument(
            @ModelAttribute @Valid DocumentCreationRequest request
    ) {
        var response = documentService.createDoc(request);
        return ResponseEntity.ok(ResponseHandler.successResponse(response));
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF')")
    @PatchMapping(DOCUMENT_BY_ID)
    public ResponseEntity<ApiResponse<Void>> updateDocument(
            @PathVariable Long id, @RequestBody DocumentUpdateRequest request
    ) {
        documentService.updateDoc(id, request);
        return ResponseEntity.ok(ResponseHandler.successResponse("Document updated successfully"));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping(DOCUMENT_BY_ID)
    public ResponseEntity<ApiResponse<Void>> deleteDocument(@PathVariable Long id) {
        documentService.deleteDoc(id);
        return ResponseEntity.ok(ResponseHandler.successResponse("Document deleted successfully"));
    }


}
