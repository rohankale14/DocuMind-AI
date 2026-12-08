package com.rohankale.documind_ai.dto;

public class DocumentDownloadResponse {

    private String fileName;
    private String contentType;
    private byte[] fileData;

    public DocumentDownloadResponse(String fileName,
                                    String contentType,
                                    byte[] fileData) {
        this.fileName = fileName;
        this.contentType = contentType;
        this.fileData = fileData;
    }

    public String getFileName() {
        return fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public byte[] getFileData() {
        return fileData;
    }
}
