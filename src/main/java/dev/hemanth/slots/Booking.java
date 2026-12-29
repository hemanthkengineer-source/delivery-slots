package dev.hemanth.slots;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long slotId;
    private String customerId;

    protected Booking() {
        // for JPA
    }

    public Booking(Long slotId, String customerId) {
        this.slotId = slotId;
        this.customerId = customerId;
    }

    public Long getId() {
        return id;
    }

    public Long getSlotId() {
        return slotId;
    }

    public String getCustomerId() {
        return customerId;
    }
}
