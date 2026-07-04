package com.example.tmp.controller;

import com.example.tmp.enums.Status;
import com.example.tmp.payload.response.DocCountedByStatusResponse;
import com.example.tmp.service.DocumentReportService;
import com.example.tmp.util.ApiResponse;
import com.example.tmp.util.ResponseHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.example.tmp.util.RestEndPoint.COUNT_BY_STATUS;
import static com.example.tmp.util.RestEndPoint.DOCUMENT_REPORTING;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = DOCUMENT_REPORTING)
public class DocumentReportController {

    private final DocumentReportService documentReportService;

    @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF')")
    @GetMapping(COUNT_BY_STATUS)
    public ResponseEntity<ApiResponse<List<DocCountedByStatusResponse>>> reportDocCountedByStatus(
            @RequestParam(required = false) Status status
    ) {
        var response = documentReportService.countedByStatus(status);
        return ResponseEntity.ok(ResponseHandler.successResponse(response));
    }
}
