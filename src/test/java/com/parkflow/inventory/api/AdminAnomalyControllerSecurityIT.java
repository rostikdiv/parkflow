package com.parkflow.inventory.api;

import com.parkflow.TestcontainersConfiguration;
import com.parkflow.inventory.application.AnomalyService;
import com.parkflow.reservation.application.ReconciliationService;
import com.parkflow.security.domain.AppUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class AdminAnomalyControllerSecurityIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AnomalyService anomalyService;

    // Prevent the @Scheduled reconciliation job from concurrently invoking the mocked AnomalyService during stubbing
    @MockitoBean
    private ReconciliationService reconciliationService;

    @Test
    void shouldDenyAccessIfNoRoleAdmin() throws Exception {
        // Setup User without ADMIN role
        AppUser testUser = new AppUser(UUID.randomUUID(), "user@example.com", "pass", "User", "123", "USER");
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(testUser, null, testUser.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);

        mockMvc.perform(get("/api/admin/v1/anomalies"))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowAccessIfRoleAdmin() throws Exception {
        // Setup User with ADMIN role
        AppUser adminUser = new AppUser(UUID.randomUUID(), "admin@example.com", "pass", "Admin", "123", "ADMIN");
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(adminUser, null, adminUser.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);

        doReturn(List.of()).when(anomalyService).getAnomalies(false);

        mockMvc.perform(get("/api/admin/v1/anomalies"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldDenyAccessIfNotAuthenticated() throws Exception {
        SecurityContextHolder.clearContext();

        mockMvc.perform(get("/api/admin/v1/anomalies"))
                .andExpect(status().isForbidden());
    }
}
