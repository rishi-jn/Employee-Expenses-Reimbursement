package in.zeta.employeeExpenseManagement.service.summary;

import in.zeta.employeeExpenseManagement.dto.EmployeeSummaryDTO;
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
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static in.zeta.employeeExpenseManagement.util.CommonObjectUtils.DUMMY_EMAIL;
import static in.zeta.employeeExpenseManagement.util.CommonObjectUtils.EXPENSE_TYPE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
public class EmployeeSummaryServiceTest {
    @Mock
    private ExpenseRepository expenseRepository;
    @Mock
    private SummaryMapper mapper;

    private EmployeeSummaryService employeeSummaryService;

    @BeforeEach
    public void setUp() {
        employeeSummaryService = new EmployeeSummaryService(expenseRepository, mapper);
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

        when(expenseRepository.findTotalAmountByUser(DUMMY_EMAIL,start, end,EXPENSE_TYPE)).thenReturn(totalAmount);
        when(expenseRepository.findMonthlyTotalsByUser(DUMMY_EMAIL,start, end,EXPENSE_TYPE)).thenReturn(monthlyTotalsRaw);
        when(expenseRepository.findTypeBreakdownByUser(DUMMY_EMAIL,start, end,EXPENSE_TYPE)).thenReturn(typeBreakdownRaw);
        when(mapper.toMonthlyTotals(monthlyTotalsRaw)).thenReturn(monthlyTotals);
        when(mapper.toTypeBreakdown(typeBreakdownRaw)).thenReturn(typeBreakdown);

        EmployeeSummaryDTO result = employeeSummaryService.getSummary(DUMMY_EMAIL,start, end,EXPENSE_TYPE);

        assertNotNull(result);
        assertEquals(totalAmount, result.getTotalAmount());
        assertEquals(monthlyTotals, result.getMonthlyTotals());
        assertEquals(typeBreakdown, result.getTypeBreakdown());

        verify(expenseRepository).findTotalAmountByUser(DUMMY_EMAIL,start, end,EXPENSE_TYPE);
        verify(expenseRepository).findMonthlyTotalsByUser(DUMMY_EMAIL,start, end,EXPENSE_TYPE);
        verify(expenseRepository).findTypeBreakdownByUser(DUMMY_EMAIL,start, end,EXPENSE_TYPE);
        verify(mapper).toMonthlyTotals(monthlyTotalsRaw);
        verify(mapper).toTypeBreakdown(typeBreakdownRaw);
    }

    @Test
    public void testGetSummary_WithNullTotal() {
        LocalDate start = CommonObjectUtils.START_DATE;
        LocalDate end = CommonObjectUtils.END_DATE;
        
        when(expenseRepository.findTotalAmountByUser(DUMMY_EMAIL,start, end,EXPENSE_TYPE)).thenReturn(null);
        when(expenseRepository.findMonthlyTotalsByUser(DUMMY_EMAIL,start, end,EXPENSE_TYPE)).thenReturn(Collections.emptyList());
        when(expenseRepository.findTypeBreakdownByUser(DUMMY_EMAIL,start, end,EXPENSE_TYPE)).thenReturn(Collections.emptyList());
        when(mapper.toMonthlyTotals(any())).thenReturn(Collections.emptyList());
        when(mapper.toTypeBreakdown(any())).thenReturn(Collections.emptyList());

        EmployeeSummaryDTO result = employeeSummaryService.getSummary(DUMMY_EMAIL,start, end,EXPENSE_TYPE);

        assertNotNull(result);
        assertEquals(0.0, result.getTotalAmount());
        assertTrue(result.getMonthlyTotals().isEmpty());
        assertTrue(result.getTypeBreakdown().isEmpty());
    }
}
