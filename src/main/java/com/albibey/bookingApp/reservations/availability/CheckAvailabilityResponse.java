package com.albibey.bookingApp.reservations.availability;

import org.springframework.boot.availability.AvailabilityState;

public record CheckAvailabilityResponse (
        String message,
        AvailabilityStatus status
){
}
