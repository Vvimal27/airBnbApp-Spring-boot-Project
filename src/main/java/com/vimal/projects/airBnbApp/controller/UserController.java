package com.vimal.projects.airBnbApp.controller;

import com.vimal.projects.airBnbApp.dto.BookingDto;
import com.vimal.projects.airBnbApp.dto.ProfileUpdateRequestDto;
import com.vimal.projects.airBnbApp.dto.UserDto;
import com.vimal.projects.airBnbApp.service.BookingService;
import com.vimal.projects.airBnbApp.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final BookingService bookingService;

    @PatchMapping("/profile")
    public ResponseEntity<Void> updateProfile(@RequestBody ProfileUpdateRequestDto profileUpdateRequestDto){
        userService.updateProfile(profileUpdateRequestDto);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/myBookings")
    public ResponseEntity<List<BookingDto>> getMyBookings(){
        return ResponseEntity.ok(bookingService.getMyBookings());
    }

    @GetMapping("/profile")
    public ResponseEntity<UserDto> getMyProfile(){
        return ResponseEntity.ok(userService.getMyProfile());
    }

    //TODO: create api for Get all guest, Create,Delete,update previous Guests



}
