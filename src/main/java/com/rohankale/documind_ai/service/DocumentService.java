package com.rohankale.documind_ai.service;

import com.rohankale.documind_ai.dto.DocumentDownloadResponse;
import com.rohankale.documind_ai.dto.DocumentResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface DocumentService {

    String uploadDocument(MultipartFile file) throws IOException;

    List<DocumentResponse> getAllDocuments();

    DocumentResponse getDocumentById(Long id);

    DocumentDownloadResponse downloadDocument(Long id);

   public void deleteDocument(Long id);

}
