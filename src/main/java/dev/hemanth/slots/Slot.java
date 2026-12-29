package dev.hemanth.slots;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;

/** A delivery window in one area that can take a limited number of orders. */
@Entity
public class Slot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String area;
    private Instant startsAt;
    private Instant endsAt;
    private int capacity;
    private int booked;

    protected Slot() {
        // for JPA
    }

    public Slot(String area, Instant startsAt, Instant endsAt, int capacity) {
        this.area = area;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.capacity = capacity;
    }

    public Long getId() {
        return id;
    }

    public String getArea() {
        return area;
    }

    public Instant getStartsAt() {
        return startsAt;
    }

    public Instant getEndsAt() {
        return endsAt;
    }

    public int getBooked() {
        return booked;
    }

    public int remaining() {
        return capacity - booked;
    }

    public boolean hasStarted(Instant now) {
        return !now.isBefore(startsAt);
    }
}
