package com.halisaha.repository;

import com.halisaha.model.ReservationSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReservationSlotRepository extends JpaRepository<ReservationSlot, Long> {

    List<ReservationSlot> findBySlotDate(LocalDate slotDate);

    List<ReservationSlot> findByIsBookedFalse();

    List<ReservationSlot> findByOwnerId(Long ownerId);

    List<ReservationSlot> findByOwnerIdAndIsBookedFalse(Long ownerId);

    List<ReservationSlot> findBySlotDateAndOwnerId(LocalDate slotDate, Long ownerId);

    List<ReservationSlot> findBySlotDateAndOwnerIdAndIsBookedFalse(LocalDate slotDate, Long ownerId);

    List<ReservationSlot> findByBookedByIdAndIsBookedTrue(Long customerId);

    List<ReservationSlot> findByBookedById(Long customerId);

    // 🔥 Slot ile birlikte işletme bilgisini de getir
    @Query("SELECT s FROM ReservationSlot s JOIN FETCH s.owner WHERE s.id = :id")
    Optional<ReservationSlot> findByIdWithOwner(@Param("id") Long id);
}
