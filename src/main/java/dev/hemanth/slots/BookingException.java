package dev.hemanth.slots;

/** A request that is valid but cannot be carried out. */
public class BookingException extends RuntimeException {

    public enum Reason { SLOT_NOT_FOUND, BOOKING_NOT_FOUND, SLOT_FULL, SLOT_STARTED, ALREADY_BOOKED }

    private final Reason reason;

    public BookingException(Reason reason, String message) {
        super(message);
        this.reason = reason;
    }

    public Reason getReason() {
        return reason;
    }
}
