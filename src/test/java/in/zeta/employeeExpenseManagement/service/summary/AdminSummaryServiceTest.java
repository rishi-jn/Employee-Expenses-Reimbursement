package in.zeta.employeeExpenseManagement.service.summary;

import in.zeta.employeeExpenseManagement.dto.AdminSummaryDTO;
import in.zeta.employeeExpenseManagement.dto.MonthlyTotalDTO;
import in.zeta.employeeExpenseManagement.dto.TypeBreakdownDTO;
import in.zeta.employeeExpenseManagement.mapper.SummaryMapper;
import in.zeta.employeeExpenseManagement.projection.MonthlyTotalView;
import in.zeta.employeeExpenseManagement.projection.TypeBreakdownView;
import in.zeta.employeeExpenseManagement.respository.ExpenseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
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
        LocalDate start = LocalDate.of(2023, 1, 1);
        LocalDate end = LocalDate.of(2023, 12, 31);

        Double totalAmount = 1500.0;

        List<MonthlyTotalView> monthlyTotalsRaw = Arrays.asList(
                new MonthlyTotalView() {
                    @Override
                    public String getMonth() {
                        return "2023-01";
                    }

                    @Override
                    public Double getTotal() {
                        return 100.0;
                    }
                },
                new MonthlyTotalView() {
                    @Override
                    public String getMonth() {
                        return "2023-02";
                    }

                    @Override
                    public Double getTotal() {
                        return 200.0;
                    }
                }
        );

        List<MonthlyTotalDTO> monthlyTotals = Arrays.asList(
                new MonthlyTotalDTO("2023-01", 500.0),
                new MonthlyTotalDTO("2023-02", 1000.0)
        );

        List<TypeBreakdownView> typeBreakdownRaw = Arrays.asList(
                new TypeBreakdownView() {
                    @Override
                    public String getType() {
                        return "FOOD";
                    }

                    @Override
                    public Double getTotal() {
                        return 700.0;
                    }

                    @Override
                    public Long getCnt() {
                        return 1L;
                    }
                },
                new TypeBreakdownView() {
                    @Override
                    public String getType() {
                        return "TRAVEL";
                    }

                    @Override
                    public Double getTotal() {
                        return 800.0;
                    }

                    @Override
                    public Long getCnt() {
                        return 1L;
                    }
                }
        );

        List<TypeBreakdownDTO> typeBreakdown = Arrays.asList(
                new TypeBreakdownDTO("FOOD", 700.0,1L),
                new TypeBreakdownDTO("TRAVEL", 800.0,1L)
        );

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
        LocalDate start = LocalDate.of(2023, 1, 1);
        LocalDate end = LocalDate.of(2023, 12, 31);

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
