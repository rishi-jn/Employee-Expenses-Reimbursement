package in.zeta.employeeExpenseManagement.service;

import in.zeta.employeeExpenseManagement.dto.ExpenseRequest;
import in.zeta.employeeExpenseManagement.enums.ExpenseStatus;
import in.zeta.employeeExpenseManagement.model.Expense;
import in.zeta.employeeExpenseManagement.model.User;
import in.zeta.employeeExpenseManagement.respository.ExpenseRepository;
import in.zeta.employeeExpenseManagement.respository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;

    public Expense addExpense(ExpenseRequest request, String userEmail) {
        Expense expense = Expense.builder()
                .description(request.getDescription())
                .amount(request.getAmount())
                .date(request.getDate())
                .userEmail(userEmail)
                .status(ExpenseStatus.PENDING)
                .build();

        return expenseRepository.save(expense);
    }

    public List<Expense> getUserExpenses(String userEmail) {
        return expenseRepository.findByUserEmail(userEmail);
    }

    public Expense addExpenseWithReceipt(ExpenseRequest request, String userEmail, String receiptUrl) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Expense expense = new Expense();
        expense.setUser(user);
        expense.setDescription(request.getDescription());
        expense.setAmount(request.getAmount());
        expense.setDate(request.getDate());
        expense.setReceiptPath(receiptUrl);
        expense.setUserEmail(user.getEmail());
        expense.setStatus(ExpenseStatus.PENDING);
        return expenseRepository.save(expense);
    }

    public Expense updateStatus(Long id, ExpenseStatus status) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
        expense.setStatus(status);
        return expenseRepository.save(expense);
    }


}
