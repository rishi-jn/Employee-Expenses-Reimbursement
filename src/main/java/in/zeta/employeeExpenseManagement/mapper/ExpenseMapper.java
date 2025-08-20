package in.zeta.employeeExpenseManagement.mapper;

import in.zeta.employeeExpenseManagement.dto.ExpensceResponseDto;
import in.zeta.employeeExpenseManagement.model.Expense;
import org.springframework.stereotype.Component;

@Component
public class ExpenseMapper {

    public ExpensceResponseDto toDto(Expense expense) {
        return ExpensceResponseDto.builder()
                .id(expense.getId())
                .description(expense.getDescription())
                .userEmail(expense.getUserEmail())
                .amount(expense.getAmount())
                .date(expense.getDate())
                .expenseType(expense.getExpenseType())
                .receiptPath(expense.getReceiptPath())
                .status(expense.getStatus())
                .build();
    }
}

