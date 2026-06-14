package com.onushiddhanto.service;

import com.onushiddhanto.dto.request.UpdateProfileRequest;
import com.onushiddhanto.dto.response.MyProfileResponse;
import com.onushiddhanto.dto.response.ProfileResponse;

public interface ProfileService {

    MyProfileResponse getMyProfile(String email);

    MyProfileResponse updateProfile(UpdateProfileRequest request, String email);

    ProfileResponse getPublicProfile(String username);
}
