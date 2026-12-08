package com.rohankale.documind_ai.service;

import com.rohankale.documind_ai.dto.DocumentDownloadResponse;
import com.rohankale.documind_ai.dto.DocumentResponse;
import com.rohankale.documind_ai.entity.Document;
import com.rohankale.documind_ai.repository.DocumentRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DocumentServiceImpl implements DocumentService{

    private final DocumentRepository documentRepository;
    private final DocumentParserService documentParserService;
    private final DocumentChunkingService documentChunkingService;

    public DocumentServiceImpl(DocumentRepository documentRepository, DocumentParserService documentParserService, DocumentChunkingService documentChunkingService)
    {
        this.documentRepository = documentRepository;
        this.documentParserService = documentParserService;
        this.documentChunkingService = documentChunkingService;
    }

    @Transactional
    @Override
    public String uploadDocument(MultipartFile file) throws IOException {

            if (file == null || file.isEmpty()) {
                throw new IllegalArgumentException("File cannot be empty");
            }

            String fileName = file.getOriginalFilename();

            if (fileName == null ||
                    !(fileName.toLowerCase().endsWith(".pdf") ||
                            fileName.toLowerCase().endsWith(".docx"))) {

                throw new IllegalArgumentException(
                        "Only PDF and DOCX files are allowed");
            }
        byte[] fileData = file.getBytes();
        String extractedText;

        if (fileName.toLowerCase().endsWith(".pdf")) {
            extractedText = documentParserService.extractPdfText(fileData);
        } else {
            extractedText = documentParserService.extractDocxText(fileData);
        }

        Document document = new Document(
                fileName,
                file.getContentType(),
                fileData,
                extractedText,
                LocalDateTime.now()
        );

         Document savedDocument =   documentRepository.save(document);

        List<String> chunks = documentChunkingService
                .splitTextIntoChunks(savedDocument.getExtractedText());

        documentChunkingService.saveChunks(chunks, savedDocument);

        return "Document uploaded successfully. ID: "
                + savedDocument.getId();
        }

    @Override
    public List<DocumentResponse> getAllDocuments() {

        return documentRepository.findAll()
                .stream()
                .map(document -> new DocumentResponse(
                        document.getId(),
                        document.getFileName(),
                        document.getContentType(),
                        document.getUploadAt()
                )).toList();
    }

    @Override
    public DocumentResponse getDocumentById(Long id) {

        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Document not found with ID: " + id
                ));

        return new DocumentResponse(
                document.getId(),
                document.getFileName(),
                document.getContentType(),
                document.getUploadAt()
        );
    }

    @Override
    public DocumentDownloadResponse downloadDocument(Long id) {

        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Document not found with ID: " + id
                ));

               return new DocumentDownloadResponse(
                       document.getFileName(),
                       document.getContentType(),
                       document.getFileData()
               );
    }

    @Override
    public void deleteDocument(Long id)
    {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Document not found with ID: " + id
                ));

        documentRepository.delete(document);
    }
}

