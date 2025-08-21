package in.zeta.employeeExpenseManagement.service.summary;

import in.zeta.employeeExpenseManagement.dto.AdminSummaryDTO;
import in.zeta.employeeExpenseManagement.dto.MonthlyTotalDTO;
import in.zeta.employeeExpenseManagement.dto.TypeBreakdownDTO;
import in.zeta.employeeExpenseManagement.mapper.SummaryMapper;
import in.zeta.employeeExpenseManagement.projection.MonthlyTotalView;
import in.zeta.employeeExpenseManagement.projection.TypeBreakdownView;
import in.zeta.employeeExpenseManagement.respository.ExpenseRepository;
import in.zeta.employeeExpenseManagement.util.CommonObjectUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
@ExtendWith(MockitoExtension.class)
public class AdminSummaryServiceTest {
    @Mock
    private ExpenseRepository expenseRepository;
    @Mock
    private SummaryMapper mapper;

    private AdminSummaryService adminSummaryService;

    @BeforeEach
    public void setUp() {
        adminSummaryService = new AdminSummaryService(expenseRepository, mapper);
    }

    @Test
    public void testGetSummary_WithData() {
        LocalDate start = CommonObjectUtils.START_DATE;
        LocalDate end = CommonObjectUtils.END_DATE;
        Double totalAmount = 1500.0;
        List<MonthlyTotalView> monthlyTotalsRaw = CommonObjectUtils.getMonthlyTotalViews();
        List<MonthlyTotalDTO> monthlyTotals = CommonObjectUtils.getMonthlyTotalDTOs();
        List<TypeBreakdownView> typeBreakdownRaw = CommonObjectUtils.getTypeBreakdownViews();
        List<TypeBreakdownDTO> typeBreakdown = CommonObjectUtils.getTypeBreakdownDTOs();

        when(expenseRepository.findTotalAmountAll(start, end)).thenReturn(totalAmount);
        when(expenseRepository.findMonthlyTotalsAll(start, end)).thenReturn(monthlyTotalsRaw);
        when(expenseRepository.findTypeBreakdownAll(start, end)).thenReturn(typeBreakdownRaw);

        when(mapper.toMonthlyTotals(monthlyTotalsRaw)).thenReturn(monthlyTotals);
        when(mapper.toTypeBreakdown(typeBreakdownRaw)).thenReturn(typeBreakdown);

        AdminSummaryDTO result = adminSummaryService.getSummary(start, end);

        assertNotNull(result);
        assertEquals(totalAmount, result.getTotalAmount());
        assertEquals(monthlyTotals, result.getMonthlyTotals());
        assertEquals(typeBreakdown, result.getTypeBreakdown());

        verify(expenseRepository).findTotalAmountAll(start, end);
        verify(expenseRepository).findMonthlyTotalsAll(start, end);
        verify(expenseRepository).findTypeBreakdownAll(start, end);
        verify(mapper).toMonthlyTotals(monthlyTotalsRaw);
        verify(mapper).toTypeBreakdown(typeBreakdownRaw);
    }

    @Test
    public void testGetSummary_WithNullTotal() {
        LocalDate start = CommonObjectUtils.START_DATE;
        LocalDate end = CommonObjectUtils.END_DATE;

        when(expenseRepository.findTotalAmountAll(start, end)).thenReturn(null);
        when(expenseRepository.findMonthlyTotalsAll(start, end)).thenReturn(Collections.emptyList());
        when(expenseRepository.findTypeBreakdownAll(start, end)).thenReturn(Collections.emptyList());

        when(mapper.toMonthlyTotals(any())).thenReturn(Collections.emptyList());
        when(mapper.toTypeBreakdown(any())).thenReturn(Collections.emptyList());

        AdminSummaryDTO result = adminSummaryService.getSummary(start, end);

        assertNotNull(result);
        assertEquals(0.0, result.getTotalAmount());
        assertTrue(result.getMonthlyTotals().isEmpty());
        assertTrue(result.getTypeBreakdown().isEmpty());
    }
}
