package in.zeta.employeeExpenseManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data @AllArgsConstructor @NoArgsConstructor
public class EmployeeSummaryDTO {
    private String userEmail;
    private Double totalAmount;             // total in the given range
    private List<MonthlyTotalDTO> monthlyTotals;
    private List<TypeBreakdownDTO> typeBreakdown;
}
