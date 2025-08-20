package in.zeta.employeeExpenseManagement.service;

import in.zeta.employeeExpenseManagement.dto.ExpenseRequest;
import in.zeta.employeeExpenseManagement.enums.ExpenseType;
import in.zeta.employeeExpenseManagement.exception.ResourceNotFoundException;
import in.zeta.employeeExpenseManagement.mapper.ExpenseMapper;
import in.zeta.employeeExpenseManagement.model.User;
import in.zeta.employeeExpenseManagement.respository.ExpenseRepository;
import in.zeta.employeeExpenseManagement.respository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import in.zeta.employeeExpenseManagement.dto.ExpensceResponseDto;
import in.zeta.employeeExpenseManagement.enums.ExpenseStatus;
import in.zeta.employeeExpenseManagement.model.Expense;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
public class ExpenseServiceTest {
    @Mock
    private  ExpenseRepository expenseRepository;
    @Mock
    private  UserRepository userRepository;
    private ExpenseMapper expenseMapper;

    private ExpenseService expenseService;

    @BeforeEach
    public void setUp() {
        expenseMapper = new ExpenseMapper();
        expenseService = new ExpenseService(expenseRepository, userRepository,expenseMapper);
    }

    @Test
    public void testGetUserExpenses() {
        String userEmail = "test@example.com";
        Expense expense1 = Expense.builder()
                .id(1L)
                .description("Test Expense 1")
                .userEmail(userEmail)
                .amount(100.0)
                .date(LocalDate.now())
                .expenseType(ExpenseType.ENTERTAINMENT)
                .status(ExpenseStatus.PENDING)
                .build();
        Expense expense2 = Expense.builder()
                .id(2L)
                .description("Test Expense 2")
                .userEmail(userEmail)
                .amount(200.0)
                .date(LocalDate.now())
                .expenseType(ExpenseType.MEALS)
                .status(ExpenseStatus.APPROVED)
                .build();

        List<Expense> mockExpenses = List.of(expense1, expense2);

        when(expenseRepository.findByUserEmail(userEmail)).thenReturn(mockExpenses);

        List<ExpensceResponseDto> result = expenseService.getUserExpenses(userEmail);

        verify(expenseRepository).findByUserEmail(userEmail);
        assertEquals(2, result.size());

        ExpensceResponseDto dto1 = result.get(0);
        assertEquals(1L, dto1.getId());
        assertEquals("Test Expense 1", dto1.getDescription());
        assertEquals(userEmail, dto1.getUserEmail());
        assertEquals(100.0, dto1.getAmount());
        assertEquals(ExpenseStatus.PENDING, dto1.getStatus());

        ExpensceResponseDto dto2 = result.get(1);
        assertEquals(2L, dto2.getId());
        assertEquals("Test Expense 2", dto2.getDescription());
        assertEquals(200.0, dto2.getAmount());
        assertEquals(ExpenseStatus.APPROVED, dto2.getStatus());
    }

    @Test
    public void testGetExpenseByIdAndUserEmail() {
        Long expenseId = 1L;
        String userEmail = "test@example.com";
        Expense expense = Expense.builder()
                .id(expenseId)
                .description("Test Expense")
                .userEmail(userEmail)
                .amount(100.0)
                .date(LocalDate.now())
                .expenseType(ExpenseType.ENTERTAINMENT)
                .status(ExpenseStatus.PENDING)
                .build();

        when(expenseRepository.findByIdAndUserEmail(expenseId, userEmail)).thenReturn(expense);
        ExpensceResponseDto result = expenseService.getExpenseByIdAndUserEmail(expenseId, userEmail);

        verify(expenseRepository).findByIdAndUserEmail(expenseId, userEmail);
        assertEquals(expenseId, result.getId());
        assertEquals("Test Expense", result.getDescription());
        assertEquals(userEmail, result.getUserEmail());
        assertEquals(100.0, result.getAmount());
        assertEquals(ExpenseStatus.PENDING, result.getStatus());
    }

    @Test
    public void testGetExpenseByIdAndUserEmail_NotFound() {
        Long expenseId = 999L;
        String userEmail = "test@example.com";

        when(expenseRepository.findByIdAndUserEmail(expenseId, userEmail)).thenReturn(null);

        ResourceNotFoundException exception = org.junit.jupiter.api.Assertions.assertThrows(
                ResourceNotFoundException.class,
                () -> expenseService.getExpenseByIdAndUserEmail(expenseId, userEmail)
        );

        assertEquals("Expense not found with id: " + expenseId + " for user: " + userEmail, exception.getMessage());
        verify(expenseRepository).findByIdAndUserEmail(expenseId, userEmail);
    }

