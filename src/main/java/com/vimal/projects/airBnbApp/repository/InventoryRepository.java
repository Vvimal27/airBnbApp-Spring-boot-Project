package com.vimal.projects.airBnbApp.repository;

import com.vimal.projects.airBnbApp.entity.Hotel;
import com.vimal.projects.airBnbApp.entity.Inventory;
import com.vimal.projects.airBnbApp.entity.Room;
import jakarta.persistence.LockModeType;
import lombok.Locked;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface InventoryRepository extends JpaRepository<Inventory,Long> {
    void deleteByRoom(Room room);

    //** Here the the query is bit expensive to get search for hotel because we are going through all
    // records in Inventory table, that is costly-- The solution is we created HotelMinPrice repo/enity/table

//    @Query("""
//SELECT DISTINCT i.hotel
//FROM Inventory i
//WHERE i.city= :city
//    AND (i.date BETWEEN :startDate AND :endDate)
//    AND i.closed=false
//    AND (i.totalCount-i.bookedCount-i.reservedCount)>= :roomsCount
//GROUP BY i.hotel,i.room
//HAVING COUNT(i.date) = :dayCount
//""")
//    Page<Hotel> findHotelWithAvailableInventory(
//            @Param("city") String city,
//            @Param("startDate") LocalDate startDate,
//            @Param("endDate") LocalDate endDate,
//            @Param("roomsCount") Integer roomsCount,
//            @Param("dayCount") Long dayCount,
//            Pageable pageable
//            );

    @Query("""
SELECT i
FROM Inventory i
WHERE i.room.id= :roomId
    AND (i.date BETWEEN :startDate AND :endDate)
    AND i.closed=false
    AND (i.totalCount-i.bookedCount-i.reservedCount)>= :roomsCount
""")
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Inventory> findAndLockAvailableInventory(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomsCount") Integer roomsCount
    );



    @Query("""
SELECT i
FROM Inventory i
WHERE i.room.id= :roomId
    AND (i.date BETWEEN :startDate AND :endDate)
    AND (i.totalCount-i.bookedCount)>= :roomsCount
    AND (i.closed=false)
    
""")
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Inventory> findAndLockReservedInventory(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomsCount") Integer roomsCount
    );

//    For understanding the queries and concepts
//    https://claude.ai/chat/c3631f28-a99c-40dc-9b22-79754c4d80d4


    @Modifying
    @Query("""
UPDATE Inventory i
SET i.reservedCount=i.reservedCount - :roomsCount,
i.bookedCount=i.bookedCount + :roomsCount
WHERE i.room.id= :roomId
    AND (i.date BETWEEN :startDate AND :endDate)
    AND (i.totalCount-i.bookedCount) >= :roomsCount
    AND (i.reservedCount >= :roomsCount)
    AND (i.closed=false)
""")
    void confirmBooking(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomsCount") Integer roomsCount
    );


    @Modifying
    @Query("""
UPDATE Inventory i
SET i.reservedCount=i.reservedCount + :roomsCount
WHERE i.room.id= :roomId
    AND (i.date BETWEEN :startDate AND :endDate)
    AND (i.totalCount-i.bookedCount-i.reservedCount) >= :roomsCount
    AND (i.closed=false)
""")
    void initBooking(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomsCount") Integer roomsCount
    );



    @Modifying
    @Query("""
UPDATE Inventory i
SET i.bookedCount=i.bookedCount - :roomsCount
WHERE i.room.id= :roomId
    AND (i.date BETWEEN :startDate AND :endDate)
    AND (i.totalCount-i.bookedCount) >= :roomsCount
    AND (i.reservedCount >= :roomsCount)
    AND (i.closed=false)
""")
    void cancelBooking(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomsCount") Integer roomsCount
    );

    List<Inventory> findByHotelAndDateBetween(Hotel hotel, LocalDate startDate, LocalDate endDate);

    List<Inventory> findByRoomOrderByDate(Room room);

    @Query("""
SELECT i
FROM Inventory i
WHERE i.room.id= :roomId
    AND (i.date BETWEEN :startDate AND :endDate)
""")
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Inventory> getInventoryAndLockBeforeUpdate(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Modifying
    @Query("""
UPDATE Inventory i
SET i.surgeFactor = :surgeFactor,
i.closed = :closed
WHERE i.room.id= :roomId
    AND (i.date BETWEEN :startDate AND :endDate)
""")
    void updateInventory(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("surgeFactor") BigDecimal surgeFactor,
            @Param("closed") boolean closed
    );
}

