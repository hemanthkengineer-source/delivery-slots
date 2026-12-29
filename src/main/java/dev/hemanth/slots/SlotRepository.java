package dev.hemanth.slots;

import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface SlotRepository extends JpaRepository<Slot, Long> {

    @Query("""
            select s from Slot s
            where s.area = :area and s.startsAt > :now and s.booked < s.capacity
            order by s.startsAt
            """)
    List<Slot> findAvailable(String area, Instant now);

    /**
     * Checks for space and takes one place in a single SQL statement, so two
     * customers cannot both take the last place.
     *
     * @return 1 if a place was taken, 0 if the slot is full
     */
    @Modifying
    @Query("update Slot s set s.booked = s.booked + 1 where s.id = :id and s.booked < s.capacity")
    int takePlace(Long id);

    @Modifying
    @Query("update Slot s set s.booked = s.booked - 1 where s.id = :id")
    void releasePlace(Long id);
}
