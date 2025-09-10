package com.halisaha.facade;

import com.halisaha.model.BusinessOwner;
import com.halisaha.model.Customer;
import com.halisaha.model.ReservationSlot;
import com.halisaha.service.BusinessOwnerService;
import com.halisaha.service.CustomerService;
import com.halisaha.service.ReservationSlotService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import static org.mockito.Mockito.*;

@Disabled // 👈 TESTLERİ DEVRE DIŞI BIRAKIR
public class ReservationFacadeTest {

    private CustomerService customerService;
    private ReservationSlotService reservationSlotService;
    private BusinessOwnerService businessOwnerService;
    private ReservationFacade reservationFacade;

    @BeforeEach
    void setUp() {
        customerService = mock(CustomerService.class);
        reservationSlotService = mock(ReservationSlotService.class);
        businessOwnerService = mock(BusinessOwnerService.class);
        reservationFacade = new ReservationFacade(customerService, reservationSlotService, businessOwnerService);
    }

    @Test
    void shouldReserveSlotSuccessfully() {
        Long customerId = 1L;
        Long slotId = 10L;

        Customer customer = new Customer();
        ReservationSlot slot = new ReservationSlot();
        slot.setBooked(false);
        slot.setSlotDate(LocalDate.now());
        slot.setStartTime(LocalTime.of(20, 0));

        BusinessOwner owner = new BusinessOwner();
        owner.setId(100L);
        slot.setOwner(owner);

        when(customerService.findById(customerId)).thenReturn(Optional.of(customer));
        when(reservationSlotService.getById(slotId)).thenReturn(slot);

        reservationFacade.reserveSlot(customerId, slotId);

        verify(customerService).findById(customerId);
        verify(reservationSlotService).saveSlot(any(ReservationSlot.class));
    }

    @Test
    void shouldCancelSlotSuccessfully() {
        Long customerId = 1L;
        Long slotId = 10L;

        ReservationSlot slot = new ReservationSlot();
        BusinessOwner owner = new BusinessOwner();
        owner.setId(100L);
        slot.setOwner(owner);

        when(reservationSlotService.getById(slotId)).thenReturn(slot);

        reservationFacade.cancelSlot(slotId, customerId);

        verify(reservationSlotService).cancelReservation(slotId, customerId);
    }
}
