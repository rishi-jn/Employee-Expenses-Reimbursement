package in.zeta.employeeExpenseManagement.service.summary;

import in.zeta.employeeExpenseManagement.dto.AdminSummaryDTO;
import in.zeta.employeeExpenseManagement.dto.MonthlyTotalDTO;
import in.zeta.employeeExpenseManagement.dto.TypeBreakdownDTO;
import in.zeta.employeeExpenseManagement.mapper.SummaryMapper;
import in.zeta.employeeExpenseManagement.respository.ExpenseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class AdminSummaryService {

    private final ExpenseRepository expenseRepository;
    private final SummaryMapper mapper;

    @Autowired
    public AdminSummaryService(ExpenseRepository expenseRepository, SummaryMapper mapper) {
        this.expenseRepository = expenseRepository;
        this.mapper = mapper;
    }

    public AdminSummaryDTO getSummary(LocalDate start, LocalDate end) {
        Double total = expenseRepository.findTotalAmountAll(start, end);
        List<MonthlyTotalDTO> monthly = mapper.toMonthlyTotals(expenseRepository.findMonthlyTotalsAll(start, end));
        List<TypeBreakdownDTO> types = mapper.toTypeBreakdown(expenseRepository.findTypeBreakdownAll(start, end));

        AdminSummaryDTO dto = new AdminSummaryDTO();
        dto.setTotalAmount(total == null ? 0.0 : total);
        dto.setMonthlyTotals(monthly);
        dto.setTypeBreakdown(types);
        return dto;
    }
}

