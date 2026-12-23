package com.booking.event_booking.booking;

import com.booking.event_booking.common.ConflictException;
import com.booking.event_booking.event.Event;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

// A JPA entity: one customer's tickets for one event.
// There is no setStatus(): the status changes only through confirm(), cancel() and expire(),
// so an impossible jump (like CANCELLED -> CONFIRMED) can't happen by accident.
@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id")
    private Event event;

    @Column(name = "user_id")
    private Long userId;                         // the owner; null for bookings made before login existed

    @Column(name = "customer_email", nullable = false, length = 200)
    private String customerEmail;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)                 // store "PENDING", not 0: readable, and safe if the enum is reordered
    @Column(nullable = false, length = 20)
    private BookingStatus status;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;             // only while PENDING; null once confirmed

    protected Booking() {
    }

    // Every new booking starts as PENDING: the seats are held until expiresAt.
    public Booking(Event event, long userId, String customerEmail, int quantity,
                   LocalDateTime createdAt, LocalDateTime expiresAt) {
        this.event = event;
        this.userId = userId;
        this.customerEmail = customerEmail;
        this.quantity = quantity;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.status = BookingStatus.PENDING;
    }

    public void confirm(LocalDateTime now) {
        if (status != BookingStatus.PENDING) {
            throw new ConflictException("Booking " + id + " is " + status + ", so it can't be confirmed");
        }
        if (isHoldOver(now)) {                   // too late, even if the expiry job hasn't come round yet
            throw new ConflictException("The hold on booking " + id + " has run out");
        }
        status = BookingStatus.CONFIRMED;
        expiresAt = null;
    }

    public void cancel() {
        if (status != BookingStatus.PENDING && status != BookingStatus.CONFIRMED) {
            throw new ConflictException("Booking " + id + " is already " + status);
        }
        status = BookingStatus.CANCELLED;
    }

    // Returns false if there is nothing to expire (e.g. it was confirmed a moment ago).
    public boolean expire(LocalDateTime now) {
        if (status != BookingStatus.PENDING || !isHoldOver(now)) {
            return false;
        }
        status = BookingStatus.EXPIRED;
        return true;
    }

    public boolean belongsTo(long someUserId) {
        return userId != null && userId == someUserId;
    }

    // How long the customer still has to pay. null = nothing to wait for (paid, cancelled or expired).
    public Long holdSecondsLeft(LocalDateTime now) {
        if (status != BookingStatus.PENDING) {
            return null;
        }
        return Math.max(0, Duration.between(now, expiresAt).toSeconds());
    }

    // The database keeps the price per ticket on the event; events can't change their price (yet).
    public BigDecimal totalPrice() {
        return event.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    private boolean isHoldOver(LocalDateTime now) {
        return !now.isBefore(expiresAt);
    }

    public Long getId() { return id; }
    public Event getEvent() { return event; }
    public String getCustomerEmail() { return customerEmail; }
    public int getQuantity() { return quantity; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public BookingStatus getStatus() { return status; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
}
