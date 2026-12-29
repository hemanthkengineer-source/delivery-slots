package dev.hemanth.slots;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BookingController {

    record SlotResponse(Long id, String area, Instant startsAt, Instant endsAt, int remaining) {
        static SlotResponse from(Slot slot) {
            return new SlotResponse(
                    slot.getId(), slot.getArea(), slot.getStartsAt(), slot.getEndsAt(), slot.remaining());
        }
    }

    record BookingRequest(@NotBlank @Size(max = 50) String customerId) {
    }

    record BookingResponse(Long id, Long slotId, String customerId) {
    }

    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    @GetMapping("/slots")
    List<SlotResponse> available(@RequestParam String area) {
        return service.findAvailable(area).stream().map(SlotResponse::from).toList();
    }

    @PostMapping("/slots/{slotId}/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    BookingResponse book(@PathVariable Long slotId, @Valid @RequestBody BookingRequest request) {
        Booking booking = service.book(slotId, request.customerId());
        return new BookingResponse(booking.getId(), booking.getSlotId(), booking.getCustomerId());
    }

    @DeleteMapping("/bookings/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void cancel(@PathVariable Long id) {
        service.cancel(id);
    }

    @ExceptionHandler
    ProblemDetail handle(BookingException e) {
        HttpStatus status = switch (e.getReason()) {
            case SLOT_NOT_FOUND, BOOKING_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case SLOT_FULL, SLOT_STARTED, ALREADY_BOOKED -> HttpStatus.CONFLICT;
        };
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, e.getMessage());
        problem.setProperty("reason", e.getReason());
        return problem;
    }
}
