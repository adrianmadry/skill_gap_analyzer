package com.skillgap.controller;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

public class AdminDataControllerTest {
    @Test
    void testGetAvalibleProviders() {

    }

    // @Nested
    // @DisplayName("Tests for getUnknownSkills() method")
    // class getUnknownSkillsTests {
    //     @Test
    //     @DisplayName("Should return unknown skills statistics and correct JSON structure")
    //     void shouldReturnUnknownSkills() throws Exception {
    //         // Given
    //         Map<String, Integer> unknownSkills = new LinkedHashMap<>();
    //         unknownSkills.put("java", 24);
    //         unknownSkills.put("python", 11);
    //         when(skillExtractionService.getUnknownSkillsCounter()).thenReturn(unknownSkills);

    //         // When && Then
    //         mockMvc.perform(get("/api/stats/unknown-skills"))
    //                             .andExpect(status().isOk())
    //                             .andExpect(jsonPath("$.java").value(24))
    //                             .andExpect(jsonPath("$.python").value(11))
    //                             .andExpect(jsonPath("$.length()").value(2));
                                
    //         verify(skillExtractionService, times(1)).getUnknownSkillsCounter();
    //     }

    //     @Test
    //     @DisplayName("Should return empty Map if that was output from service")
    //     void shouldHandleEmptyMapFromService() throws Exception {
    //         // Given
    //         when(skillExtractionService.getUnknownSkillsCounter()).thenReturn(new LinkedHashMap<>());

    //         // When & Then
    //         mockMvc.perform(get("/api/stats/unknown-skills"))
    //                             .andExpect(status().isOk())
    //                             .andExpect(jsonPath("$.length()").value(0));
                                
    //         verify(skillExtractionService).getUnknownSkillsCounter();
    //     }

    // }

    @Test
    void testTriggerImportByProvider() {

    }
}
