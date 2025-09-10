package com.halisaha.service;

import com.halisaha.model.Customer;
import com.halisaha.model.ReservationSlot;
import com.halisaha.repository.ReservationSlotRepository;
import com.halisaha.service.BusinessOwnerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

@Service
public class ReservationSlotService {

    @Autowired
    private ReservationSlotRepository slotRepository;

    @Autowired
    private BusinessOwnerService businessOwnerService;

    // 🔹 Tarihe göre slotları getir
    public List<ReservationSlot> getSlotsByDate(String dateStr) {
        LocalDate date = LocalDate.parse(dateStr);
        return slotRepository.findBySlotDate(date);
    }

    // 🔹 Slotu kaydet
    @Transactional
    public ReservationSlot saveSlot(ReservationSlot slot) {
        return slotRepository.save(slot);
    }

    // 🔹 ID ile slot getir (işletmeyle birlikte)
    public ReservationSlot getById(Long id) {
        return slotRepository.findByIdWithOwner(id)
                .orElseThrow(() -> new IllegalArgumentException("Slot bulunamadı veya owner bilgisi eksik"));
    }

    // 🔹 Tüm slotları getir
    public List<ReservationSlot> getAllSlots() {
        return slotRepository.findAll();
    }

    // 🔹 Slotu rezerve et (manuel)
    public boolean bookSlot(Long id) {
        ReservationSlot slot = getById(id);
        if (!slot.isBooked()) {
            slot.setBooked(true);
            slotRepository.save(slot);
            return true;
        }
        return false;
    }

    // 🔹 Boş olan slotları getir
    public List<ReservationSlot> getAvailableSlots() {
        return slotRepository.findByIsBookedFalse();
    }

    // 🔹 Slotu müşteriye ata
    @Transactional
    public void reserveSlot(Customer customer, Long slotId) {
        ReservationSlot slot = getById(slotId);
        if (slot.isBooked()) {
            throw new IllegalStateException("Slot zaten rezerve edilmiş.");
        }
        slot.setBooked(true);
        slot.setBookedBy(customer);
        slotRepository.save(slot);
    }

    // 🔹 Slot iptali (müşteri kontrolü dahil)
    @Transactional
    public void cancelReservation(Long slotId, Long customerId) {
        ReservationSlot slot = getById(slotId);

        if (!slot.isBooked() || slot.getBookedBy() == null || !Objects.equals(slot.getBookedBy().getId(), customerId)) {
            throw new IllegalStateException("Bu slot size ait değil veya zaten boş.");
        }

        slot.setBooked(false);
        slot.setBookedBy(null);
        slot.setTotalPrice(null); // Fiyatı da sıfırla (isteğe bağlı)
        slotRepository.save(slot);
    }

    // 🔹 Belirli bir işletmeye ait tüm slotlar
    public List<ReservationSlot> getByOwnerId(Long ownerId) {
        return slotRepository.findByOwnerId(ownerId);
    }

    // 🔹 Belirli bir işletmeye ait boş slotlar
    public List<ReservationSlot> getAvailableSlotsByOwnerId(Long ownerId) {
        return slotRepository.findByOwnerIdAndIsBookedFalse(ownerId);
    }

    // 🔹 Belirli tarih ve işletme için slotlar
    public List<ReservationSlot> getSlotsByDateAndOwner(String dateStr, Long ownerId) {
        LocalDate date = LocalDate.parse(dateStr);
        return slotRepository.findBySlotDateAndOwnerId(date, ownerId);
    }

    public List<ReservationSlot> getAvailableSlotsByDateAndOwner(String dateStr, Long ownerId) {
        LocalDate date = LocalDate.parse(dateStr);
        return slotRepository.findBySlotDateAndOwnerIdAndIsBookedFalse(date, ownerId);
    }

    // 🔹 Slot oluştur
    @Transactional
    public void saveSlotWithOwner(String dateStr, String timeStr, Long ownerId) {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        String[] timeParts = timeStr.split("-");
        LocalDate date = LocalDate.parse(dateStr, dateFormatter);
        LocalTime startTime = LocalTime.parse(timeParts[0], timeFormatter);
        LocalTime endTime = LocalTime.parse(timeParts[1], timeFormatter);

        ReservationSlot slot = new ReservationSlot();
        slot.setSlotDate(date);
        slot.setStartTime(startTime);
        slot.setEndTime(endTime);
        slot.setBooked(false);
        slot.setBookedBy(null);
        slot.setOwner(
                businessOwnerService.findById(ownerId)
                        .orElseThrow(() -> new IllegalArgumentException("İşletmeci bulunamadı"))
        );

        slotRepository.save(slot);
    }

    // 🔹 Tek satırlık alias metot
    public void addSlot(String date, String time, Long ownerId) {
        saveSlotWithOwner(date, time, ownerId);
    }
}
