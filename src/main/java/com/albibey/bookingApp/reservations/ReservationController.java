package com.albibey.bookingApp.reservations;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reservation")
public class ReservationController {

    private static final Logger logger = LoggerFactory.getLogger(ReservationController.class);

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Reservation> reservationById(@PathVariable("id") Long id){
        logger.info("Reservation with id {}", id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(reservationService.getReservationById(id));
    }

    @GetMapping()
    public ResponseEntity<List<Reservation>> reservations(
            @RequestParam(name = "roomId", required = false ) Long roomId,
            @RequestParam(name = "userId", required = false ) Long userId,
            @RequestParam(name = "pageSize", required = false ) Integer pageSize,
            @RequestParam(name = "pageNumber", required = false ) Integer pageNumber
    ) {
        var filter = new ResevationSearchFilter(roomId, userId, pageSize, pageNumber);
        logger.info("Reservation list");
        return ResponseEntity.ok(reservationService.searchAllByFilter(filter));
    }

    @PostMapping
    public ResponseEntity<Reservation> createReservation(@RequestBody @Valid Reservation reservation) {
        logger.info("Create reservation {}", reservation);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.createReservation(reservation));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Reservation> updateReservation(@PathVariable("id") Long id, @RequestBody @Valid Reservation reservationToUpdate) {
        logger.info("Update reservation {}", reservationToUpdate);
        var updated = reservationService.updateReservation(id, reservationToUpdate);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}/cancel")
    public ResponseEntity<Void> deleteReservation(@PathVariable("id") Long id){
        logger.info("Delete reservation {}", id);
            reservationService.cancelReservation(id);
            return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<Reservation> approveReservation(@PathVariable("id") Long id){
        logger.info("Approve reservation {}", id);
            var reservationApprove = reservationService.approveReservation(id);
            return ResponseEntity.ok(reservationApprove);
    }


} 