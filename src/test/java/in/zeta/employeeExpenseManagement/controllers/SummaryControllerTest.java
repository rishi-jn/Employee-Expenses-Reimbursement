package in.zeta.employeeExpenseManagement.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.zeta.employeeExpenseManagement.controller.SummaryController;
import in.zeta.employeeExpenseManagement.dto.AdminSummaryDTO;
import in.zeta.employeeExpenseManagement.dto.EmployeeSummaryDTO;
import in.zeta.employeeExpenseManagement.dto.MonthlyTotalDTO;
import in.zeta.employeeExpenseManagement.dto.TypeBreakdownDTO;
import in.zeta.employeeExpenseManagement.service.summary.AdminSummaryService;
import in.zeta.employeeExpenseManagement.service.summary.EmployeeSummaryService;
import in.zeta.employeeExpenseManagement.utility.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
public class SummaryControllerTest {

    @Mock
    private EmployeeSummaryService employeeSummaryService;

    @Mock
    private AdminSummaryService adminSummaryService;

    @Mock
    private JwtUtil jwtUtil;

    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        SummaryController summaryController =
                new SummaryController(employeeSummaryService, adminSummaryService, jwtUtil);

        mockMvc = MockMvcBuilders.standaloneSetup(summaryController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void testEmployeeSummary() throws Exception {
        String token = "jwt.token";
        String userEmail = "employee@example.com";
        LocalDate startDate = LocalDate.of(2025, 1, 1);
        LocalDate endDate = LocalDate.of(2025, 1, 31);

        EmployeeSummaryDTO dto = EmployeeSummaryDTO.builder()
                .totalAmount(0.0)
                .monthlyTotals(new ArrayList<>())
                .typeBreakdown(new ArrayList<>())
                .build();

        Mockito.when(jwtUtil.extractEmail(token)).thenReturn(userEmail);
        Mockito.when(employeeSummaryService.getSummary(userEmail, startDate, endDate,""))
                .thenReturn(dto);

        mockMvc.perform(get("/claims/summary")
                        .header("Authorization", "Bearer " + token)
                        .param("startDate", startDate.toString())
                        .param("endDate", endDate.toString())
                        .param("expenseType", ""))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(dto)));

        Mockito.verify(jwtUtil).extractEmail(token);
        Mockito.verify(employeeSummaryService).getSummary(userEmail, startDate, endDate,"");
    }

    @Test
    void testAdminSummary() throws Exception {
        LocalDate startDate = LocalDate.of(2025, 2, 1);
        LocalDate endDate = LocalDate.of(2025, 2, 28);

        AdminSummaryDTO dto = AdminSummaryDTO.builder()
                .totalAmount(5000.0)
                .monthlyTotals(List.of(
                        MonthlyTotalDTO.builder()
                                .month("February")
                                .total(2500.0)
                                .build()
                ))
                .typeBreakdown(List.of(
                        TypeBreakdownDTO.builder()
                                .expenseType("Travel")
                                .totalAmount(3000.0)
                                .count(5L)
                                .build(),
                        TypeBreakdownDTO.builder()
                                .expenseType("Food")
                                .totalAmount(2000.0)
                                .count(3L)
                                .build()
                ))
                .build();

        Mockito.when(adminSummaryService.getSummary(startDate, endDate)).thenReturn(dto);

        mockMvc.perform(get("/admin/summary")
                        .param("startDate", startDate.toString())
                        .param("endDate", endDate.toString()))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(dto)));

        Mockito.verify(adminSummaryService).getSummary(startDate, endDate);
    }
}
