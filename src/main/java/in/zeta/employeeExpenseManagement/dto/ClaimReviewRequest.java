package in.zeta.employeeExpenseManagement.dto;

import in.zeta.employeeExpenseManagement.enums.ExpenseStatus;
import lombok.Data;

@Data
public class ClaimReviewRequest {
    private ExpenseStatus status;
    private String adminComment;
}

