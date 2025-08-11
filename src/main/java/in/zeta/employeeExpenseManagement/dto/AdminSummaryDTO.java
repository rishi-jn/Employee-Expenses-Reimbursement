package in.zeta.employeeExpenseManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data @AllArgsConstructor @NoArgsConstructor
public class AdminSummaryDTO {
    private Double totalAmount;
    private List<MonthlyTotalDTO> monthlyTotals;
    private List<TypeBreakdownDTO> typeBreakdown;
    // optionally add other aggregated metrics
}
