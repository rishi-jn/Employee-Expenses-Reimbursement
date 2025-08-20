package in.zeta.employeeExpenseManagement.controllers;

import in.zeta.employeeExpenseManagement.controller.SummaryController;
import in.zeta.employeeExpenseManagement.dto.AdminSummaryDTO;
import in.zeta.employeeExpenseManagement.dto.EmployeeSummaryDTO;
import in.zeta.employeeExpenseManagement.dto.MonthlyTotalDTO;
import in.zeta.employeeExpenseManagement.dto.TypeBreakdownDTO;
import in.zeta.employeeExpenseManagement.service.SummaryService;
import in.zeta.employeeExpenseManagement.utility.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SummaryControllerTest {

    @Mock
    private SummaryService summaryService;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private SummaryController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testEmployeeSummary_Success() {
        String authHeader = "Bearer valid.jwt.token";
        String token = "valid.jwt.token";
        String email = "user@example.com";

        EmployeeSummaryDTO expectedDto = EmployeeSummaryDTO.builder()
                .userEmail(email)
                .totalAmount(100.0)
                .monthlyTotals(new ArrayList<>())
                .typeBreakdown(new ArrayList<>())
                .build();

        when(jwtUtil.extractEmail(token)).thenReturn(email);
        when(summaryService.getEmployeeSummary(email,
                LocalDate.of(2025, 8, 1),
                LocalDate.of(2025, 8, 20)))
                .thenReturn(expectedDto);

        ResponseEntity<EmployeeSummaryDTO> response = controller.employeeSummary(
                authHeader,
                LocalDate.of(2025, 8, 1),
                LocalDate.of(2025, 8, 20));

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(expectedDto, response.getBody());

        verify(jwtUtil).extractEmail(token);
        verify(summaryService).getEmployeeSummary(email,
                LocalDate.of(2025, 8, 1),
                LocalDate.of(2025, 8, 20));
    }

    @Test
    void testEmployeeSummary_InvalidAuthHeader() {
        String badAuthHeader = "Bearer"; // too short, substring(7) will fail

        assertThrows(StringIndexOutOfBoundsException.class, () ->
                controller.employeeSummary(badAuthHeader, null, null)
        );
    }

    @Test
    void testAdminSummary_Success() {
        AdminSummaryDTO expectedDto = AdminSummaryDTO.builder()
                .totalAmount(5000.0)
                .monthlyTotals(List.of(
                        MonthlyTotalDTO.builder()
                                .month("2025-08")
                                .total(3000.0)
                                .build(),
                        MonthlyTotalDTO.builder()
                                .month("2025-07")
                                .total(2000.0)
                                .build()
                ))
                .typeBreakdown(List.of(
                        TypeBreakdownDTO.builder()
                                .expenseType("TRAVEL")
                                .totalAmount(1500.0)
                                .count(3L)
                                .build(),
                        TypeBreakdownDTO.builder()
                                .expenseType("FOOD")
                                .totalAmount(3500.0)
                                .count(5L)
                                .build()
                ))
                .build();
        when(summaryService.getAdminSummary(
                LocalDate.of(2025, 8, 1),
                LocalDate.of(2025, 8, 20)))
                .thenReturn(expectedDto);
        ResponseEntity<AdminSummaryDTO> response = controller.adminSummary(
                LocalDate.of(2025, 8, 1),
                LocalDate.of(2025, 8, 20));
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(expectedDto, response.getBody());
        verify(summaryService).getAdminSummary(
                LocalDate.of(2025, 8, 1),
                LocalDate.of(2025, 8, 20));
    }

}
