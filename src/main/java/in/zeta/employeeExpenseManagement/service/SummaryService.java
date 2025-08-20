package in.zeta.employeeExpenseManagement.service;

import in.zeta.employeeExpenseManagement.dto.*;
import in.zeta.employeeExpenseManagement.respository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SummaryService {

    private final ExpenseRepository expenseRepository;

    @Autowired
    public SummaryService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public EmployeeSummaryDTO getEmployeeSummary(String userEmail, LocalDate startDate, LocalDate endDate) {
        Double total = expenseRepository.findTotalAmountByUser(userEmail, startDate, endDate);
        List<MonthlyTotalDTO> monthly = expenseRepository.findMonthlyTotalsByUser(userEmail, startDate, endDate).stream()
                .map(r -> new MonthlyTotalDTO((String) r[0], ((Number) r[1]).doubleValue()))
                .collect(Collectors.toList());

        List<TypeBreakdownDTO> types = expenseRepository.findTypeBreakdownByUser(userEmail, startDate, endDate).stream()
                .map(r -> new TypeBreakdownDTO(((String) r[0]), ((Number) r[1]).doubleValue(), ((Number) r[2]).longValue()))
                .collect(Collectors.toList());

        EmployeeSummaryDTO dto = new EmployeeSummaryDTO();
        dto.setUserEmail(userEmail);
        dto.setTotalAmount(total == null ? 0.0 : total);
        dto.setMonthlyTotals(monthly);
        dto.setTypeBreakdown(types);
        return dto;
    }

    public AdminSummaryDTO getAdminSummary(LocalDate startDate, LocalDate endDate) {
        Double total = expenseRepository.findTotalAmountAll(startDate, endDate);
        List<MonthlyTotalDTO> monthly = expenseRepository.findMonthlyTotalsAll(startDate, endDate).stream()
                .map(r -> new MonthlyTotalDTO((String) r[0], ((Number) r[1]).doubleValue()))
                .collect(Collectors.toList());

        List<TypeBreakdownDTO> types = expenseRepository.findTypeBreakdownAll(startDate, endDate).stream()
                .map(r -> new TypeBreakdownDTO(((String) r[0]), ((Number) r[1]).doubleValue(), ((Number) r[2]).longValue()))
                .collect(Collectors.toList());

        AdminSummaryDTO dto = new AdminSummaryDTO();
        dto.setTotalAmount(total == null ? 0.0 : total);
        dto.setMonthlyTotals(monthly);
        dto.setTypeBreakdown(types);
        return dto;
    }
}
