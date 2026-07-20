package com.vimal.projects.airBnbApp.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.vimal.projects.airBnbApp.entity.Hotel;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class RoomDto {


    private Long id;
    private String type;
    //not necessary
//    @JsonIgnore
//    private Hotel hotel;
    private BigDecimal basePrice;
    private String[] photos;
    private String[] amenities;
//    private List<String> photos;
//    private List<String> amenities;
    private Integer totalCount;
    private Integer capacity;
}
