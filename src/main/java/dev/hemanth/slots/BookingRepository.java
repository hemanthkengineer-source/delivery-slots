package dev.hemanth.slots;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    boolean existsBySlotIdAndCustomerId(Long slotId, String customerId);

    /** @return 1 if this call removed the booking, 0 if it was already gone */
    @Modifying
    @Query("delete from Booking b where b.id = :id")
    int remove(Long id);
}
