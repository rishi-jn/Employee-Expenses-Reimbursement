package in.zeta.employeeExpenseManagement.dto;

import in.zeta.employeeExpenseManagement.enums.ExpenseStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClaimReviewRequest {
    private ExpenseStatus status;
    private String adminComment;
}

