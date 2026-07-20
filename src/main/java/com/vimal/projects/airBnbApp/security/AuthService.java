package com.vimal.projects.airBnbApp.security;

import com.vimal.projects.airBnbApp.dto.*;
import com.vimal.projects.airBnbApp.entity.User;
import com.vimal.projects.airBnbApp.entity.enums.Role;
import com.vimal.projects.airBnbApp.repository.UserRepository;
import com.vimal.projects.airBnbApp.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;

    @Transactional
    public UserDto signUp(SignUpRequestDto signUpRequestDto){

        User user= userRepository.findByEmail(signUpRequestDto.getEmail()).orElse(null);

        if (user!=null){
            throw new RuntimeException("User is already present with same emailId");
        }

        User newUser= modelMapper.map(signUpRequestDto,User.class);

        //TODO: assign role dynamic
        newUser.setRoles(Set.of(Role.GUEST));

        newUser.setPassword(passwordEncoder.encode(signUpRequestDto.getPassword()));
        newUser=userRepository.save(newUser);
        return modelMapper.map(newUser, UserDto.class);
    }

    public AuthTokensDto login(LoginDto loginDto){

        //put debug point here any see the console what come under authentication object for better understanding
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDto.getEmail(), loginDto.getPassword())
        );

        User user = (User) authentication.getPrincipal();

//        String[] arr=new String[2];
//        arr[0]=jwtService.generateAccessToken(user);
//        arr[1]=jwtService.generateRefreshToken(user);
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);
        return new AuthTokensDto(accessToken, refreshToken);

    }

    public String refreshToken(String refreshToken){
        Long userId = jwtService.getUserIdFromToken(refreshToken);

        User user = userService.getUserById(userId);
        return jwtService.generateAccessToken(user);
    }

}
