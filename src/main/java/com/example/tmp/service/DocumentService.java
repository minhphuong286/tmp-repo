package com.example.tmp.service;

import com.example.tmp.payload.request.DocumentCreationRequest;
import com.example.tmp.payload.request.DocumentFilterRequest;
import com.example.tmp.payload.request.DocumentUpdateRequest;
import com.example.tmp.payload.response.DocumentResponse;
import com.example.tmp.payload.response.PageResponse;

import java.util.List;

public interface DocumentService {
    List<DocumentResponse> getAllDocuments();

    PageResponse<DocumentResponse> getDocuments(DocumentFilterRequest filter);

    DocumentResponse getDocumentById(Long id);

    DocumentResponse createDoc(DocumentCreationRequest request);

    void updateDoc(Long id, DocumentUpdateRequest request);

    void deleteDoc(Long id);
}
