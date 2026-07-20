package com.vimal.projects.airBnbApp.service;

import com.vimal.projects.airBnbApp.dto.HotelDto;
import com.vimal.projects.airBnbApp.dto.HotelInfoDto;

import java.util.List;

public interface HotelService {

    HotelDto createNewHotel(HotelDto hotelDto);

    HotelDto getHotelById(Long id);

    HotelDto updateHotelById(Long id,HotelDto hotelDto);

//    Boolean deleteHotelInventoryById(Long id);
   void deleteHotelById(Long id);

   void activateHotel(Long hotelId);

    HotelInfoDto getHotelInfoId(Long hotelId);

    List<HotelDto> getAllHotels();
}
