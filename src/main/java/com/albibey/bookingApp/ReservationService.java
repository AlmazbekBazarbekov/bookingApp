package com.albibey.bookingApp;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private final Map<Long, Reservation> reservations;

    private final AtomicLong idCounter;

    public ReservationService() {
        reservations = new HashMap<>();
        idCounter = new AtomicLong();
    }

    public Reservation getReservationById(Long id) throws NoSuchFieldException {
        if (!reservations.containsKey(id)) {
            throw new NoSuchFieldException("Not found such reservation by id = " + id);
        }
        return reservations.get(id);
    }


    public List<Reservation> findAllReservations() {
        return reservations.values().stream().collect(Collectors.toList());
    }

    public Reservation createReservation(Reservation reservation) {
        if(reservation.id() != null) {
            throw new IllegalArgumentException("Id shoud be empty");
        }
        if (reservation.status() != null){
            throw new IllegalArgumentException("Status shoud be empty");
        }
        var newReservation = new Reservation(
                idCounter.incrementAndGet(),
                reservation.userId(),
                reservation.roomId(),
                reservation.startDate(),
                reservation.endDate(),
                ReservationStatus.PENDING
        );
        reservations.put(newReservation.id(), newReservation);
        return newReservation;
    }

    public Reservation updateReservation(Long id, Reservation reservationToUpdate) {
        if (!reservations.containsKey(reservationToUpdate.id())) {
            throw new IllegalArgumentException("Not found such reservation by id = " + reservationToUpdate.id());
        }
        var reservation = reservations.get(id);
        if(reservation.status() != ReservationStatus.PENDING) {
            throw new IllegalArgumentException("Status of a reservaton is " + reservation.status());
        }

        var updatedReservation = new Reservation(
                reservation.id(),
                reservationToUpdate.userId(),
                reservationToUpdate.roomId(),
                reservationToUpdate.startDate(),
                reservationToUpdate.endDate(),
                ReservationStatus.PENDING
        );

        reservations.put(reservation.id(), reservation);
        return reservation;
    }

    public Reservation deleteReservation(Long id) throws NoSuchFieldException {
        if (!reservations.containsKey(id)) {
            throw new NoSuchFieldException("Not found such reservation by id = " + id);
        }
        reservations.remove(id);
        return reservations.get(id);
    }
}
