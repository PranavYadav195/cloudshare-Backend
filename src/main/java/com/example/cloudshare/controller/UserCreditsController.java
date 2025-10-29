package com.example.cloudshare.controller;

import com.example.cloudshare.documents.UserCredits;
import com.example.cloudshare.dto.UserCreditsDTO;
import com.example.cloudshare.services.UserCreditsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserCreditsController {
    private final  UserCreditsService userCreditsService;
    @GetMapping("/credits")
    public ResponseEntity<?> getUserCredits(){

        UserCredits userCredits= userCreditsService.getUserCredits();
        UserCreditsDTO response=UserCreditsDTO.builder().credits(userCredits.getCredits())
                .plan(userCredits.getPlan())
                .build();
        return ResponseEntity.ok(response);
    }
}
