package com.example.hireflow.service;

import com.example.hireflow.exception.ResourceNotFoundException;
import com.example.hireflow.model.Resume;
import com.example.hireflow.model.User;
import com.example.hireflow.repository.ResumeRepository;
import com.example.hireflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final UserRepository   userRepository;

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    public String upload(MultipartFile file, String candidateEmail) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File must not be empty");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.equals("application/pdf")) {
            throw new IllegalArgumentException("Only PDF files are accepted");
        }

        User candidate = getUserByEmail(candidateEmail);

        // Create upload directory if it doesn't exist
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);

        // Generate a unique filename so concurrent uploads never collide
        String storedName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path targetPath = uploadPath.resolve(storedName);
        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

        // Upsert: replace any existing resume
        Resume resume = resumeRepository.findByUserId(candidate.getId())
                .orElse(Resume.builder().user(candidate).build());

        resume.setOriginalFileName(file.getOriginalFilename());
        resume.setStoredFileName(storedName);
        resume.setFilePath(targetPath.toString());
        resume.setContentType(contentType);

        resumeRepository.save(resume);
        log.info("Resume uploaded for user {}: {}", candidateEmail, storedName);
        return "Resume uploaded successfully: " + file.getOriginalFilename();
    }

    public Resource download(Long userId) throws MalformedURLException {
        Resume resume = resumeRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No resume found for user id: " + userId));

        Path filePath = Paths.get(resume.getFilePath()).normalize();
        Resource resource = new UrlResource(filePath.toUri());

        if (!resource.exists() || !resource.isReadable()) {
            throw new ResourceNotFoundException("Resume file is missing from storage");
        }
        return resource;
    }

    public String getContentType(Long userId) {
        return resumeRepository.findByUserId(userId)
                .map(Resume::getContentType)
                .orElse("application/pdf");
    }

    public String getOriginalFileName(Long userId) {
        return resumeRepository.findByUserId(userId)
                .map(Resume::getOriginalFileName)
                .orElse("resume.pdf");
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }
}
