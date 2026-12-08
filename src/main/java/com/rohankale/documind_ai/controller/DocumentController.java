
package com.rohankale.documind_ai.controller;

import com.rohankale.documind_ai.dto.AskQuestionRequest;
import com.rohankale.documind_ai.dto.DocumentDownloadResponse;
import com.rohankale.documind_ai.dto.DocumentResponse;
import com.rohankale.documind_ai.service.DocumentService;
import com.rohankale.documind_ai.service.RagService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("api/documents")
public class DocumentController {

    private final DocumentService documentService;
    private final RagService ragService;

    public DocumentController(
            DocumentService documentService,
            RagService ragService) {

        this.documentService = documentService;
        this.ragService = ragService;
    }

    @GetMapping("/health")
    public String checkHealth() {
        return "DocuMind AI is running !";
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadDocument(
            @RequestParam("file") MultipartFile file) throws IOException {

        String response = documentService.uploadDocument(file);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<DocumentResponse>> getAllDocuments() {

        List<DocumentResponse> documents =
                documentService.getAllDocuments();

        return ResponseEntity.ok(documents);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentResponse> getDocumentById(
            @PathVariable Long id) {

        DocumentResponse document =
                documentService.getDocumentById(id);

        return ResponseEntity.ok(document);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadDocument(@PathVariable Long id) {

        DocumentDownloadResponse response =
                documentService.downloadDocument(id);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(response.getContentType()))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(response.getFileName(), StandardCharsets.UTF_8)
                                .build()
                                .toString()
                )
                .body(response.getFileData());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(@PathVariable Long id) {

        documentService.deleteDocument(id);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{documentId}/ask")
    public String askQuestion(
            @PathVariable Long documentId,
            @RequestBody AskQuestionRequest request) {

        return ragService.askQuestion(
                documentId,
                request.getQuestion()
        );
    }
}
