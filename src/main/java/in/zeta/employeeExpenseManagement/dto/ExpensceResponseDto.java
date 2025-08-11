package in.zeta.employeeExpenseManagement.dto;

import in.zeta.employeeExpenseManagement.enums.ExpenseStatus;
import in.zeta.employeeExpenseManagement.enums.ExpenseType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class ExpensceResponseDto {

    private Long id;
    private UserDTO userDTO;
    private String description;
    private Double amount;
    private LocalDate date;
    private ExpenseType expenseType;
    private String receiptPath;
    private String userEmail;
    private ExpenseStatus status;
}
