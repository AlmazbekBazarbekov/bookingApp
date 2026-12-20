package com.albibey.bookingApp.reservations;

public record ResevationSearchFilter(
        Long roomId,
        Long userId,
        Integer pageSize,
        Integer pageNumber
) {
}
