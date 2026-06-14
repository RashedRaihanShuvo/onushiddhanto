package com.onushiddhanto.controller;

import com.onushiddhanto.dto.request.UpdateProfileRequest;
import com.onushiddhanto.dto.response.MyProfileResponse;
import com.onushiddhanto.dto.response.ProfileResponse;
import com.onushiddhanto.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    /**
     * GET /api/profile/me
     * Returns the authenticated user's full profile including private fields (email, avgSolveTime).
     */
    @GetMapping("/me")
    public ResponseEntity<MyProfileResponse> getMyProfile(Authentication auth) {
        return ResponseEntity.ok(profileService.getMyProfile(auth.getName()));
    }

    /**
     * PUT /api/profile/me
     * Partial update — only non-null fields in the request body are applied.
     */
    @PutMapping("/me")
    public ResponseEntity<MyProfileResponse> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            Authentication auth) {
        return ResponseEntity.ok(profileService.updateProfile(request, auth.getName()));
    }

    /**
     * GET /api/profile/{username}
     * Public profile — no authentication required.
     */
    @GetMapping("/{username}")
    public ResponseEntity<ProfileResponse> getPublicProfile(@PathVariable String username) {
        return ResponseEntity.ok(profileService.getPublicProfile(username));
    }
}
