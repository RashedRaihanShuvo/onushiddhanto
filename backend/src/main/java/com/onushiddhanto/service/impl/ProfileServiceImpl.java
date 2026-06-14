package com.onushiddhanto.service.impl;

import com.onushiddhanto.dto.request.UpdateProfileRequest;
import com.onushiddhanto.dto.response.MyProfileResponse;
import com.onushiddhanto.dto.response.ProfileResponse;
import com.onushiddhanto.entity.CategoryRating;
import com.onushiddhanto.entity.StudentProfile;
import com.onushiddhanto.entity.User;
import com.onushiddhanto.exception.DuplicateResourceException;
import com.onushiddhanto.exception.ResourceNotFoundException;
import com.onushiddhanto.repository.CategoryRatingRepository;
import com.onushiddhanto.repository.StudentProfileRepository;
import com.onushiddhanto.repository.UserRepository;
import com.onushiddhanto.service.ProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final CategoryRatingRepository categoryRatingRepository;

    @Override
    @Transactional(readOnly = true)
    public MyProfileResponse getMyProfile(String email) {
        User user = findUserByEmail(email);
        return buildMyProfileResponse(user);
    }

    @Override
    @Transactional
    public MyProfileResponse updateProfile(UpdateProfileRequest request, String email) {
        User user = findUserByEmail(email);
        String oldUsername = user.getUsername();

        if (request.username() != null && !request.username().isBlank()
                && !request.username().equals(oldUsername)) {
            if (userRepository.existsByUsername(request.username())) {
                throw new DuplicateResourceException("এই ইউজারনেম ইতিমধ্যে ব্যবহার হচ্ছে");
            }
            user.setUsername(request.username());
            evictPublicProfile(oldUsername);
        }

        if (request.name() != null && !request.name().isBlank()) {
            user.setName(request.name().trim());
        }
        if (request.grade() != null) {
            user.setGrade(request.grade().isBlank() ? null : request.grade());
        }
        if (request.institution() != null) {
            user.setInstitution(request.institution().isBlank() ? null : request.institution());
        }

        userRepository.save(user);

        if (request.bio() != null) {
            StudentProfile profile = studentProfileRepository
                    .findByStudentId(user.getId())
                    .orElseGet(() -> StudentProfile.builder().student(user).build());
            profile.setBio(request.bio().isBlank() ? null : request.bio());
            studentProfileRepository.save(profile);
        }

        log.info("Profile updated: userId={} username={}", user.getId(), user.getUsername());
        return buildMyProfileResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "public-profile", key = "#username")
    public ProfileResponse getPublicProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", username));
        return buildProfileResponse(user);
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    @CacheEvict(value = "public-profile", key = "#username")
    public void evictPublicProfile(String username) {
        // called before username changes to purge old cached entry
    }

    private ProfileResponse buildProfileResponse(User user) {
        StudentProfile profile = studentProfileRepository.findByStudentId(user.getId()).orElse(null);
        return new ProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getName(),
                user.getGrade(),
                user.getInstitution(),
                profile != null ? profile.getBio() : null,
                user.getOverallRating(),
                profile != null ? profile.getTotalSolved() : 0,
                profile != null ? profile.getTotalSubmissions() : 0,
                profile != null ? profile.getContestsParticipated() : 0,
                getCategoryRatings(user.getId()),
                user.getCreatedAt()
        );
    }

    private MyProfileResponse buildMyProfileResponse(User user) {
        StudentProfile profile = studentProfileRepository.findByStudentId(user.getId()).orElse(null);
        return new MyProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getName(),
                user.getEmail(),
                user.getGrade(),
                user.getInstitution(),
                profile != null ? profile.getBio() : null,
                user.getOverallRating(),
                profile != null ? profile.getTotalSolved() : 0,
                profile != null ? profile.getTotalSubmissions() : 0,
                profile != null ? profile.getContestsParticipated() : 0,
                profile != null ? profile.getAvgSolveTimeSeconds() : null,
                getCategoryRatings(user.getId()),
                user.getCreatedAt()
        );
    }

    private Map<String, Integer> getCategoryRatings(UUID studentId) {
        return categoryRatingRepository.findByStudentId(studentId)
                .stream()
                .collect(Collectors.toMap(
                        cr -> cr.getCategory().name(),
                        CategoryRating::getRating));
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));
    }
}
