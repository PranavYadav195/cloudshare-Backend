package com.example.cloudshare.controller;

import com.example.cloudshare.documents.UserCredits;
import com.example.cloudshare.dto.FileMetadataDTO;
import com.example.cloudshare.services.FIleMetadataService;
import com.example.cloudshare.services.UserCreditsService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.UrlResource;

import java.net.MalformedURLException;
import java.nio.file.Path;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/files")
public class FileController {

    // Make these final so Lombok can inject them
    private final FIleMetadataService fIleMetadataService;
    private final UserCreditsService userCreditsService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFiles(@RequestPart("files") MultipartFile[] files) throws IOException {
        Map<String, Object> response = new HashMap<>();

        // Call the service to handle file upload
        List<FileMetadataDTO> list = fIleMetadataService.uploadFiles(files);

        // Get remaining credits
        UserCredits finalCredits = userCreditsService.getUserCredits();

        response.put("files", list);
        response.put("remainingCredit", finalCredits.getCredits());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/my")
    public ResponseEntity<?> getFilesForCurrentUser(){
        List<FileMetadataDTO> files=fIleMetadataService.getFiles();
        return ResponseEntity.ok(files);
    }
    @GetMapping("/public/{id}")
    public ResponseEntity<?> getPublicFile(@PathVariable String id){
      FileMetadataDTO file=fIleMetadataService.getPublicFile(id);
      return ResponseEntity.ok(file);
    }
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> download(@PathVariable String id) throws MalformedURLException {
        FileMetadataDTO downlaoableFile=fIleMetadataService.getDownloadingFile(id);
        Path path=Paths.get(downlaoableFile.getFileLocation());
         Resource resource=new UrlResource(path.toUri());
         return ResponseEntity.ok()
                 .contentType(MediaType.APPLICATION_OCTET_STREAM)
                 .header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\""+downlaoableFile.getName()+"\"")
                 .body(resource);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFile(@PathVariable String id){
        fIleMetadataService.deleteFile(id);
        return ResponseEntity.noContent().build();
    }
    @PatchMapping("/{id}/toggle-public")
    public ResponseEntity<?> togglePublic(@PathVariable String id){
        FileMetadataDTO file=fIleMetadataService.togglePublic(id);
        return ResponseEntity.ok(file);

    }
}
