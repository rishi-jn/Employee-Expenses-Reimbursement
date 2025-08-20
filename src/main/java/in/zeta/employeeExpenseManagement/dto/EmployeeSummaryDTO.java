package in.zeta.employeeExpenseManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Builder
public class EmployeeSummaryDTO {
    private String userEmail;
    private Double totalAmount;
    private List<MonthlyTotalDTO> monthlyTotals;
    private List<TypeBreakdownDTO> typeBreakdown;
}
