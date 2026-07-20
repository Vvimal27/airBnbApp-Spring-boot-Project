package com.vimal.projects.airBnbApp.service;

import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.Refund;
import com.stripe.model.checkout.Session;
import com.stripe.param.RefundCreateParams;
import com.vimal.projects.airBnbApp.dto.BookingDto;
import com.vimal.projects.airBnbApp.dto.BookingRequestDto;
import com.vimal.projects.airBnbApp.dto.GuestDto;
import com.vimal.projects.airBnbApp.dto.HotelReportDto;
import com.vimal.projects.airBnbApp.entity.*;
import com.vimal.projects.airBnbApp.entity.enums.BookingStatus;
import com.vimal.projects.airBnbApp.exceptions.ResourceNotFoundException;
import com.vimal.projects.airBnbApp.exceptions.UnAuthorisedException;
import com.vimal.projects.airBnbApp.repository.*;
import com.vimal.projects.airBnbApp.strategy.PricingService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import static com.vimal.projects.airBnbApp.util.AppUtils.getCurrentUser;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService{
    private final GuestRepository guestRepository;

    private final InventoryRepository inventoryRepository;
    private final BookingRepository bookingRepository;
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final ModelMapper modelMapper;
    private final CheckoutService checkoutService;
    private final PricingService pricingService;

    @Value("${frontend.url}")
    private String frontendUrl;

    @Override
    @Transactional
    public BookingDto initialiseBooking(BookingRequestDto bookingRequestDto) {
        log.info("Initialising booking for hotel : {}, room: {}, date {}--{}",bookingRequestDto.getHotelId(),bookingRequestDto.getRoomId(),bookingRequestDto.getCheckInDate(),bookingRequestDto.getCheckoutDate());

        Hotel hotel=hotelRepository.findById(bookingRequestDto.getHotelId())
                .orElseThrow(()->new ResourceNotFoundException("Hotel not found with id: " + bookingRequestDto.getHotelId()));
        Room room=roomRepository.findById(bookingRequestDto.getRoomId())
                .orElseThrow(()->new ResourceNotFoundException("Room not found with id: " + bookingRequestDto.getRoomId()));
        List<Inventory> inventoryList=inventoryRepository
                .findAndLockAvailableInventory(
                        room.getId(),
                        bookingRequestDto.getCheckInDate(),
                        bookingRequestDto.getCheckoutDate(),
                        bookingRequestDto.getRoomsCount());
        long daysCount= ChronoUnit.DAYS.between(bookingRequestDto.getCheckInDate(),bookingRequestDto.getCheckoutDate())+1;

        if (inventoryList.size()!=daysCount){
            throw new IllegalStateException("Room is not available anymore");
        }

        //Reserve the room or update the bookedCount of inventories
        inventoryRepository.initBooking(room.getId(), bookingRequestDto.getCheckInDate(),bookingRequestDto.getCheckoutDate(), bookingRequestDto.getRoomsCount());
//        for (Inventory inventory:inventoryList){
//            inventory.setReservedCount(inventory.getReservedCount()+ bookingRequestDto.getRoomsCount());
//        }
//
//        inventoryRepository.saveAll(inventoryList);


//        System.out.println(inventoryList.getFirst().getPrice());

        //calculate dynamic amount
        BigDecimal priceForOneRoom=pricingService.calculateTotalPrice(inventoryList);
        System.out.println(priceForOneRoom);
        BigDecimal totalPrice=priceForOneRoom.multiply(BigDecimal.valueOf(bookingRequestDto.getRoomsCount()));
        System.out.println(totalPrice);


        //Create the booking
        Booking booking= Booking.builder()
                .bookingStatus(BookingStatus.RESERVED)
                .hotel(hotel)
                .room(room)
                .checkInDate(bookingRequestDto.getCheckInDate())
                .checkOutDate(bookingRequestDto.getCheckoutDate())
                .user(getCurrentUser())
                .roomsCount(bookingRequestDto.getRoomsCount())
                .amount(totalPrice)
                .build();



        return modelMapper.map(bookingRepository.save(booking),BookingDto.class);
    }

    @Override
    @Transactional
    public BookingDto addGuests(Long bookingId, List<GuestDto> guestDtoList) {
        log.info("Adding guests for booking with id: {}", bookingId);

        Booking booking=bookingRepository.findById(bookingId).
                orElseThrow(()->new ResourceNotFoundException("Booking not found with id: "+bookingId));
//        System.out.println(booking.getUser().getId());
        User user=getCurrentUser();

//        System.out.println("Current user id: " + user.getId());
//        System.out.println("Booking user id: " + booking.getUser().getId());
//        // Temporarily bypass equals() and compare IDs directly
//        System.out.println("Are they equal by equals(): " + user.equals(booking.getUser()));
//        System.out.println("Are they equal by id: " + user.getId().equals(booking.getUser().getId()));

        if (!user.equals(booking.getUser())){
            throw new UnAuthorisedException("Booking doesn't belong to this User with id :" +user.getId());
        }

        if (hasBookingExpired(booking)){
            throw new IllegalStateException("Booking has already expired");
        }

        if (booking.getBookingStatus()!=BookingStatus.RESERVED){
            throw new IllegalStateException("Booking is not under reserved state, cannot add guests");
        }

        for (GuestDto guestDto:guestDtoList){
            Guest guest=modelMapper.map(guestDto,Guest.class);
            guest.setUser(user);
            guest=guestRepository.save(guest);
            booking.getGuests().add(guest);
        }

        booking.setBookingStatus(BookingStatus.GUESTS_ADDED);
        booking=bookingRepository.save(booking);

        return modelMapper.map(booking,BookingDto.class);
    }

    @Transactional
    @Override
    public String initiatePayment(Long bookingId) {
        Booking booking=bookingRepository.findById(bookingId).orElseThrow(
                ()->new ResourceNotFoundException("Booking not found with id :"+bookingId)
        );
        User user=getCurrentUser();

        if (!user.equals(booking.getUser())){
            throw new UnAuthorisedException("Booking doesn't belong to this User with id :" +user.getId());
        }

        if (hasBookingExpired(booking)){
            throw new IllegalStateException("Booking has already expired");
        }

        String sessionUrl=checkoutService.getCheckoutSession(booking,frontendUrl+"/payments/success",frontendUrl+"/payments/failure");

        booking.setBookingStatus(BookingStatus.PAYMENTS_PENDING);
        bookingRepository.save(booking);
        return sessionUrl;
    }

//    https://dashboard.stripe.com/acct_1TKPRrPHRfI4Und1/test/payments/pi_3TLuwOPHRfI4Und12xLPzeTU
    @Override
    @Transactional
    public void capturePayment(Event event) {
        if("checkout.session.completed".equals(event.getType())){
            Session session=(Session) event.getDataObjectDeserializer().getObject().orElse(null);
            if (session==null) return;

            String sessionId=session.getId();
            Booking booking=bookingRepository.findBypaymentSessionId(sessionId).orElseThrow(()->
                    new ResourceNotFoundException("Booking not found for sessionID:" +sessionId));

            booking.setBookingStatus(BookingStatus.CONFIRMED);
            bookingRepository.save(booking);

            inventoryRepository.findAndLockReservedInventory(booking.getRoom().getId(),booking.getCheckInDate(),
                    booking.getCheckOutDate(),
                    booking.getRoomsCount());

            inventoryRepository.confirmBooking(booking.getRoom().getId(),booking.getCheckInDate(),
                    booking.getCheckOutDate(),
                    booking.getRoomsCount());
            log.info("Successfully confirmed the booking for BookingId: " + booking.getId());

            log.info("Successfully event type: {}",event.getType());

        }
        else {
            log.warn("Unhandled event type: {}", event.getType());
        }

    }

    @Override
    @Transactional
    public void cancelBooking(Long bookingId) {

        Booking booking=bookingRepository.findById(bookingId).orElseThrow(
                ()->new ResourceNotFoundException("Booking not found with id :"+bookingId)
        );
        User user=getCurrentUser();

        if (!user.equals(booking.getUser())){
            throw new UnAuthorisedException("Booking doesn't belong to this User with id :" +user.getId());
        }

        if (hasBookingExpired(booking)){
            throw new IllegalStateException("Booking has already expired");
        }

        if (booking.getBookingStatus()!=BookingStatus.CONFIRMED){
            throw new IllegalStateException("Only confirmed bookings can be cancelled");
        }

        booking.setBookingStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);


        inventoryRepository.findAndLockReservedInventory(booking.getRoom().getId(),booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getRoomsCount());

        inventoryRepository.cancelBooking(booking.getRoom().getId(),booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getRoomsCount());

        //handle the refund here

        try {
            Session session=Session.retrieve(booking.getPaymentSessionId());
            RefundCreateParams refundParams= RefundCreateParams.builder()
                    .setPaymentIntent(session.getPaymentIntent())
                    .build();
            Refund.create(refundParams);
        } catch (StripeException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public String getBookingStatus(Long bookingId) {
        Booking booking=bookingRepository.findById(bookingId).orElseThrow(
                ()->new ResourceNotFoundException("Booking not found with id :"+bookingId)
        );
        User user=getCurrentUser();

        if (!user.equals(booking.getUser())){
            throw new UnAuthorisedException("Booking doesn't belong to this User with id :" +user.getId());
        }

        return booking.getBookingStatus().name();
    }

    @Transactional
    @Override
    public List<BookingDto> getAllBoookingsByHotelId(Long hotelId) {
        Hotel hotel=hotelRepository.findById(hotelId)
                .orElseThrow(()->new ResourceNotFoundException("Hotel not found with id: " +hotelId));

        User user=getCurrentUser();

        log.info("Getting all booking for the hotel with ID: {}",hotelId);

        if (!user.equals(hotel.getOwner())){
            throw new AccessDeniedException("Current loggedIn user is not Owner of hotel with HotelID :" +hotelId);
        }

        List<Booking> bookingList=bookingRepository.findByHotel(hotel);

        return bookingList.
                stream()
                .map((element) -> modelMapper.map(element, BookingDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public HotelReportDto getHotelReport(Long hotelId, LocalDate startDate, LocalDate endDate) {
        Hotel hotel=hotelRepository.findById(hotelId)
                .orElseThrow(()->new ResourceNotFoundException("Hotel not found with id: " +hotelId));

        User user=getCurrentUser();

        log.info("Generating report for the hotel with ID: {}",hotelId);

        if (!user.equals(hotel.getOwner())){
            throw new AccessDeniedException("Current loggedIn user is not Owner of hotel with HotelID :" +hotelId);
        }

        LocalDateTime startDateTime=startDate.atStartOfDay();
        LocalDateTime endDateTime=endDate.atTime(LocalTime.MAX);

//        LocalDate date = LocalDate.now();
//        LocalDateTime startDateTime = date.atStartOfDay();
//        LocalDateTime endDateTime = date.plusDays(1).atStartOfDay();

        List<Booking> bookingList=bookingRepository.findByHotelAndCreatedAtBetween(hotel,startDateTime,endDateTime);

        Long totalConfirmedBookings=bookingList
                .stream()
                .filter(booking -> booking.getBookingStatus()==BookingStatus.CONFIRMED)
                .count();

//        https://chatgpt.com/c/69dfcf1b-d190-832c-a29e-48838e56c028

        BigDecimal totalRevenueOfConfirmedBookings=bookingList
                .stream()
                .filter(booking -> booking.getBookingStatus()==BookingStatus.CONFIRMED)
//                .filter(booking -> booking.getBookingStatus()==BookingStatus.RESERVED)
                .map(booking -> booking.getAmount())
                .reduce(BigDecimal.ZERO, (a, b) -> a.add(b));
//                .map(Booking::getAmount)
//                .reduce(BigDecimal.ZERO,BigDecimal::add);

        BigDecimal avgRevenue=totalConfirmedBookings==0 ? BigDecimal.ZERO:
                totalRevenueOfConfirmedBookings.divide(BigDecimal.valueOf(totalConfirmedBookings), RoundingMode.HALF_UP);
        return new HotelReportDto(totalConfirmedBookings,totalRevenueOfConfirmedBookings,avgRevenue);
    }

    @Override
    public List<BookingDto> getMyBookings() {
        User user= getCurrentUser();

        return bookingRepository.findByUser(user)
                .stream()
                .map((element) -> modelMapper.map(element, BookingDto.class))
                .collect(Collectors.toList());
    }

    public boolean hasBookingExpired(Booking booking){
        return booking.getCreatedAt().plusMinutes(50).isBefore(LocalDateTime.now());
    }



}
