package in.zeta.employeeExpenseManagement.service;

import in.zeta.employeeExpenseManagement.dto.ExpensceResponseDto;
import in.zeta.employeeExpenseManagement.dto.ExpenseRequest;
import in.zeta.employeeExpenseManagement.dto.UserDTO;
import in.zeta.employeeExpenseManagement.enums.ExpenseStatus;
import in.zeta.employeeExpenseManagement.exception.ResourceNotFoundException;
import in.zeta.employeeExpenseManagement.model.Expense;
import in.zeta.employeeExpenseManagement.model.User;
import in.zeta.employeeExpenseManagement.respository.ExpenseRepository;
import in.zeta.employeeExpenseManagement.respository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;

    @Autowired
    public ExpenseService(ExpenseRepository expenseRepository, UserRepository userRepository) {
        this.expenseRepository = expenseRepository;
        this.userRepository = userRepository;
    }

    public List<ExpensceResponseDto> getUserExpenses(String userEmail) {
        log.info("Fetching expenses for user: {}", userEmail);
        List<Expense> expenses = expenseRepository.findByUserEmail(userEmail);

        return expenses.stream().map(this::convertToExpenseResponseDto).toList();
    }

    public ExpensceResponseDto getExpenseByIdAndUserEmail(Long id, String userEmail) {
        log.info("Fetching expense with id {} for user: {}", id, userEmail);
        Expense expense = expenseRepository.findByIdAndUserEmail(id, userEmail);
        if (expense == null) {
            throw new ResourceNotFoundException("Expense not found with id: " + id + " for user: " + userEmail);
        }

        return convertToExpenseResponseDto(expense);
    }

    @Transactional
    public ExpensceResponseDto addExpenseWithReceipt(ExpenseRequest request, String userEmail, String receiptUrl) {
        log.info("Adding expense with receipt for user: {}", userEmail);

        if (request.getAmount() == null || request.getAmount() <= 0) {
            throw new IllegalArgumentException("Expense amount must be greater than 0");
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        Expense expense = Expense.builder()
                .user(user)
                .expenseType(request.getExpenseType())
                .description(request.getDescription())
                .amount(request.getAmount())
                .date(request.getDate())
                .receiptPath(receiptUrl)
                .userEmail(user.getEmail())
                .status(ExpenseStatus.PENDING)
                .build();

        Expense savedExpense = expenseRepository.save(expense);

        return convertToExpenseResponseDto(savedExpense);
    }

    @Transactional
    public Expense updateStatus(Long id, ExpenseStatus status) {
        log.info("Updating status of expense id {} to {}", id, status);

        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + id));

        expense.setStatus(status);
        return expenseRepository.save(expense);
    }

    private ExpensceResponseDto convertToExpenseResponseDto(Expense expense) {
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
