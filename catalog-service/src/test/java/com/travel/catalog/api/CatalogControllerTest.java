package com.travel.catalog.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.travel.catalog.service.CatalogService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Web-layer tests: only the controller, JSON conversion and validation are
 * started. The service is replaced by a mock, so no database is involved.
 */
@WebMvcTest(CatalogController.class)
class CatalogControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    CatalogService service;

    @Test
    void createsDestination() throws Exception {
        when(service.createDestination(any()))
            .thenReturn(new DestinationResponse(1L, "Turkey", "Antalya", "Sea"));

        mockMvc.perform(post("/api/destinations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(destinationJson("Turkey", "Antalya")))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.city").value("Antalya"));
    }

    @Test
    void rejectsDestinationWithBlankCity() throws Exception {
        mockMvc.perform(post("/api/destinations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(destinationJson("Turkey", "")))
            .andExpect(status().isBadRequest());

        verify(service, never()).createDestination(any());
    }

    @Test
    void createsTour() throws Exception {
        when(service.createTour(any())).thenReturn(tourResponse("Antalya"));

        mockMvc.perform(post("/api/tours")
                .contentType(MediaType.APPLICATION_JSON)
                .content(tourJson("1200.00")))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.title").value("Week in Antalya"))
            .andExpect(jsonPath("$.availableSeats").value(20));
    }

    @Test
    void rejectsTourWithNonPositivePrice() throws Exception {
        mockMvc.perform(post("/api/tours")
                .contentType(MediaType.APPLICATION_JSON)
                .content(tourJson("-5")))
            .andExpect(status().isBadRequest());

        verify(service, never()).createTour(any());
    }

    @Test
    void passesCityFilterToService() throws Exception {
        when(service.findTours("Rome")).thenReturn(List.of(tourResponse("Rome")));

        mockMvc.perform(get("/api/tours").param("city", "Rome"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].city").value("Rome"));
    }

    @Test
    void returnsTourById() throws Exception {
        when(service.getTour(5L)).thenReturn(tourResponse("Antalya"));

        mockMvc.perform(get("/api/tours/5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.city").value("Antalya"));
    }

    private static String destinationJson(String country, String city) {
        return """
                {"country": "%s", "city": "%s", "description": "Sea"}
                """.formatted(country, city);
    }

    private static String tourJson(String price) {
        LocalDate start = LocalDate.now().plusDays(30);
        return """
                {"destinationId": 1, "title": "Week in Antalya",
                 "startDate": "%s", "endDate": "%s", "price": %s, "totalSeats": 20}
                """.formatted(start, start.plusDays(7), price);
    }

    private static TourResponse tourResponse(String city) {
        LocalDate start = LocalDate.now().plusDays(30);
        return new TourResponse(1L, 1L, "Turkey", city, "Week in Antalya", null,
            start, start.plusDays(7), new BigDecimal("1200.00"), 20, 20);
    }
}
