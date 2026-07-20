package com.vimal.projects.airBnbApp.repository;

import com.vimal.projects.airBnbApp.dto.HotelPriceDto;
import com.vimal.projects.airBnbApp.entity.Hotel;
import com.vimal.projects.airBnbApp.entity.HotelMinPrice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface HotelMinPriceRepository extends JpaRepository<HotelMinPrice,Long> {

    //optimized approach to get search for hotel with cheapest price(we created 1 table(entity) named
    // HotelMinPrice to get needed records only)
    @Query("""
SELECT new com.vimal.projects.airBnbApp.dto.HotelPriceDto(i.hotel,AVG(i.price))
FROM HotelMinPrice i
WHERE i.hotel.city= :city
    AND (i.date BETWEEN :startDate AND :endDate)
    AND i.hotel.active=true
GROUP BY i.hotel
""")
    Page<HotelPriceDto> findHotelWithAvailableInventory(
            @Param("city") String city,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable
    );

    Optional<HotelMinPrice> findByHotelAndDate(Hotel hotel, LocalDate date);
}





