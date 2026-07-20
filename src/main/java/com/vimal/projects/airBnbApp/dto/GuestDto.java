package com.vimal.projects.airBnbApp.dto;

import com.vimal.projects.airBnbApp.entity.User;
import com.vimal.projects.airBnbApp.entity.enums.Gender;
import lombok.Data;


import java.time.LocalDateTime;

@Data
public class GuestDto {
    private Long id;
    private User user;
    private String name;
    private Gender gender;
    private Integer age;
}
