package com.vimal.projects.airBnbApp.service;

import com.vimal.projects.airBnbApp.dto.HotelDto;
import com.vimal.projects.airBnbApp.dto.HotelInfoDto;
import com.vimal.projects.airBnbApp.dto.RoomDto;
import com.vimal.projects.airBnbApp.entity.Hotel;
import com.vimal.projects.airBnbApp.entity.Room;
import com.vimal.projects.airBnbApp.entity.User;
import com.vimal.projects.airBnbApp.exceptions.ResourceNotFoundException;
import com.vimal.projects.airBnbApp.exceptions.UnAuthorisedException;
import com.vimal.projects.airBnbApp.repository.HotelRepository;
import com.vimal.projects.airBnbApp.repository.RoomRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import static com.vimal.projects.airBnbApp.util.AppUtils.getCurrentUser;

@Service
@Slf4j
@RequiredArgsConstructor
public class HotelServiceImpl implements HotelService{

    private final HotelRepository hotelRepository;
    private final ModelMapper modelMapper;
    private final InventoryService inventoryService;
    private final RoomRepository roomRepository;

    @Override
    public HotelDto createNewHotel(HotelDto hotelDto) {
        log.info("Creating a new hotel with name: {}",hotelDto.getName());
        Hotel hotel=modelMapper.map(hotelDto,Hotel.class);
        hotel.setActive(false);

        //https://chatgpt.com/c/69d7bf22-0cc4-8327-939f-4f0592aa77f4 for better approach use of @AuthenticationPrincipal and SecurityUtils to avoid null pointer exception
        User user= (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        hotel.setOwner(user);

        hotel=hotelRepository.save(hotel);
        log.info("Created a new hotel with ID: {}",hotelDto.getId());
        return modelMapper.map(hotel,HotelDto.class);
    }

    @Override
    public HotelDto getHotelById(Long id) {
        log.info("Getting the hotel with ID: {}",id);
        Hotel hotel=hotelRepository
                .findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Hotel not found with ID: "+ id));

        User user= (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!user.equals(hotel.getOwner())){
            throw new UnAuthorisedException("This user does not own this hotel with id: "+id);
        }
        return modelMapper.map(hotel,HotelDto.class);
    }

//    @Transactional
//    @Override
//    public HotelDto updateHotelById(Long id, HotelDto hotelDto) {
//
//        log.info("Updating the hotel with ID: {}",id);
//        Hotel hotel=hotelRepository
//                .findById(id)
//                .orElseThrow(()-> new ResourceNotFoundException("Hotel not found with ID: "+ id));
//        User user= getCurrentUser();
//        if (!user.equals(hotel.getOwner())){
//            throw new UnAuthorisedException("This user does not own this hotel with id: "+id);
//        }
//        modelMapper.map(hotelDto,hotel); //updating fields and dirty checking by hibernate(use of @Transactional)
//        hotel.setId(id);
//        hotelRepository.save(hotel);
//        return modelMapper.map(hotel,HotelDto.class);
//    }


    @Transactional
    @Override
    public HotelDto updateHotelById(Long id, HotelDto hotelDto) {

        log.info("Updating the hotel with ID: {}",id);
        Hotel hotel=hotelRepository
                .findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Hotel not found with ID: "+ id));
        User user= getCurrentUser();
        if (!user.equals(hotel.getOwner())){
            throw new UnAuthorisedException("This user does not own this hotel with id: "+id);
        }
        //updating fields and dirty checking by hibernate(use of @Transactional)
        modelMapper.map(hotelDto,hotel);
        return modelMapper.map(hotel,HotelDto.class);
    }

    @Override
    @Transactional
    public void deleteHotelById(Long id) {
//        boolean exists=hotelRepository.existsById(id);
//        if(!exists) throw new ResourceNotFoundException("Hotel not found with ID: "+ id);
        Hotel hotel=hotelRepository
                .findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Hotel not found with ID: "+ id));

        User user= (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!user.equals(hotel.getOwner())){
            throw new UnAuthorisedException("This user does not own this hotel with id: "+id);
        }

        // delete the inventories for this hotels all rooms
        for (Room room:hotel.getRooms()){
            inventoryService.deleteAllInventories(room);
            roomRepository.deleteById(room.getId());
        }

        hotelRepository.deleteById(id);

//        return true;
    }

    @Transactional
    @Override
    public void activateHotel(Long hotelId) {
        log.info("Activating the hotel with ID: {}",hotelId);
        Hotel hotel=hotelRepository
                .findById(hotelId)
                .orElseThrow(()-> new ResourceNotFoundException("Hotel not found with ID: "+ hotelId));
        hotel.setActive(true);

        User user= (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!user.equals(hotel.getOwner())){
            throw new UnAuthorisedException("This user does not own this hotel with id: "+hotelId);
        }

        //Assuming only do it once
        //Create inventory for all the rooms for this hotel
        for (Room room:hotel.getRooms()){
            inventoryService.initializeRoomForYear(room);
        }
    }


//    @Override
//    public HotelDto updateHotelById(Long id, HotelDto hotelDto) {
//
//        log.info("Updating the hotel with ID: {}",id);
//        Hotel hotel=hotelRepository
//                .findById(id)
//                .orElseThrow(()-> new ResourceNotFoundException("Hotel not found with ID: "+ id));
//        modelMapper.map(hotelDto,hotel);
//        hotel=hotelRepository.save(hotel);
//        return modelMapper.map(hotel,HotelDto.class);
//    }


    @Override
    public HotelInfoDto getHotelInfoId(Long hotelId) {
        Hotel hotel=hotelRepository
                .findById(hotelId)
                .orElseThrow(()-> new ResourceNotFoundException("Hotel not found with ID: "+ hotelId));
        List<RoomDto> roomDtoList= hotel.getRooms()
                .stream()
                .map((element) -> modelMapper.map(element, RoomDto.class))
                .toList();

        return new HotelInfoDto(modelMapper.map(hotel,HotelDto.class),roomDtoList);

    }

    @Override
    public List<HotelDto> getAllHotels() {
        User user=getCurrentUser();
        log.info("Getting all hotel for the admin user with Id: {}", user.getId());
        List<Hotel> hotelList=hotelRepository.findByOwner(user);

        return hotelList
                .stream()
                .map((element) -> modelMapper.map(element, HotelDto.class))
                .collect(Collectors.toList());
    }

}
