package com.booking.event_booking.booking;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Locked like events in Session 6: two "cancel" clicks at once must not give the seats back twice.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Booking b where b.id = :id")
    Optional<Booking> findByIdForUpdate(@Param("id") long id);

    // Only the ids: each booking is then loaded and expired in its own short transaction.
    @Query("select b.id from Booking b where b.status = BookingStatus.PENDING and b.expiresAt <= :now order by b.expiresAt")
    List<Long> findIdsToExpire(@Param("now") LocalDateTime now);
}
