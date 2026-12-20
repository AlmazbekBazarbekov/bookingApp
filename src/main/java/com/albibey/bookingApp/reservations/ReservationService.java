package com.albibey.bookingApp.reservations;

import com.albibey.bookingApp.reservations.availability.ReservationAvailabilityService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReservationService {

    private final static Logger log = LoggerFactory.getLogger(ReservationService.class.getName());

    private final ReservationRepository repository;

    private final ReservationMapper mapper;

    private final ReservationAvailabilityService reservationAvailabilityService;

    public ReservationService(ReservationRepository repository, ReservationMapper mapper, ReservationAvailabilityService reservationAvailabilityService) {
        this.repository = repository;
        this.mapper = mapper;
        this.reservationAvailabilityService = reservationAvailabilityService;
    }


    public Reservation getReservationById(Long id)  {
        ReservationEntity reservationEntity = repository.findById(id).
                orElseThrow(() -> new EntityNotFoundException("Not found such reservation by id = " + id));

        return mapper.toDomain(reservationEntity);
    }


    public List<Reservation> searchAllByFilter(
            ResevationSearchFilter filter
    ) {
        int pageSize = filter.pageSize() != null ? filter.pageSize() : 10;
        int pageNumber = filter.pageNumber() != null ? filter.pageNumber() : 0;
        var pageable = Pageable.ofSize(pageSize).withPage(pageNumber);
        List<ReservationEntity> allEntities = repository.searchAllByFilter(
                filter.roomId(),
                filter.userId(),
                pageable
        );
        return allEntities.stream()
                .map(mapper::toDomain).toList();
    }

    public Reservation createReservation(Reservation reservation) {
        if (reservation.status() != null){
            throw new IllegalStateException("Status shoud be empty");
        }
        if(!reservation.endDate().isAfter(reservation.startDate())){
            throw new IllegalArgumentException("End date should be after start date");
        }

        var newEntityReservation = mapper.toEntity(reservation);
        newEntityReservation.setStatus(ReservationStatus.PENDING);

        var entityToSave = repository.save(newEntityReservation);
        return mapper.toDomain(entityToSave);
    }

    public Reservation updateReservation(Long id, Reservation reservationToUpdate) {
        var reservationEntity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found such reservation by id = " + id));
        if(reservationEntity.getStatus() != ReservationStatus.PENDING) {
            throw new IllegalArgumentException("Status of a reservaton is " + reservationEntity.getStatus());
        }

        if(!reservationToUpdate.endDate().isAfter(reservationToUpdate.startDate())){
            throw new IllegalArgumentException("End date should be after start date");
        }

        var reservationToSave = mapper.toEntity(reservationToUpdate);
        reservationToSave.setId(reservationEntity.getId());
        reservationToSave.setStatus(ReservationStatus.PENDING);

        var updatedReservation = repository.save(reservationToSave);
        return mapper.toDomain(updatedReservation);
    }

    @Transactional
    public void cancelReservation(Long id){
        var reservationEntity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found such reservation by id = " + id));
        if(reservationEntity.getStatus().equals(ReservationStatus.APPROVED)){
            throw new IllegalStateException("Status of a reservaton is " + reservationEntity.getStatus() + "please contact to the manager");
        }
        if(reservationEntity.getStatus().equals(ReservationStatus.CANCELLED)){
            throw new IllegalStateException("Status of a reservaton is " + reservationEntity.getStatus() + "you can't cancel the reservation");
        }
        repository.setStatus(id, ReservationStatus.CANCELLED);
        log.info("Successfully cancelled reservation with id = " + id);
    }

    public Reservation approveReservation(Long id){
        var reservationEntity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found such reservation by id = " + id));
        if(reservationEntity.getStatus() != ReservationStatus.PENDING) {
            throw new IllegalArgumentException("Status of a reservaton is " + reservationEntity.getStatus());
        }
        var isAvaliableToApprove = reservationAvailabilityService.isReservationAvailable(
                reservationEntity.getRoomId(),
                reservationEntity.getStartDate(),
                reservationEntity.getEndDate()
        );
        if (!isAvaliableToApprove) {
            throw new IllegalArgumentException("Cannot approve a reservation with conflict");
        }

        reservationEntity.setStatus(ReservationStatus.APPROVED);
        repository.save(reservationEntity);
        return mapper.toDomain(reservationEntity);

    }




}
