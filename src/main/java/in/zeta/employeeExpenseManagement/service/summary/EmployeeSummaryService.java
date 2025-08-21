package in.zeta.employeeExpenseManagement.service.summary;

import in.zeta.employeeExpenseManagement.dto.EmployeeSummaryDTO;
import in.zeta.employeeExpenseManagement.dto.MonthlyTotalDTO;
import in.zeta.employeeExpenseManagement.dto.TypeBreakdownDTO;
import in.zeta.employeeExpenseManagement.mapper.SummaryMapper;
import in.zeta.employeeExpenseManagement.respository.ExpenseRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmployeeSummaryService {

    private final ExpenseRepository expenseRepository;
    private final SummaryMapper mapper;


    public EmployeeSummaryService(ExpenseRepository expenseRepository, SummaryMapper mapper) {
        this.expenseRepository = expenseRepository;
        this.mapper = mapper;
    }

    public EmployeeSummaryDTO getSummary(String email, LocalDate start, LocalDate end,String expenseType) {
        Double total = expenseRepository.findTotalAmountByUser(email, start, end, expenseType);
        List<MonthlyTotalDTO> monthly = mapper.toMonthlyTotals(expenseRepository.findMonthlyTotalsByUser(email, start, end,expenseType));
        List<TypeBreakdownDTO> types = mapper.toTypeBreakdown(expenseRepository.findTypeBreakdownByUser(email, start, end,expenseType));

        EmployeeSummaryDTO dto = new EmployeeSummaryDTO();
        dto.setUserEmail(email);
        dto.setTotalAmount(total == null ? 0.0 : total);
        dto.setMonthlyTotals(monthly);
        dto.setTypeBreakdown(types);
        return dto;
    }
}
