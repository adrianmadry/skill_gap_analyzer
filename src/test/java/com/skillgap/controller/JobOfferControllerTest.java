package com.skillgap.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import org.springframework.data.domain.Pageable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import com.skillgap.dto.response.JobOfferResponseDto;
import com.skillgap.exception.JobOfferNotFoundException;
import com.skillgap.exception.ResourceNotFoundException;
import com.skillgap.service.JobOfferService;
import com.skillgap.service.SkillExtractionService;
import com.skillgap.service.auth.JwtService;

import org.springframework.security.test.context.support.WithMockUser;

@WebMvcTest(JobOfferController.class)
@ActiveProfiles("test")
@WithMockUser(authorities = "ROLE_ADMIN")
public class JobOfferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JobOfferService jobOfferService;
    
    @MockBean
    private SkillExtractionService skillExtractionService;

    @MockBean 
    private JwtService jwtService;

    @Captor
    private ArgumentCaptor<Pageable> pageableCaptor;

    @Nested
    @DisplayName("Tests for getAllOffers() method")
    class getAllOffersTests {

        @Test
        @DisplayName("Should return 200 OK and pass correct pagination parameters to service")
        void shouldPassPaginationParamsToService() throws Exception {
            // Given
            int pageNumber = 1;
            int pageSize = 5;

            when(jobOfferService.getAllOffers(any(Pageable.class))).thenReturn(Page.empty());

            // When & Then
            mockMvc.perform(get("/api/offers")
                            .param("page", String.valueOf(pageNumber))
                            .param("size", String.valueOf(pageSize)))
                    .andExpect(status().isOk()); // 200 status code verification

            verify(jobOfferService).getAllOffers(pageableCaptor.capture());
            assertThat(pageableCaptor.getValue().getPageNumber()).isEqualTo(pageNumber);
            assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(pageSize);
        }

        @Test
        @DisplayName("Should return 500 Internal Server Error when service throws an exception")
        void shouldReturn500WhenServiceThrowsException() throws Exception {
            // Given
            when(jobOfferService.getAllOffers(any(Pageable.class)))
                                            .thenThrow(new RuntimeException("Database conn failed"));

            // When & Then
            mockMvc.perform(get("/api/offers")).andExpect(status().isInternalServerError());
            verify(jobOfferService).getAllOffers(any(Pageable.class));
        }

        @Test
        @DisplayName("Should use default pagination when no params provided")
        void shouldUseDefaultPagination() throws Exception {
            when(jobOfferService.getAllOffers(any(Pageable.class))).thenReturn(Page.empty());

            mockMvc.perform(get("/api/offers")).andExpect(status().isOk()); 
            
            verify(jobOfferService).getAllOffers(pageableCaptor.capture());
            assertThat(pageableCaptor.getValue().getPageNumber()).isEqualTo(0);
            assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(20);

        }
    }

    @Nested
    @DisplayName("Tests for getOfferById() method")
    class getOfferByIdTests {
        
        @Test
        @DisplayName("Should return 200 OK and return JobOfferResponseDto object")
        void shouldReturnJobOfferResponseDto() throws Exception {
            //Given
            Long id = 5L;
            JobOfferResponseDto responseDto = new JobOfferResponseDto(
                id,
                "Junior Java Backend Developer",
                "Acme Corp",
                "Warsaw",
                "Poland",
                "Junior",
                "Hybrid",
                "Spring Boot and PostgreSQL role",
                new BigDecimal("10000"),
                new BigDecimal("14000"),
                "PLN",
                LocalDate.of(2026, 11, 15),
                "JustJoin.it",
                Set.of("Java", "Spring Boot", "PostgreSQL")
            );

            when(jobOfferService.getOfferById(any(Long.class))).thenReturn(responseDto);

            //When & Then
            mockMvc.perform(get("/api/offers/{id}", id))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.id").value(5))
                        .andExpect(jsonPath("$.title").value("Junior Java Backend Developer"))
                        .andExpect(jsonPath("$.companyName").value("Acme Corp"))
                        .andExpect(jsonPath("$.city").value("Warsaw"))
                        .andExpect(jsonPath("$.currency").value("PLN"))
                        .andExpect(jsonPath("$.skills").isArray());

            verify(jobOfferService, times(1)).getOfferById(id);

        }

        @Test
        @DisplayName("Should return 404 Not Found when offer with given ID does not exist")
        void shouldHandleWhenIdNotFound() throws Exception {
            // Given
            Long id = 22L;
            when(jobOfferService.getOfferById(id)).thenThrow(new ResourceNotFoundException("message"));

            // When & Then
            mockMvc.perform(get("/api/offers/{id}", id))
                .andExpect(status().isNotFound());

        }

        @Test
        @DisplayName("Should return 500 Internal Server Error when service throws RuntimeException")
        void shouldReturn500WhenServiceThrowsException() throws Exception {
            // Given
            Long id = 5L;
            when(jobOfferService.getOfferById(id))
                                            .thenThrow(new RuntimeException("Database conn failed"));

            // When & Then
            mockMvc.perform(get("/api/offers/{id}", id))
                        .andExpect(status().isInternalServerError());
        }
  
    }

    @Nested
    @DisplayName("Tests for deleteOfferById() method")
    class deleteOfferByIdTests {

        @Test
        @DisplayName("Should return 204 response confirming deletion")
        void shouldReturn204Response() throws Exception {
            // Given
            Long id = 5L;
            doNothing().when(jobOfferService).deleteOfferById(id);

            // When & Then
            mockMvc.perform(delete("/api/offers/{id}", id).with(csrf()))
                        .andExpect(status().isNoContent())
                        .andExpect(content().string(""));
            verify(jobOfferService).deleteOfferById(id);
        }

        @Test
        @DisplayName("Should return 404 response when given ID does not exist")
        void shouldHandleWhenOfferNotFound() throws Exception {
            // Given
            Long id = 5L;
            doThrow(new JobOfferNotFoundException(id))
                                        .when(jobOfferService).deleteOfferById(id);


            // When & Then
            mockMvc.perform(delete("/api/offers/{id}", id).with(csrf()))
                        .andExpect(status().isNotFound());
            verify(jobOfferService).deleteOfferById(id);
        }

        @Test
        @DisplayName("Should return 500 Internal Server Error when service throws RuntimeException")
        void shouldReturn500WhenServiceThrowsException() throws Exception {
            // Given
            Long id = 5L;
            doThrow(new RuntimeException("Database conn failed"))
                                            .when(jobOfferService).deleteOfferById(id);
            
            // When & Then
            mockMvc.perform(delete("/api/offers/{id}", id).with(csrf()))
                        .andExpect(status().isInternalServerError());
        }
    }

}