    @Test
    public void testAddExpenseWithReceipt() {
        String userEmail = "test@example.com";
        String receiptUrl = "https://storage.example.com/receipts/test123.jpg";

        ExpenseRequest request = new ExpenseRequest();
        request.setDescription("Business Lunch");
        request.setAmount(75.50);
        request.setDate(LocalDate.now());
        request.setExpenseType(ExpenseType.MEALS);

        User mockUser = new User();
        mockUser.setEmail(userEmail);

        Expense savedExpense = Expense.builder()
                .id(1L)
                .user(mockUser)
                .description(request.getDescription())
                .amount(request.getAmount())
                .date(request.getDate())
                .expenseType(request.getExpenseType())
                .receiptPath(receiptUrl)
                .userEmail(userEmail)
                .status(ExpenseStatus.PENDING)
                .build();

        when(userRepository.findByEmail(userEmail)).thenReturn(java.util.Optional.of(mockUser));
        when(expenseRepository.save(org.mockito.ArgumentMatchers.any(Expense.class))).thenReturn(savedExpense);

        ExpensceResponseDto result = expenseService.addExpenseWithReceipt(request, userEmail, receiptUrl);

        verify(userRepository).findByEmail(userEmail);
        verify(expenseRepository).save(org.mockito.ArgumentMatchers.any(Expense.class));

        assertEquals(1L, result.getId());
        assertEquals("Business Lunch", result.getDescription());
        assertEquals(userEmail, result.getUserEmail());
        assertEquals(75.50, result.getAmount());
        assertEquals(receiptUrl, result.getReceiptPath());
        assertEquals(ExpenseType.MEALS, result.getExpenseType());
        assertEquals(ExpenseStatus.PENDING, result.getStatus());
    }

    @Test
    public void testAddExpenseWithReceipt_InvalidAmount() {
        String userEmail = "test@example.com";
        String receiptUrl = "https://storage.example.com/receipts/test123.jpg";

        ExpenseRequest request = new ExpenseRequest();
        request.setDescription("Business Lunch");
        request.setAmount(0.0); // Invalid amount
        request.setDate(LocalDate.now());
        request.setExpenseType(ExpenseType.MEALS);

        IllegalArgumentException exception = org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> expenseService.addExpenseWithReceipt(request, userEmail, receiptUrl)
        );

        assertEquals("Expense amount must be greater than 0", exception.getMessage());
    }

    @Test
    public void testAddExpenseWithReceipt_UserNotFound() {
        String userEmail = "nonexistent@example.com";
        String receiptUrl = "https://storage.example.com/receipts/test123.jpg";

        ExpenseRequest request = new ExpenseRequest();
        request.setDescription("Business Lunch");
        request.setAmount(75.50);
        request.setDate(LocalDate.now());
        request.setExpenseType(ExpenseType.MEALS);

        when(userRepository.findByEmail(userEmail)).thenReturn(java.util.Optional.empty());

        ResourceNotFoundException exception = org.junit.jupiter.api.Assertions.assertThrows(
                ResourceNotFoundException.class,
                () -> expenseService.addExpenseWithReceipt(request, userEmail, receiptUrl)
        );

        assertEquals("User not found with email: " + userEmail, exception.getMessage());
        verify(userRepository).findByEmail(userEmail);
    }

    @Test
    public void testUpdateStatus() {
        Long expenseId = 1L;
        ExpenseStatus newStatus = ExpenseStatus.APPROVED;

        Expense expense = Expense.builder()
                .id(expenseId)
                .description("Test Expense")
                .userEmail("test@example.com")
                .amount(100.0)
                .date(LocalDate.now())
                .expenseType(ExpenseType.ENTERTAINMENT)
                .status(ExpenseStatus.PENDING)
                .build();

        Expense updatedExpense = Expense.builder()
                .id(expenseId)
                .description("Test Expense")
                .userEmail("test@example.com")
                .amount(100.0)
                .date(expense.getDate())
                .expenseType(ExpenseType.ENTERTAINMENT)
                .status(newStatus)
                .build();

        when(expenseRepository.findById(expenseId)).thenReturn(java.util.Optional.of(expense));
        when(expenseRepository.save(org.mockito.ArgumentMatchers.any(Expense.class))).thenReturn(updatedExpense);

        Expense result = expenseService.updateStatus(expenseId, newStatus);

        verify(expenseRepository).findById(expenseId);
        verify(expenseRepository).save(expense);
        assertEquals(expenseId, result.getId());
        assertEquals(newStatus, result.getStatus());
    }

    @Test
    public void testUpdateStatus_NotFound() {
        Long expenseId = 999L;
        ExpenseStatus newStatus = ExpenseStatus.REJECTED;

        when(expenseRepository.findById(expenseId)).thenReturn(java.util.Optional.empty());

        ResourceNotFoundException exception = org.junit.jupiter.api.Assertions.assertThrows(
                ResourceNotFoundException.class,
                () -> expenseService.updateStatus(expenseId, newStatus)
        );

        assertEquals("Expense not found with id: " + expenseId, exception.getMessage());
        verify(expenseRepository).findById(expenseId);
    }
}
