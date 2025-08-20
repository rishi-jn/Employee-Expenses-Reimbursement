package in.zeta.employeeExpenseManagement.service;

import in.zeta.employeeExpenseManagement.dto.*;
import in.zeta.employeeExpenseManagement.respository.ExpenseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SummaryServiceTest {
    @Mock
    private ExpenseRepository expenseRepository;

    private SummaryService summaryService;

    @BeforeEach
    public void setUp() {
        summaryService = new SummaryService(expenseRepository);
    }

    @Test
    public void testGetEmployeeSummary() {
        // Setup test data
        String userEmail = "employee@example.com";
        LocalDate startDate = LocalDate.of(2023, 1, 1);
        LocalDate endDate = LocalDate.of(2023, 12, 31);
        Double totalAmount = 1500.0;

        // Setup mock responses
        Object[] monthlyData1 = {"2023-01", 500.0};
        Object[] monthlyData2 = {"2023-02", 1000.0};
        List<Object[]> monthlyData = Arrays.asList(monthlyData1, monthlyData2);

        Object[] typeData1 = {"TRAVEL", 800.0, 5L};
        Object[] typeData2 = {"FOOD", 700.0, 10L};
        List<Object[]> typeData = Arrays.asList(typeData1, typeData2);

        when(expenseRepository.findTotalAmountByUser(userEmail, startDate, endDate)).thenReturn(totalAmount);
        when(expenseRepository.findMonthlyTotalsByUser(userEmail, startDate, endDate)).thenReturn(monthlyData);
        when(expenseRepository.findTypeBreakdownByUser(userEmail, startDate, endDate)).thenReturn(typeData);

        // Execute the method
        EmployeeSummaryDTO result = summaryService.getEmployeeSummary(userEmail, startDate, endDate);

        // Verify the results
        assertEquals(userEmail, result.getUserEmail());
        assertEquals(totalAmount, result.getTotalAmount());

        // Verify monthly totals
        assertEquals(2, result.getMonthlyTotals().size());
        assertEquals("2023-01", result.getMonthlyTotals().get(0).getMonth());
        assertEquals(500.0, result.getMonthlyTotals().get(0).getTotal());
        assertEquals("2023-02", result.getMonthlyTotals().get(1).getMonth());
        assertEquals(1000.0, result.getMonthlyTotals().get(1).getTotal());

        // Verify type breakdown
        assertEquals(2, result.getTypeBreakdown().size());
        assertEquals("TRAVEL", result.getTypeBreakdown().get(0).getExpenseType());
        assertEquals(800.0, result.getTypeBreakdown().get(0).getTotalAmount());
        assertEquals(5L, result.getTypeBreakdown().get(0).getCount());
        assertEquals("FOOD", result.getTypeBreakdown().get(1).getExpenseType());
        assertEquals(700.0, result.getTypeBreakdown().get(1).getTotalAmount());
        assertEquals(10L, result.getTypeBreakdown().get(1).getCount());

        // Verify the repository methods were called with correct parameters
        verify(expenseRepository).findTotalAmountByUser(userEmail, startDate, endDate);
        verify(expenseRepository).findMonthlyTotalsByUser(userEmail, startDate, endDate);
        verify(expenseRepository).findTypeBreakdownByUser(userEmail, startDate, endDate);
    }

    @Test
    public void testGetEmployeeSummaryWithNullTotal() {
        String userEmail = "employee@example.com";
        LocalDate startDate = LocalDate.of(2023, 1, 1);
        LocalDate endDate = LocalDate.of(2023, 12, 31);

        when(expenseRepository.findTotalAmountByUser(userEmail, startDate, endDate)).thenReturn(null);
        when(expenseRepository.findMonthlyTotalsByUser(userEmail, startDate, endDate)).thenReturn(List.of());
        when(expenseRepository.findTypeBreakdownByUser(userEmail, startDate, endDate)).thenReturn(List.of());

        EmployeeSummaryDTO result = summaryService.getEmployeeSummary(userEmail, startDate, endDate);

        assertEquals(0.0, result.getTotalAmount());
        assertTrue(result.getMonthlyTotals().isEmpty());
        assertTrue(result.getTypeBreakdown().isEmpty());
    }

    @Test
    public void testGetAdminSummary() {
        // Setup test data
        LocalDate startDate = LocalDate.of(2023, 1, 1);
        LocalDate endDate = LocalDate.of(2023, 12, 31);
        Double totalAmount = 5000.0;

        // Setup mock responses
        Object[] monthlyData1 = {"2023-01", 2000.0};
        Object[] monthlyData2 = {"2023-02", 3000.0};
        List<Object[]> monthlyData = Arrays.asList(monthlyData1, monthlyData2);

        Object[] typeData1 = {"TRAVEL", 3000.0, 15L};
        Object[] typeData2 = {"FOOD", 2000.0, 25L};
        List<Object[]> typeData = Arrays.asList(typeData1, typeData2);

        when(expenseRepository.findTotalAmountAll(startDate, endDate)).thenReturn(totalAmount);
        when(expenseRepository.findMonthlyTotalsAll(startDate, endDate)).thenReturn(monthlyData);
        when(expenseRepository.findTypeBreakdownAll(startDate, endDate)).thenReturn(typeData);

        // Execute the method
        AdminSummaryDTO result = summaryService.getAdminSummary(startDate, endDate);

        // Verify the results
        assertEquals(totalAmount, result.getTotalAmount());

        // Verify monthly totals
        assertEquals(2, result.getMonthlyTotals().size());
        assertEquals("2023-01", result.getMonthlyTotals().get(0).getMonth());
        assertEquals(2000.0, result.getMonthlyTotals().get(0).getTotal());
        assertEquals("2023-02", result.getMonthlyTotals().get(1).getMonth());
        assertEquals(3000.0, result.getMonthlyTotals().get(1).getTotal());

        // Verify type breakdown
        assertEquals(2, result.getTypeBreakdown().size());
        assertEquals("TRAVEL", result.getTypeBreakdown().get(0).getExpenseType());
        assertEquals(3000.0, result.getTypeBreakdown().get(0).getTotalAmount());
        assertEquals(15L, result.getTypeBreakdown().get(0).getCount());
        assertEquals("FOOD", result.getTypeBreakdown().get(1).getExpenseType());
        assertEquals(2000.0, result.getTypeBreakdown().get(1).getTotalAmount());
        assertEquals(25L, result.getTypeBreakdown().get(1).getCount());

        // Verify the repository methods were called with correct parameters
        verify(expenseRepository).findTotalAmountAll(startDate, endDate);
        verify(expenseRepository).findMonthlyTotalsAll(startDate, endDate);
        verify(expenseRepository).findTypeBreakdownAll(startDate, endDate);
    }

    @Test
    public void testGetAdminSummaryWithNullTotal() {
        LocalDate startDate = LocalDate.of(2023, 1, 1);
        LocalDate endDate = LocalDate.of(2023, 12, 31);

        when(expenseRepository.findTotalAmountAll(startDate, endDate)).thenReturn(null);
        when(expenseRepository.findMonthlyTotalsAll(startDate, endDate)).thenReturn(List.of());
        when(expenseRepository.findTypeBreakdownAll(startDate, endDate)).thenReturn(List.of());

        AdminSummaryDTO result = summaryService.getAdminSummary(startDate, endDate);

        assertEquals(0.0, result.getTotalAmount());
        assertTrue(result.getMonthlyTotals().isEmpty());
        assertTrue(result.getTypeBreakdown().isEmpty());
    }
}