package com.albibey.bookingApp.reservations.availability;

import com.albibey.bookingApp.reservations.ReservationRepository;
import com.albibey.bookingApp.reservations.ReservationStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReservationAvailabilityService {

    private final ReservationRepository repository;

    private static final Logger log = LoggerFactory.getLogger(ReservationAvailabilityService.class.getName());

    public ReservationAvailabilityService(ReservationRepository repository) {
        this.repository = repository;
    }

    public boolean isReservationAvailable(Long roomId, LocalDate startDate, LocalDate endDate) {

        if(!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("End date should be after start date");
        }

        List<Long> conflictiongIds = repository.findAllConflictIds(
                roomId,
                startDate,
                endDate,
                ReservationStatus.APPROVED);
        if(conflictiongIds.isEmpty()){
            return true;
        }
        log.info("Conflict With ids " + conflictiongIds);
        return false;
    }

}
