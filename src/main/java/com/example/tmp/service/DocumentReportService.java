package com.example.tmp.service;

import com.example.tmp.enums.Status;
import com.example.tmp.payload.response.DocCountedByStatusResponse;

import java.util.List;

public interface DocumentReportService {
    List<DocCountedByStatusResponse> countedByStatus(Status status);
}
