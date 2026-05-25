package com.ecopulse.backend.controller;

import com.ecopulse.backend.model.Dataset;
import com.ecopulse.backend.repository.DatasetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/datasets")
public class DatasetController {

    @Autowired
    private DatasetRepository datasetRepository;

    @Autowired
    private com.ecopulse.backend.service.DatasetParserService datasetParserService;

    private final File uploadDir = new File("data/uploads");

    public DatasetController() {
        if (!uploadDir.exists()) uploadDir.mkdirs();
    }

    @PostMapping("/upload")
    public ResponseEntity<?> upload(@RequestParam("file") MultipartFile file,
                                    @RequestParam(value = "title", required = false) String title,
                                    @RequestParam(value = "type", required = false) String type,
                                    Authentication auth) throws IOException {
        String username = auth != null ? auth.getName() : "anonymous";
        String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        File dest = new File(uploadDir, filename);
        file.transferTo(dest);

        Dataset d = new Dataset();
        d.setTitle(title == null ? file.getOriginalFilename() : title);
        d.setFileName(filename);
        d.setUploadedBy(username);
        d.setUploadDate(LocalDateTime.now());
        d.setDatasetType(type);
        datasetRepository.save(d);

        Map<String, Object> summary = Map.of();
        try {
            summary = datasetParserService.summarizeFile(dest);
        } catch (Exception ignored) {
        }

        return ResponseEntity.ok(Map.of("dataset", d, "summary", summary));
    }

    @GetMapping
    public ResponseEntity<?> list() {
        return ResponseEntity.ok(datasetRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        return datasetRepository.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!datasetRepository.existsById(id)) return ResponseEntity.notFound().build();
        datasetRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
