package com.vimal.projects.airBnbApp.service;

import com.stripe.model.Event;
import com.vimal.projects.airBnbApp.dto.BookingDto;
import com.vimal.projects.airBnbApp.dto.BookingRequestDto;
import com.vimal.projects.airBnbApp.dto.GuestDto;
import com.vimal.projects.airBnbApp.dto.HotelReportDto;

import java.nio.file.AccessDeniedException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface BookingService {
    BookingDto initialiseBooking(BookingRequestDto bookingRequestDto);

    BookingDto addGuests(Long bookingId, List<GuestDto> guestDtoList);

    String initiatePayment(Long bookingId);

    void capturePayment(Event event);

    void cancelBooking(Long bookingId);

    String getBookingStatus(Long bookingId);

    List<BookingDto> getAllBoookingsByHotelId(Long hotelId);

    HotelReportDto getHotelReport(Long hotelId, LocalDate startDate, LocalDate endDate);

    List<BookingDto> getMyBookings();
}
