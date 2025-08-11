package in.zeta.employeeExpenseManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor
public class MonthlyTotalDTO {
    // format "YYYY-MM"
    private String month;
    private Double total;
}
