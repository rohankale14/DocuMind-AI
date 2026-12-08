package com.rohankale.documind_ai.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.IOException;

@Service
public class DocumentParserService {

    public String extractPdfText(byte[] fileData) throws IOException{

        try (PDDocument document = Loader.loadPDF(fileData)){

            PDFTextStripper pdfTextStripper = new PDFTextStripper();

            return pdfTextStripper.getText(document);
        }
    }

    public String extractDocxText(byte[] fileData) throws IOException{

        try (XWPFDocument document = new XWPFDocument(
                new ByteArrayInputStream(fileData));
             XWPFWordExtractor extractor =
                new XWPFWordExtractor(document)){

              return extractor.getText();
        }
    }
}
