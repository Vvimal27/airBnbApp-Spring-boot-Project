package com.vimal.projects.airBnbApp.service;

import com.vimal.projects.airBnbApp.dto.ProfileUpdateRequestDto;
import com.vimal.projects.airBnbApp.dto.UserDto;
import com.vimal.projects.airBnbApp.entity.User;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface UserService extends UserDetailsService {

    User getUserById(Long id );

    void updateProfile(ProfileUpdateRequestDto profileUpdateRequestDto);

    UserDto getMyProfile();
}
