package com.parameshwar.aiAgentHub.service;

import java.io.IOException;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PdfService {

    public String extractText(MultipartFile file) throws IOException {

        // Read the uploaded PDF
        try (PDDocument document =
                Loader.loadPDF(file.getBytes())) {

            // Extract text from PDF
            PDFTextStripper stripper = new PDFTextStripper();

            return stripper.getText(document);
        }
    }
}