package com.example.loginsystem.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DocumentProcessingService {
    
    private final Map<String, DocumentInfo> documentStorage = new ConcurrentHashMap<>();
    
    public String processDocument(MultipartFile file) {
        try {
            String filename = file.getOriginalFilename();
            System.out.println("=== PROCESSING FILE: " + filename + " ===");
            
            if (file.isEmpty()) {
                throw new IllegalArgumentException("File is empty: " + filename);
            }
            
            String content = extractTextFromFile(file);
            
            // Enhanced debugging for all file types
            System.out.println("File: " + filename);
            System.out.println("Size: " + file.getSize() + " bytes");
            System.out.println("Extracted content length: " + content.length() + " characters");
            
            // Special debugging for Pale Stranger PDF
            if (filename != null && filename.toLowerCase().contains("pale-stranger")) {
                System.out.println("🔍 PALE STRANGER PDF DETECTED!");
                System.out.println("Contains 'Trixie': " + content.toLowerCase().contains("trixie"));
                System.out.println("Contains 'pale': " + content.toLowerCase().contains("pale"));
                System.out.println("Contains 'stranger': " + content.toLowerCase().contains("stranger"));
                System.out.println("Contains 'diner': " + content.toLowerCase().contains("diner"));
                System.out.println("First 300 characters:");
                System.out.println(content.substring(0, Math.min(300, content.length())));
            }
            
            if (content.trim().isEmpty()) {
                throw new IllegalArgumentException("No text content extracted from file: " + filename);
            }
            
            String documentId = UUID.randomUUID().toString();
            DocumentInfo docInfo = new DocumentInfo(documentId, filename, content, new Date());
            documentStorage.put(documentId, docInfo);
            
            System.out.println("✅ Successfully stored: " + filename + " (ID: " + documentId + ")");
            System.out.println("Total documents in storage: " + documentStorage.size());
            
            return "Document processed successfully: " + filename;
            
        } catch (Exception e) {
            System.err.println("❌ Failed to process document: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to process document: " + e.getMessage(), e);
        }
    }
    
    private String extractTextFromFile(MultipartFile file) throws Exception {
        String filename = file.getOriginalFilename();
        if (filename == null) {
            throw new IllegalArgumentException("File name is null");
        }
        
        String lowerFilename = filename.toLowerCase();
        
        try (InputStream inputStream = file.getInputStream()) {
            if (lowerFilename.endsWith(".pdf")) {
                return extractFromPDF(file, inputStream);
            } else if (lowerFilename.endsWith(".docx")) {
                return extractFromDOCX(file, inputStream);
            } else if (lowerFilename.endsWith(".doc")) {
                return extractFromDOC(file, inputStream);
            } else if (lowerFilename.endsWith(".txt")) {
                return extractFromTXT(file);
            } else {
                throw new IllegalArgumentException("Unsupported file type: " + filename + 
                    ". Supported formats: PDF, DOCX, DOC, TXT");
            }
        }
    }
    
    // FIXED: Using PDFBox 2.0.29 syntax
    private String extractFromPDF(MultipartFile file, InputStream inputStream) throws Exception {
        try (PDDocument document = PDDocument.load(inputStream)) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            
            String text = stripper.getText(document);
            
            System.out.println("📄 PDF Processing Details:");
            System.out.println("- File: " + file.getOriginalFilename());
            System.out.println("- Pages: " + document.getNumberOfPages());
            System.out.println("- Encrypted: " + document.isEncrypted());
            System.out.println("- Extracted characters: " + text.length());
            
            if (text.trim().length() < 50) {
                System.out.println("⚠️ WARNING: Very short text extracted. PDF might be image-based.");
                System.out.println("Raw extracted text: '" + text + "'");
            }
            
            return text;
        }
    }
    
    private String extractFromDOCX(MultipartFile file, InputStream inputStream) throws Exception {
        try (XWPFDocument document = new XWPFDocument(inputStream);
             XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {
            
            String text = extractor.getText();
            System.out.println("📝 DOCX extracted " + text.length() + " characters from: " + file.getOriginalFilename());
            return text;
        }
    }
    
    private String extractFromDOC(MultipartFile file, InputStream inputStream) throws Exception {
        try (HWPFDocument document = new HWPFDocument(inputStream);
             WordExtractor extractor = new WordExtractor(document)) {
            
            String text = extractor.getText();
            System.out.println("📝 DOC extracted " + text.length() + " characters from: " + file.getOriginalFilename());
            return text;
        }
    }
    
    private String extractFromTXT(MultipartFile file) throws Exception {
        String text = new String(file.getBytes(), "UTF-8");
        System.out.println("📄 TXT extracted " + text.length() + " characters from: " + file.getOriginalFilename());
        return text;
    }
    
    /**
     * Enhanced method to get combined content from all documents
     */
    public String getAllDocumentsContentEnhanced() {
        if (documentStorage.isEmpty()) {
            System.out.println("⚠️ No documents in storage");
            return null;
        }
        
        StringBuilder combinedContent = new StringBuilder();
        combinedContent.append("=== MULTI-DOCUMENT ANALYSIS ===\n");
        combinedContent.append("Total Documents: ").append(documentStorage.size()).append("\n\n");
        
        int docCount = 1;
        for (DocumentInfo doc : documentStorage.values()) {
            System.out.println("=== COMBINING DOCUMENT " + docCount + ": " + doc.getFilename() + " ===");
            
            String docHeader = String.format("=== DOCUMENT %d: %s ===\n", docCount, doc.getFilename());
            String docFooter = String.format("\n=== END OF DOCUMENT %d ===\n\n", docCount);
            
            combinedContent.append(docHeader);
            combinedContent.append(doc.getContent());
            combinedContent.append(docFooter);
            
            docCount++;
        }
        
        String finalContent = combinedContent.toString();
        System.out.println("=== FINAL COMBINED CONTENT ===");
        System.out.println("Total documents: " + documentStorage.size());
        System.out.println("Combined length: " + finalContent.length() + " characters");
        
        return finalContent;
    }
    
    // Legacy method for backward compatibility
    public String getAllDocumentsContent() {
        return getAllDocumentsContentEnhanced();
    }
    
    public void clearAllDocuments() {
        int count = documentStorage.size();
        documentStorage.clear();
        System.out.println("🗑️ Cleared " + count + " documents from storage");
    }
    
    public int getDocumentCount() {
        return documentStorage.size();
    }
    
    public List<String> getDocumentNames() {
        return documentStorage.values().stream()
                .map(DocumentInfo::getFilename)
                .toList();
    }
    
    public static class DocumentInfo {
        private final String id;
        private final String filename;
        private final String content;
        private final Date uploadTime;
        
        public DocumentInfo(String id, String filename, String content, Date uploadTime) {
            this.id = id;
            this.filename = filename;
            this.content = content;
            this.uploadTime = uploadTime;
        }
        
        public String getId() { return id; }
        public String getFilename() { return filename; }
        public String getContent() { return content; }
        public Date getUploadTime() { return uploadTime; }
    }
}
