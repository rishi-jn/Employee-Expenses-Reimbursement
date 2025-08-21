package in.zeta.employeeExpenseManagement.service.summary;

import in.zeta.employeeExpenseManagement.dto.EmployeeSummaryDTO;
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
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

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

        when(expenseRepository.findTotalAmountByUser("",start, end,"")).thenReturn(totalAmount);
        when(expenseRepository.findMonthlyTotalsByUser("",start, end,"")).thenReturn(monthlyTotalsRaw);
        when(expenseRepository.findTypeBreakdownByUser("",start, end,"")).thenReturn(typeBreakdownRaw);

        when(mapper.toMonthlyTotals(monthlyTotalsRaw)).thenReturn(monthlyTotals);
        when(mapper.toTypeBreakdown(typeBreakdownRaw)).thenReturn(typeBreakdown);

        EmployeeSummaryDTO result = employeeSummaryService.getSummary("",start, end,"");

        assertNotNull(result);
        assertEquals(totalAmount, result.getTotalAmount());
        assertEquals(monthlyTotals, result.getMonthlyTotals());
        assertEquals(typeBreakdown, result.getTypeBreakdown());

        verify(expenseRepository).findTotalAmountByUser("",start, end,"");
        verify(expenseRepository).findMonthlyTotalsByUser("",start, end,"");
        verify(expenseRepository).findTypeBreakdownByUser("",start, end,"");
        verify(mapper).toMonthlyTotals(monthlyTotalsRaw);
        verify(mapper).toTypeBreakdown(typeBreakdownRaw);
    }

    @Test
    public void testGetSummary_WithNullTotal() {
        LocalDate start = LocalDate.of(2023, 1, 1);
        LocalDate end = LocalDate.of(2023, 12, 31);

        when(expenseRepository.findTotalAmountByUser("",start, end,"")).thenReturn(null);
        when(expenseRepository.findMonthlyTotalsByUser("",start, end,"")).thenReturn(Collections.emptyList());
        when(expenseRepository.findTypeBreakdownByUser("",start, end,"")).thenReturn(Collections.emptyList());

        when(mapper.toMonthlyTotals(any())).thenReturn(Collections.emptyList());
        when(mapper.toTypeBreakdown(any())).thenReturn(Collections.emptyList());

        EmployeeSummaryDTO result = employeeSummaryService.getSummary("",start, end,"");

        assertNotNull(result);
        assertEquals(0.0, result.getTotalAmount());
        assertTrue(result.getMonthlyTotals().isEmpty());
        assertTrue(result.getTypeBreakdown().isEmpty());
    }
}
