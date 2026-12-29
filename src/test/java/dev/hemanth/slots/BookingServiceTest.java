package dev.hemanth.slots;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hemanth.slots.BookingException.Reason;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.IntFunction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class BookingServiceTest {

    @Autowired
    private BookingService service;
    @Autowired
    private SlotRepository slots;
    @Autowired
    private BookingRepository bookings;

    @BeforeEach
    void clean() {
        bookings.deleteAll();
        slots.deleteAll();
    }

    @Test
    void manyCustomersAtOnceNeverOverbookASlot() throws Exception {
        Long slotId = slotStartingIn(24, 10);

        List<Reason> failures = runTogether(50, i -> () -> service.book(slotId, "customer-" + i));

        assertThat(failures).hasSize(40).containsOnly(Reason.SLOT_FULL);
        assertThat(bookings.count()).isEqualTo(10);
        assertThat(bookedIn(slotId)).isEqualTo(10);
    }

    @Test
    void sameCustomerClickingManyTimesGetsOneBooking() throws Exception {
        Long slotId = slotStartingIn(24, 10);

        List<Reason> failures = runTogether(20, i -> () -> service.book(slotId, "anna"));

        assertThat(failures).hasSize(19).containsOnly(Reason.ALREADY_BOOKED);
        assertThat(bookedIn(slotId)).isEqualTo(1);
    }

    @Test
    void cancellingTwiceAtOnceReturnsOnlyOnePlace() throws Exception {
        Long slotId = slotStartingIn(24, 10);
        service.book(slotId, "anna");
        Long bookingId = service.book(slotId, "ben").getId();

        List<Reason> failures = runTogether(10, i -> () -> {
            service.cancel(bookingId);
            return null;
        });

        assertThat(failures).hasSize(9).containsOnly(Reason.BOOKING_NOT_FOUND);
        assertThat(bookedIn(slotId)).isEqualTo(1);
    }

    @Test
    void cancellingMakesRoomForSomeoneElse() {
        Long slotId = slotStartingIn(24, 1);
        Long bookingId = service.book(slotId, "anna").getId();

        service.cancel(bookingId);

        assertThat(service.book(slotId, "ben").getCustomerId()).isEqualTo("ben");
    }

    @Test
    void aSlotThatHasStartedCannotBeBooked() {
        Long slotId = slotStartingIn(-1, 10);

        assertThatThrownBy(() -> service.book(slotId, "anna"))
                .isInstanceOfSatisfying(BookingException.class,
                        e -> assertThat(e.getReason()).isEqualTo(Reason.SLOT_STARTED));
    }

    @Test
    void onlyFutureSlotsWithSpaceInTheAreaAreListed() {
        Long open = slotStartingIn(24, 5);
        slotStartingIn(-1, 5);
        Long full = slotStartingIn(25, 1);
        service.book(full, "anna");
        saveSlot("UTR", 24, 5);

        assertThat(service.findAvailable("AMS")).extracting(Slot::getId).containsExactly(open);
    }

    private Long slotStartingIn(int hours, int capacity) {
        return saveSlot("AMS", hours, capacity);
    }

    private Long saveSlot(String area, int hours, int capacity) {
        Instant start = Instant.now().plus(hours, ChronoUnit.HOURS);
        return slots.save(new Slot(area, start, start.plus(1, ChronoUnit.HOURS), capacity)).getId();
    }

    private int bookedIn(Long slotId) {
        return slots.findById(slotId).orElseThrow().getBooked();
    }

    /** Starts all calls at the same moment and returns the reasons of those that failed. */
    private static List<Reason> runTogether(int calls, IntFunction<Callable<?>> call) throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        List<Reason> failures = new ArrayList<>();
        try (var pool = Executors.newFixedThreadPool(calls)) {
            List<Future<?>> results = new ArrayList<>();
            for (int i = 0; i < calls; i++) {
                Callable<?> task = call.apply(i);
                results.add(pool.submit(() -> {
                    start.await();
                    try {
                        task.call();
                        return null;
                    } catch (BookingException e) {
                        return e.getReason();
                    }
                }));
            }
            start.countDown();
            for (Future<?> result : results) {
                if (result.get() instanceof Reason reason) {
                    failures.add(reason);
                }
            }
        }
        return failures;
    }
}
