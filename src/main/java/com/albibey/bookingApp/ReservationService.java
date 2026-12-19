package com.albibey.bookingApp;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReservationService {

    private final static Logger log = LoggerFactory.getLogger(ReservationService.class.getName());

    private final ReservationRepository repository;


    public ReservationService(ReservationRepository repository) {
        this.repository = repository;
    }


    public Reservation getReservationById(Long id)  {
        ReservationEntity reservationEntity = repository.findById(id).
                orElseThrow(() -> new EntityNotFoundException("Not found such reservation by id = " + id));

        return toDomainReservation(reservationEntity);
    }


    public List<Reservation> findAllReservations() {
        List<ReservationEntity> allEntities = repository.findAll();
        return allEntities.stream()
                .map(this::toDomainReservation).toList();
    }

    public Reservation createReservation(Reservation reservation) {
        if (reservation.status() != null){
            throw new IllegalStateException("Status shoud be empty");
        }
        if(!reservation.endDate().isAfter(reservation.startDate())){
            throw new IllegalArgumentException("End date should be after start date");
        }
        var newEntityReservation = new ReservationEntity(
                null,
                reservation.userId(),
                reservation.roomId(),
                reservation.startDate(),
                reservation.endDate(),
                ReservationStatus.PENDING
        );
        var entityToSave = repository.save(newEntityReservation);
        return toDomainReservation(entityToSave);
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

        var reservationToSave = new ReservationEntity(
                reservationEntity.getId(),
                reservationToUpdate.userId(),
                reservationToUpdate.roomId(),
                reservationToUpdate.startDate(),
                reservationToUpdate.endDate(),
                ReservationStatus.PENDING
        );

        var updatedReservation = repository.save(reservationToSave);
        return toDomainReservation(updatedReservation);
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
        var isConflict = isReservationConflict(reservationEntity);
        if (isConflict) {
            throw new IllegalArgumentException("Cannot approve a reservation with conflict");
        }

        reservationEntity.setStatus(ReservationStatus.APPROVED);
        repository.save(reservationEntity);
        return toDomainReservation(reservationEntity);

    }

    private boolean isReservationConflict(ReservationEntity reservationEntity) {
        var allReservations = repository.findAll();
        var reservations = allReservations.stream()
                .map(this::toDomainReservation).toList();
         return reservations
                 .stream()
                 .filter(r -> !r.id().equals(reservationEntity.getId()))
                 .filter(r -> r.status() == ReservationStatus.APPROVED)
                 .filter(r -> r.roomId().equals(reservationEntity.getRoomId()))
                 .anyMatch(r -> r.startDate().isBefore(reservationEntity.getEndDate()) && r.endDate().isAfter(reservationEntity.getStartDate()));
    }

    private Reservation toDomainReservation(ReservationEntity reservationEntity){
        return new Reservation(
                reservationEntity.getId(),
                reservationEntity.getUserId(),
                reservationEntity.getRoomId(),
                reservationEntity.getStartDate(),
                reservationEntity.getEndDate(),
                reservationEntity.getStatus()
        );
    }
}
