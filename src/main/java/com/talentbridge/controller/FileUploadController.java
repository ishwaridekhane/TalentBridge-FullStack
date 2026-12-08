package com.talentbridge.controller;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Locale;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4200")
public class FileUploadController {

    @PostMapping("/extract")
    public Map<String, String> extract(
            @RequestParam("file") MultipartFile file) {

        if (file.isEmpty() || file.getSize() > 5 * 1024 * 1024) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Upload a file under 5 MB.");
        }

        String name = file.getOriginalFilename() == null
            ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);

        String text;

        try {
            if (name.endsWith(".pdf")) {
                try (PDDocument document = Loader.loadPDF(file.getBytes())) {
                    text = new PDFTextStripper().getText(document);
                }
            } else if (name.endsWith(".txt")) {
                text = new String(file.getBytes(), StandardCharsets.UTF_8);
            } else {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Only PDF and TXT are supported.");
            }
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Unable to read this file.");
        }

        if (text.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "No readable text found.");
        }

        return Map.of("text", text.trim());
    }
}
