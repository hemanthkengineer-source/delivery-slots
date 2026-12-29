package dev.hemanth.slots;

import static dev.hemanth.slots.BookingException.Reason.ALREADY_BOOKED;
import static dev.hemanth.slots.BookingException.Reason.BOOKING_NOT_FOUND;
import static dev.hemanth.slots.BookingException.Reason.SLOT_FULL;
import static dev.hemanth.slots.BookingException.Reason.SLOT_NOT_FOUND;
import static dev.hemanth.slots.BookingException.Reason.SLOT_STARTED;

import java.time.Clock;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {

    private final SlotRepository slots;
    private final BookingRepository bookings;
    private final Clock clock;

    public BookingService(SlotRepository slots, BookingRepository bookings, Clock clock) {
        this.slots = slots;
        this.bookings = bookings;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<Slot> findAvailable(String area) {
        return slots.findAvailable(area, clock.instant());
    }

    @Transactional
    public Booking book(Long slotId, String customerId) {
        Slot slot = findSlot(slotId);
        requireNotStarted(slot);
        if (bookings.existsBySlotIdAndCustomerId(slotId, customerId)) {
            throw alreadyBooked();
        }
        if (slots.takePlace(slotId) == 0) {
            throw new BookingException(SLOT_FULL, "This slot is full");
        }
        try {
            return bookings.saveAndFlush(new Booking(slotId, customerId));
        } catch (DataIntegrityViolationException e) {
            // The same customer booked twice at the same moment. The exception
            // rolls the transaction back, which also returns the place.
            throw alreadyBooked();
        }
    }

    @Transactional
    public void cancel(Long bookingId) {
        Booking booking = bookings.findById(bookingId).orElseThrow(BookingService::bookingNotFound);
        requireNotStarted(findSlot(booking.getSlotId()));
        // Only the call that really removes the booking may return the place.
        if (bookings.remove(bookingId) == 0) {
            throw bookingNotFound();
        }
        slots.releasePlace(booking.getSlotId());
    }

    private Slot findSlot(Long id) {
        return slots.findById(id)
                .orElseThrow(() -> new BookingException(SLOT_NOT_FOUND, "Slot not found"));
    }

    private void requireNotStarted(Slot slot) {
        if (slot.hasStarted(clock.instant())) {
            throw new BookingException(SLOT_STARTED, "This slot has already started");
        }
    }

    private static BookingException alreadyBooked() {
        return new BookingException(ALREADY_BOOKED, "This customer already has a booking in this slot");
    }

    private static BookingException bookingNotFound() {
        return new BookingException(BOOKING_NOT_FOUND, "Booking not found");
    }
}
