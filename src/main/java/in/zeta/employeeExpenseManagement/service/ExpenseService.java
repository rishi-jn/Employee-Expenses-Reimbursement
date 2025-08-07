package in.zeta.employeeExpenseManagement.service;

import in.zeta.employeeExpenseManagement.dto.ExpenseRequest;
import in.zeta.employeeExpenseManagement.enums.ExpenseStatus;
import in.zeta.employeeExpenseManagement.exception.ResourceNotFoundException;
import in.zeta.employeeExpenseManagement.model.Expense;
import in.zeta.employeeExpenseManagement.model.User;
import in.zeta.employeeExpenseManagement.respository.ExpenseRepository;
import in.zeta.employeeExpenseManagement.respository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;

    @Transactional
    public Expense addExpense(ExpenseRequest request, String userEmail) {
        log.info("Adding expense for user: {}", userEmail);

        if (request.getAmount() == null || request.getAmount() <= 0) {
            throw new IllegalArgumentException("Expense amount must be greater than 0");
        }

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
        log.info("Fetching expenses for user: {}", userEmail);
        return expenseRepository.findByUserEmail(userEmail);
    }

    @Transactional
    public Expense addExpenseWithReceipt(ExpenseRequest request, String userEmail, String receiptUrl) {
        log.info("Adding expense with receipt for user: {}", userEmail);

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        Expense expense = Expense.builder()
                .user(user)
                .description(request.getDescription())
                .amount(request.getAmount())
                .date(request.getDate())
                .receiptPath(receiptUrl)
                .userEmail(user.getEmail())
                .status(ExpenseStatus.PENDING)
                .build();

        return expenseRepository.save(expense);
    }

    @Transactional
    public Expense updateStatus(Long id, ExpenseStatus status) {
        log.info("Updating status of expense id {} to {}", id, status);

        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + id));

        expense.setStatus(status);
        return expenseRepository.save(expense);
    }
}
