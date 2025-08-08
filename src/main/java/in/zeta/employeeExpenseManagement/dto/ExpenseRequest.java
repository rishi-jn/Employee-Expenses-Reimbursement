package in.zeta.employeeExpenseManagement.dto;

import in.zeta.employeeExpenseManagement.enums.ExpenseType;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ExpenseRequest {
    private String description;
    private Double amount;
    private LocalDate date;
    private ExpenseType expenseType;
}