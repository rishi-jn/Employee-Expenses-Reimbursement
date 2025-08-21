package in.zeta.employeeExpenseManagement.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.zeta.employeeExpenseManagement.controller.SummaryController;
import in.zeta.employeeExpenseManagement.dto.AdminSummaryDTO;
import in.zeta.employeeExpenseManagement.dto.EmployeeSummaryDTO;
import in.zeta.employeeExpenseManagement.service.summary.AdminSummaryService;
import in.zeta.employeeExpenseManagement.service.summary.EmployeeSummaryService;
import in.zeta.employeeExpenseManagement.util.CommonObjectUtils;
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

import static in.zeta.employeeExpenseManagement.util.CommonObjectUtils.JWT_TOKEN;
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
        String userEmail = "employee@example.com";
        LocalDate startDate = CommonObjectUtils.START_DATE;
        LocalDate endDate = CommonObjectUtils.END_DATE;

        EmployeeSummaryDTO dto = CommonObjectUtils.getDefaultEmployeeSummaryDTO();

        Mockito.when(jwtUtil.extractEmail(JWT_TOKEN)).thenReturn(userEmail);
        Mockito.when(employeeSummaryService.getSummary(userEmail, startDate, endDate,""))
                .thenReturn(dto);

        mockMvc.perform(get("/claims/summary")
                        .header("Authorization", "Bearer " + JWT_TOKEN)
                        .param("startDate", startDate.toString())
                        .param("endDate", endDate.toString())
                        .param("expenseType", ""))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(dto)));

        Mockito.verify(jwtUtil).extractEmail(JWT_TOKEN);
        Mockito.verify(employeeSummaryService).getSummary(userEmail, startDate, endDate,"");
    }

    @Test
    void testAdminSummary() throws Exception {
        LocalDate startDate = CommonObjectUtils.START_DATE;
        LocalDate endDate = CommonObjectUtils.END_DATE;

        AdminSummaryDTO dto = CommonObjectUtils.getDefaultAdminSummaryDTO();

        Mockito.when(adminSummaryService.getSummary(startDate, endDate)).thenReturn(dto);

        mockMvc.perform(get("/admin/summary")
                        .param("startDate", startDate.toString())
                        .param("endDate", endDate.toString()))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(dto)));

        Mockito.verify(adminSummaryService).getSummary(startDate, endDate);
    }
}
