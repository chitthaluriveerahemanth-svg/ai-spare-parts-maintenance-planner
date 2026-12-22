package com.smartfactory.planner;

import com.smartfactory.planner.controller.MachineController;
import com.smartfactory.planner.controller.ReportController;
import com.smartfactory.planner.repository.MachineRepository;
import com.smartfactory.planner.repository.UserRepository;
import com.smartfactory.planner.security.CustomUserDetailsService;
import com.smartfactory.planner.security.JwtUtil;
import com.smartfactory.planner.security.SecurityConfig;
import com.smartfactory.planner.service.ReportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {MachineController.class, ReportController.class})
@Import(SecurityConfig.class)
class SecurityRbacTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private MachineRepository machineRepository;
    @MockBean private UserRepository userRepository;
    @MockBean private ReportService reportService;
    @MockBean private JwtUtil jwtUtil;
    @MockBean private CustomUserDetailsService customUserDetailsService;

    @Test
    void unauthenticatedRequestIsRejected() throws Exception {
        mockMvc.perform(get("/api/machines"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "staff1", roles = {"MAINTENANCE_STAFF"})
    void maintenanceStaffCannotAccessAdminReports() throws Exception {
        mockMvc.perform(get("/api/reports/inventory"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "staff1", roles = {"MAINTENANCE_STAFF"})
    void maintenanceStaffCannotCreateMachines() throws Exception {
        mockMvc.perform(post("/api/machines")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"machineCode\":\"M-99\",\"name\":\"Test\",\"machineType\":\"CNC\",\"department\":\"Machining\",\"installationDate\":\"2024-01-01\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void adminCanAccessReportsAndMachines() throws Exception {
        when(reportService.getReportData("inventory")).thenReturn(List.of());
        mockMvc.perform(get("/api/reports/inventory"))
                .andExpect(status().isOk());

        when(machineRepository.findAll()).thenReturn(List.of());
        mockMvc.perform(get("/api/machines"))
                .andExpect(status().isOk());
    }
}
