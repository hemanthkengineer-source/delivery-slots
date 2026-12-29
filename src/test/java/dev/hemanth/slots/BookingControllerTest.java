package dev.hemanth.slots;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.hemanth.slots.BookingException.Reason;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(BookingController.class)
class BookingControllerTest {

    @Autowired
    private MockMvc mvc;
    @MockitoBean
    private BookingService service;

    @Test
    void bookingReturns201() throws Exception {
        when(service.book(1L, "anna")).thenReturn(new Booking(1L, "anna"));

        postBooking("{\"customerId\": \"anna\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerId").value("anna"));
    }

    @Test
    void fullSlotReturns409WithTheReason() throws Exception {
        when(service.book(1L, "anna")).thenThrow(new BookingException(Reason.SLOT_FULL, "This slot is full"));

        postBooking("{\"customerId\": \"anna\"}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.reason").value("SLOT_FULL"));
    }

    @Test
    void unknownSlotReturns404() throws Exception {
        when(service.book(1L, "anna")).thenThrow(new BookingException(Reason.SLOT_NOT_FOUND, "Slot not found"));

        postBooking("{\"customerId\": \"anna\"}").andExpect(status().isNotFound());
    }

    @Test
    void blankCustomerReturns400() throws Exception {
        postBooking("{\"customerId\": \" \"}").andExpect(status().isBadRequest());
    }

    @Test
    void missingAreaReturns400() throws Exception {
        mvc.perform(get("/slots")).andExpect(status().isBadRequest());
    }

    private ResultActions postBooking(String json) throws Exception {
        return mvc.perform(post("/slots/1/bookings").contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
