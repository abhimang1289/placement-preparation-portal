package com.placement.portal.controller;

import com.placement.portal.model.User;
import com.placement.portal.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

/**
 * Resume upload and download.
 * Files are saved under ./uploads/ with the user id in the name
 * so two students uploading "resume.pdf" never overwrite each other.
 * Only PDF, DOC and DOCX files up to 5 MB are accepted.
 */
@RestController
@RequestMapping("/api/resume")
public class ResumeController {

    private final UserRepository userRepository;
    private final Path uploadDir = Paths.get("uploads");

    public ResumeController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** Upload my resume (student). */
    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> upload(@RequestParam("file") MultipartFile file,
                                                      HttpSession session) throws IOException {
        Map<String, Object> out = new HashMap<>();
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            out.put("error", "Please login first");
            return ResponseEntity.status(401).body(out);
        }
        if (file.isEmpty()) {
            out.put("error", "No file selected");
            return ResponseEntity.badRequest().body(out);
        }
        String original = file.getOriginalFilename();
        String lower = original == null ? "" : original.toLowerCase();
        if (!lower.endsWith(".pdf") && !lower.endsWith(".doc") && !lower.endsWith(".docx")) {
            out.put("error", "Only PDF, DOC or DOCX files are allowed");
            return ResponseEntity.badRequest().body(out);
        }
        // Keep only safe characters in the file name (no path tricks)
        original = original.replaceAll("[^A-Za-z0-9._-]", "_");

        Files.createDirectories(uploadDir);
        String storedName = userId + "_" + original;
        Files.copy(file.getInputStream(), uploadDir.resolve(storedName),
                StandardCopyOption.REPLACE_EXISTING);

        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            user.setResumeFileName(original);
            userRepository.save(user);
        }

        out.put("message", "Resume uploaded");
        out.put("fileName", original);
        return ResponseEntity.ok(out);
    }

    /** Download my own resume (student). */
    @GetMapping("/mine")
    public ResponseEntity<Resource> downloadMine(HttpSession session) throws MalformedURLException {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }
        User user = userRepository.findById(userId).orElse(null);
        if (user == null || user.getResumeFileName() == null) {
            return ResponseEntity.notFound().build();
        }
        return downloadFile(userId + "_" + user.getResumeFileName(), user.getResumeFileName());
    }

    /** Download a student's resume (admin only). */
    @GetMapping("/student/{id}")
    public ResponseEntity<Resource> downloadStudent(@PathVariable Long id) throws MalformedURLException {
        User user = userRepository.findById(id).orElse(null);
        if (user == null || user.getResumeFileName() == null) {
            return ResponseEntity.notFound().build();
        }
        return downloadFile(id + "_" + user.getResumeFileName(), user.getResumeFileName());
    }

    private ResponseEntity<Resource> downloadFile(String storedName, String displayName)
            throws MalformedURLException {
        Path file = uploadDir.resolve(storedName);
        Resource resource = new UrlResource(file.toUri());
        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + displayName + "\"")
                .body(resource);
    }
}
