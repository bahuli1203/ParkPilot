package com.parkpilot.service.interfaces;

import com.parkpilot.dto.ProfileRequest;
import com.parkpilot.dto.UserResponse;
import java.util.List;

public interface UserService {
    UserResponse getUserProfile(Long id);
    UserResponse updateProfile(Long id, ProfileRequest request);
    List<UserResponse> getAllUsers();
}
