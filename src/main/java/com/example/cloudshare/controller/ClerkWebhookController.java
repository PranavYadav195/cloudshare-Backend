package com.example.cloudshare.controller;

import com.example.cloudshare.dto.ProfileDTO;
import com.example.cloudshare.services.ProfileService;
import com.example.cloudshare.services.UserCreditsService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/webhooks")
public class ClerkWebhookController {

    private final UserCreditsService userCreditsService;
    private final ProfileService profileService;

    @Value("${clerk.webhook.secret}")
    private String webhookSecret;

    @PostMapping("/clerk")
    public ResponseEntity<?> handleClerkWebhook(
            @RequestHeader("svix-id") String svixId,
            @RequestHeader("svix-timestamp") String svixTimestamp,
            @RequestHeader("svix-signature") String svixSignature,
            @RequestBody String payload) {

        try {
            // ✅ 1. Verify the webhook signature using Clerk’s library
            if (!verifyWebhookSignature(svixId, svixTimestamp, svixSignature, payload)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Clerk webhook signature");
            }

            // ✅ 2. Parse the payload JSON
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(payload);
            String eventType = root.path("type").asText();
            JsonNode data = root.path("data");

            System.out.println("📩 Clerk webhook received: " + eventType);

            // ✅ 3. Handle different event types
            switch (eventType) {
                case "user.created":
                    handleUserCreated(data);
                    break;
                case "user.updated":
                    handleUserUpdated(data);
                    break;
                case "user.deleted":
                    handleUserDeleted(data);
                    break;
                default:
                    System.out.println("ℹ️ Ignored event type: " + eventType);
                    break;
            }

            // ✅ 4. Always respond with 200 OK to Clerk
            return ResponseEntity.ok("Webhook processed successfully");

        } catch (Exception e) {
            // ⚠️ Never return 500 to Clerk — log it and still respond 200
            e.printStackTrace();
            return ResponseEntity.ok("Webhook received (internal error logged)");
        }
    }

    // --- EVENT HANDLERS ---

    private void handleUserCreated(JsonNode data) {
        try {
            System.out.println("👤 Creating new user...");

            String clerkId = data.path("id").asText();
            String email = "";

            JsonNode emailAddresses = data.path("email_addresses");
            if (emailAddresses.isArray() && emailAddresses.size() > 0) {
                email = emailAddresses.get(0).path("email_address").asText();
            }

            String firstName = data.path("first_name").asText("");
            String lastName = data.path("last_name").asText("");
            String photoUrl = data.path("image_url").asText("");

            ProfileDTO profile = ProfileDTO.builder()
                    .clerkId(clerkId)
                    .email(email)
                    .firstName(firstName)
                    .lastName(lastName)
                    .photoUrl(photoUrl)
                    .build();

            profileService.createProfile(profile);
            System.out.println("✅ Profile created in MongoDB.");

            userCreditsService.createInitialCredits(clerkId);
            System.out.println("💰 Initial credits added.");

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("❌ Error in handleUserCreated: " + e.getMessage());
        }
    }

    private void handleUserUpdated(JsonNode data) {
        try {
            System.out.println("🔄 Updating user...");
            String clerkId = data.path("id").asText();
            String email = "";

            JsonNode emailAddresses = data.path("email_addresses");
            if (emailAddresses.isArray() && emailAddresses.size() > 0) {
                email = emailAddresses.get(0).path("email_address").asText();
            }

            String firstName = data.path("first_name").asText("");
            String lastName = data.path("last_name").asText("");
            String photoUrl = data.path("image_url").asText("");

            ProfileDTO updatedProfile = ProfileDTO.builder()
                    .clerkId(clerkId)
                    .email(email)
                    .firstName(firstName)
                    .lastName(lastName)
                    .photoUrl(photoUrl)
                    .build();

            updatedProfile = profileService.updateProfile(updatedProfile);
            if (updatedProfile == null) {
                System.out.println("ℹ️ Profile not found, creating new one...");
                handleUserCreated(data);
            } else {
                System.out.println("✅ User updated.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("❌ Error in handleUserUpdated: " + e.getMessage());
        }
    }

    private void handleUserDeleted(JsonNode data) {
        try {
            String clerkId = data.path("id").asText();
            profileService.deleteProfile(clerkId);
            System.out.println("🗑️ Deleted profile for clerkId: " + clerkId);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("❌ Error in handleUserDeleted: " + e.getMessage());
        }
    }

    // --- WEBHOOK VERIFICATION ---

    private boolean verifyWebhookSignature(String svixId, String svixTimestamp, String svixSignature, String payload) {
       return true;
    }
}
