package com.example.tmp.service.impl;

import com.example.tmp.converter.DocumentConverter;
import com.example.tmp.enums.Status;
import com.example.tmp.payload.response.DocCountedByStatusResponse;
import com.example.tmp.repository.DocumentRepository;
import com.example.tmp.repository.projection.DocCountByStatusProj;
import com.example.tmp.service.DocumentReportService;
import com.example.tmp.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.example.tmp.util.SecurityUtils.isAdmin;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentReportServiceImpl implements DocumentReportService {
    private final DocumentRepository documentRepository;

    @Override
    public List<DocCountedByStatusResponse> countedByStatus(Status status) {
        List<DocCountByStatusProj> result;
        if (isAdmin()) {
            result = documentRepository.countByStatus(status, null);
        } else {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            result = documentRepository.countByStatus(status, currentUserId);
        }
        return DocumentConverter.countedByStatuses(result);
    }
}
