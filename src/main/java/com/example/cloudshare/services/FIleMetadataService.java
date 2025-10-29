package com.example.cloudshare.services;

import com.example.cloudshare.documents.FileMetaDocument;
import com.example.cloudshare.documents.ProfileDocument;
import com.example.cloudshare.dto.FileMetadataDTO;
import com.example.cloudshare.repository.FileMetaDataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FIleMetadataService {

    private final ProfileService profileService;
    private final UserCreditsService userCreditsService;
    private final FileMetaDataRepository fileMetaDataRepository;
    public List<FileMetadataDTO> uploadFiles(MultipartFile files[]) throws IOException {
        ProfileDocument currentProfie=profileService.getCurrentProfile();
        List<FileMetaDocument> savedFiles=new ArrayList<>();
        if(!userCreditsService.hasEnoughCredits(files.length)){
            throw new RuntimeException("Not Enough credits to upload files please purchase more crdits");

        }

        Path upoadPath=Paths.get("upload").toAbsolutePath().normalize();
        Files.createDirectories(upoadPath);
        for(MultipartFile file:files){
            String fileName=UUID.randomUUID()+"."+ StringUtils.getFilenameExtension(file.getOriginalFilename());
            Path targetLocation=upoadPath.resolve(fileName);
            Files.copy(file.getInputStream(),targetLocation, StandardCopyOption.REPLACE_EXISTING);
            FileMetaDocument fileMetadata= FileMetaDocument.builder()
                    .fileLocation(targetLocation.toString())
                    .name(file.getOriginalFilename())
                    .size(file.getSize())
                    .type(file.getContentType())
                    .clerkId(currentProfie.getClerkId())
                    .isPublic(false)
                    .uploadedAt(LocalDateTime.now())
                    .build();

            //TODO:consume one credit for each file upload
            userCreditsService.consumeCredits();
            savedFiles.add(fileMetaDataRepository.save(fileMetadata));

        }
        return savedFiles.stream().map(fileMetaDocument -> mapToDTO(fileMetaDocument))
                .collect(Collectors.toList());



    }

    private FileMetadataDTO mapToDTO(FileMetaDocument fileMetaDocument) {
         return FileMetadataDTO.builder()
                 .id(fileMetaDocument.getId())
                .fileLocation(fileMetaDocument.getFileLocation())
                .name(fileMetaDocument.getName())
                .size(fileMetaDocument.getSize())
                .type(fileMetaDocument.getType())
                .clerkId(fileMetaDocument.getClerkId())
                .isPublic(fileMetaDocument.getIsPublic())
                .uploadedAt(fileMetaDocument.getUploadedAt())
                .build();
    }
    public List<FileMetadataDTO> getFiles(){
        ProfileDocument currentProfile=profileService.getCurrentProfile();
        List<FileMetaDocument> files=fileMetaDataRepository.findByClerkId(currentProfile.getClerkId());
        return files.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    public FileMetadataDTO getPublicFile(String id){
        Optional<FileMetaDocument> fileOptional=fileMetaDataRepository.findById(id);
        System.out.println(fileOptional.get().getIsPublic());
        if(fileOptional.isEmpty() || !fileOptional.get().getIsPublic()){
            throw new RuntimeException("enable to get the file");
        }
        FileMetaDocument document=fileOptional.get();
        return mapToDTO(document);
    }

    public FileMetadataDTO getDownloadingFile(String id){
        FileMetaDocument file=fileMetaDataRepository.findById(id).orElseThrow(()-> new RuntimeException("file not found"));
        return mapToDTO(file);

    }

    public void deleteFile(String id){
        try{
            ProfileDocument currentProfile=profileService.getCurrentProfile();
            FileMetaDocument file = fileMetaDataRepository.findById(id).orElseThrow(()-> new RuntimeException("file not found"));
             if(!file.getClerkId().equals(currentProfile.getClerkId())){
                 throw new RuntimeException("file is not belong to current user");


             }
             Path filepath=Paths.get(file.getFileLocation());
             Files.deleteIfExists(filepath);

             fileMetaDataRepository.deleteById(id);

        }catch(Exception e){
           throw new RuntimeException("Error deleting the file");
        }
    }
    public FileMetadataDTO togglePublic(String id){
        FileMetaDocument file=fileMetaDataRepository.findById(id).orElseThrow(()->new RuntimeException("file not found"));
        file.setIsPublic(!file.getIsPublic());
        fileMetaDataRepository.save(file);
        return mapToDTO(file);

    }
}
