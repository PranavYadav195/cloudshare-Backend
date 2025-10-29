package com.example.cloudshare.controller;

import com.example.cloudshare.dto.ProfileDTO;
import com.example.cloudshare.services.ProfileService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ProfileController {
    private final ProfileService profileService;
    @PostMapping("/register")
    public ResponseEntity<?> registerProfile(@RequestBody ProfileDTO profileDTO){
        boolean exits=profileService.existByClerkId(profileDTO.getClerkId());
       HttpStatus status= exits ? HttpStatus.OK : HttpStatus.CREATED;
        ProfileDTO savedPofile= profileService.createProfile(profileDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedPofile);
    }
}

