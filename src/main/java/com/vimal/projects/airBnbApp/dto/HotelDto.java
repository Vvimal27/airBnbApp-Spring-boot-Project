package com.vimal.projects.airBnbApp.dto;

import com.vimal.projects.airBnbApp.entity.HotelContactInfo;

import lombok.Data;

@Data
public class HotelDto {

    private Long id;
    private String name;
    private String city;
    //    private List<String> photos;
    //    private List<String> amenities;
    private String[] photos;
    private String[] amenities;
    private HotelContactInfo hotelContactInfo;
    private Boolean active;
}
