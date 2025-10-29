package com.example.cloudshare.repository;

import com.example.cloudshare.documents.FileMetaDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface FileMetaDataRepository extends MongoRepository<FileMetaDocument,String> {
    List<FileMetaDocument> findByClerkId(String clerkId);
    Long countByClerkId(String clerkId);
}
