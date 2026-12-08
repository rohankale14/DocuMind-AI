package com.rohankale.documind_ai.entity;

import jakarta.persistence.*;

import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "documents")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;

    private String contentType;

    @Column(columnDefinition = "LONGBLOB")
    private byte[] fileData;

    @Column(columnDefinition = "LONGTEXT")
    private String extractedText;

    private LocalDateTime uploadAt;

    @OneToMany(mappedBy = "document", cascade = CascadeType.REMOVE)
    private List<DocumentChunk> chunks = new ArrayList<>();


    public Document()
    {

    }

    public Document( String fileName, String contentType, byte[] fileData,  String extractedText, LocalDateTime uploadAt ) {

        this.fileName = fileName;
        this.contentType = contentType;
        this.fileData = fileData;
        this.uploadAt = uploadAt;
        this.extractedText = extractedText;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public byte[] getFileData() {
        return fileData;
    }

    public void setFileData(byte[] fileData) {
        this.fileData = fileData;
    }

    public LocalDateTime getUploadAt() {
        return uploadAt;
    }

    public void setUploadAt(LocalDateTime uploadAt) {
        this.uploadAt = uploadAt;
    }

    public String getExtractedText() {
        return extractedText;
    }

    public void setExtractedText(String extractedText) {
        this.extractedText = extractedText;
    }
}
