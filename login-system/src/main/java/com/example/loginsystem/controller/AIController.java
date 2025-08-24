package com.example.loginsystem.controller;

import com.example.loginsystem.service.AIService;
import com.example.loginsystem.service.DocumentProcessingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "http://localhost:3000")
public class AIController {
    
    @Autowired
    private AIService aiService;
    
    @Autowired
    private DocumentProcessingService documentProcessingService;
    
    @PostMapping("/ask")
    public ResponseEntity<Map<String, Object>> askQuestion(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String question = request.get("question");
            if (question == null || question.trim().isEmpty()) {
                response.put("success", false);
                response.put("error", "Question is required");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Get combined content from ALL uploaded documents
            String allDocumentsContent = documentProcessingService.getAllDocumentsContentEnhanced();
            
            System.out.println("=== AI QUERY DEBUG ===");
            System.out.println("Question: " + question);
            System.out.println("Document count: " + documentProcessingService.getDocumentCount());
            System.out.println("Document names: " + documentProcessingService.getDocumentNames());
            System.out.println("Combined content length: " + (allDocumentsContent != null ? allDocumentsContent.length() : 0));
            
            if (allDocumentsContent == null || allDocumentsContent.trim().isEmpty()) {
                response.put("success", false);
                response.put("error", "No documents uploaded. Please upload documents first.");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Pass combined content to AI
            String answer = aiService.askQuestionEnhanced(question, allDocumentsContent);
            
            response.put("success", true);
            response.put("answer", answer);
            response.put("documentsAnalyzed", documentProcessingService.getDocumentCount());
            response.put("documentNames", documentProcessingService.getDocumentNames());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("Error in askQuestion: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("error", "Error processing question: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getSummary() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String allDocumentsContent = documentProcessingService.getAllDocumentsContentEnhanced();
            
            System.out.println("=== SUMMARY DEBUG ===");
            System.out.println("Document count for summary: " + documentProcessingService.getDocumentCount());
            System.out.println("Content length: " + (allDocumentsContent != null ? allDocumentsContent.length() : 0));
            
            if (allDocumentsContent == null || allDocumentsContent.trim().isEmpty()) {
                response.put("success", false);
                response.put("error", "No documents uploaded. Please upload documents first.");
                return ResponseEntity.badRequest().body(response);
            }
            
            String summary = aiService.generateSummaryEnhanced(allDocumentsContent);
            
            response.put("success", true);
            response.put("summary", summary);
            response.put("documentsAnalyzed", documentProcessingService.getDocumentCount());
            response.put("documentNames", documentProcessingService.getDocumentNames());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("Error in getSummary: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("error", "Error generating summary: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @PostMapping("/upload/multiple")
    public ResponseEntity<Map<String, Object>> uploadMultipleFiles(@RequestParam("files") MultipartFile[] files) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            System.out.println("=== MULTI-FILE UPLOAD DEBUG ===");
            System.out.println("Received " + files.length + " files for upload");
            
            int successCount = 0;
            List<String> successFiles = new ArrayList<>();
            List<String> failedFiles = new ArrayList<>();
            
            for (MultipartFile file : files) {
                try {
                    if (file.isEmpty()) {
                        System.err.println("File is empty: " + file.getOriginalFilename());
                        failedFiles.add(file.getOriginalFilename() + " (empty file)");
                        continue;
                    }
                    
                    System.out.println("Processing file: " + file.getOriginalFilename() + " (size: " + file.getSize() + " bytes)");
                    String result = documentProcessingService.processDocument(file);
                    successCount++;
                    successFiles.add(file.getOriginalFilename());
                    System.out.println("✅ Successfully processed: " + file.getOriginalFilename());
                    
                } catch (Exception e) {
                    failedFiles.add(file.getOriginalFilename() + " (" + e.getMessage() + ")");
                    System.err.println("❌ Failed to process: " + file.getOriginalFilename() + " - " + e.getMessage());
                    e.printStackTrace();
                }
            }
            
            System.out.println("Upload completed. Success: " + successCount + "/" + files.length);
            System.out.println("Total documents in storage: " + documentProcessingService.getDocumentCount());
            
            response.put("success", true);
            response.put("message", "Successfully processed " + successCount + " out of " + files.length + " files");
            response.put("totalDocuments", documentProcessingService.getDocumentCount());
            response.put("successCount", successCount);
            response.put("successFiles", successFiles);
            response.put("failedFiles", failedFiles);
            response.put("failCount", files.length - successCount);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("Error in uploadMultipleFiles: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("error", "Error uploading files: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @DeleteMapping("/documents")
    public ResponseEntity<Map<String, Object>> clearAllDocuments() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            int documentCount = documentProcessingService.getDocumentCount();
            System.out.println("=== CLEAR DEBUG ===");
            System.out.println("Clearing " + documentCount + " documents");
            
            documentProcessingService.clearAllDocuments();
            aiService.resetState();
            
            System.out.println("Successfully cleared all documents and reset AI state");
            
            response.put("success", true);
            response.put("message", "All documents cleared and AI assistant reset successfully.");
            response.put("clearedCount", documentCount);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("Error in clearAllDocuments: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("error", "Error clearing documents: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
