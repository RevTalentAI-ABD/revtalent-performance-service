package com.revtalent.performance_service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.revtalent.performance_service.config.JwtFilter;
import com.revtalent.performance_service.config.SecurityConfig;
import com.revtalent.performance_service.model.PerformanceReview;
import com.revtalent.performance_service.service.AuthService;
import com.revtalent.performance_service.service.PerformanceReviewService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PerformanceReviewController.class)
@Import({SecurityConfig.class})
public class PerformanceReviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PerformanceReviewService service;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtFilter jwtFilter; // Mocked because we're using @WithMockUser which bypasses custom filters

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(username = "emp1", roles = {"USER"})
    public void testCreateReview_ForbiddenForUser() throws Exception {
        PerformanceReview review = new PerformanceReview();
        mockMvc.perform(post("/api/performance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(review)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "hr1", roles = {"HR"})
    public void testCreateReview_AllowedForHR() throws Exception {
        PerformanceReview review = new PerformanceReview();
        when(service.create(any())).thenReturn(review);

        mockMvc.perform(post("/api/performance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(review)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "emp1", roles = {"USER"})
    public void testAcknowledge_AllowedForOwner() throws Exception {
        when(authService.canAcknowledge("emp1", "rev1")).thenReturn(true);
        when(service.acknowledge("rev1")).thenReturn(new PerformanceReview());

        mockMvc.perform(put("/api/performance/rev1/acknowledge"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "emp2", roles = {"USER"})
    public void testAcknowledge_ForbiddenForOther() throws Exception {
        when(authService.canAcknowledge("emp2", "rev1")).thenReturn(false);

        mockMvc.perform(put("/api/performance/rev1/acknowledge"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "manager1", roles = {"MANAGER"})
    public void testGetByReviewer_AllowedForCorrectManager() throws Exception {
        when(authService.isReviewer("manager1", 100L)).thenReturn(true);
        when(service.getByReviewer(100L)).thenReturn(List.of());

        mockMvc.perform(get("/api/performance/reviewer/100"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "manager2", roles = {"MANAGER"})
    public void testGetByReviewer_ForbiddenForOtherManager() throws Exception {
        when(authService.isReviewer("manager2", 100L)).thenReturn(false);

        mockMvc.perform(get("/api/performance/reviewer/100"))
                .andExpect(status().isForbidden());
    }
}
