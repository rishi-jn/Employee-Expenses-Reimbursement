package in.zeta.employeeExpenseManagement.service;

import in.zeta.employeeExpenseManagement.dto.ExpenseRequest;
import in.zeta.employeeExpenseManagement.enums.ExpenseType;
import in.zeta.employeeExpenseManagement.exception.ResourceNotFoundException;
import in.zeta.employeeExpenseManagement.mapper.ExpenseMapper;
import in.zeta.employeeExpenseManagement.model.User;
import in.zeta.employeeExpenseManagement.respository.ExpenseRepository;
import in.zeta.employeeExpenseManagement.respository.UserRepository;
import in.zeta.employeeExpenseManagement.util.CommonObjectUtils;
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
import java.util.Optional;

import static in.zeta.employeeExpenseManagement.util.CommonObjectUtils.DUMMY_EMAIL;
import static in.zeta.employeeExpenseManagement.util.CommonObjectUtils.RECEIPT_URL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
    public void testGetUserExpenses_success() {
        Expense expense1 = CommonObjectUtils.getDefualtExpense1();
        Expense expense2 = CommonObjectUtils.getDefualtExpense2();
        List<Expense> mockExpenses = List.of(expense1, expense2);

        when(expenseRepository.findByUserEmail(expense1.getUserEmail())).thenReturn(mockExpenses);

        List<ExpensceResponseDto> result = expenseService.getUserExpenses(expense1.getUserEmail());

        verify(expenseRepository).findByUserEmail(expense1.getUserEmail());

        assertEquals(2, result.size());
        ExpensceResponseDto dto1 = result.get(0);
        assertEquals(expense1.getId(), dto1.getId());
        assertEquals(expense1.getDescription(), dto1.getDescription());
        assertEquals(expense1.getUserEmail(), dto1.getUserEmail());
        assertEquals(expense1.getAmount(), dto1.getAmount());
        assertEquals(expense1.getStatus(), dto1.getStatus());

        ExpensceResponseDto dto2 = result.get(1);
        assertEquals(expense2.getId(), dto2.getId());
        assertEquals(expense2.getDescription(), dto2.getDescription());
        assertEquals(expense2.getAmount(), dto2.getAmount());
        assertEquals(expense2.getStatus(), dto2.getStatus());
    }

    @Test
    public void testGetExpenseByIdAndUserEmail() {
        Expense expense = CommonObjectUtils.getDefualtExpense1();

        when(expenseRepository.findByIdAndUserEmail(expense.getId(), expense.getUserEmail())).thenReturn(expense);
        ExpensceResponseDto result = expenseService.getExpenseByIdAndUserEmail(expense.getId(), expense.getUserEmail());

        verify(expenseRepository).findByIdAndUserEmail(expense.getId(), expense.getUserEmail());
        assertEquals(expense.getId(), result.getId());
        assertEquals(expense.getDescription(), result.getDescription());
        assertEquals(expense.getUserEmail(), result.getUserEmail());
        assertEquals(expense.getAmount(), result.getAmount());
        assertEquals(expense.getStatus(), result.getStatus());
    }

    @Test
    public void testGetExpenseByIdAndUserEmail_NotFound() {
        Long expenseId = 999L;
        String userEmail = "test@example.com";

        when(expenseRepository.findByIdAndUserEmail(expenseId, userEmail)).thenReturn(null);

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> expenseService.getExpenseByIdAndUserEmail(expenseId, userEmail)
        );

        assertEquals("Expense not found with id: " + expenseId + " for user: " + userEmail, exception.getMessage());
        verify(expenseRepository).findByIdAndUserEmail(expenseId, userEmail);
    }

    @Test
    public void testAddExpenseWithReceipt() {
        String receiptUrl = "https://storage.example.com/receipts/test123.jpg";
        ExpenseRequest request = CommonObjectUtils.getDefaultExpenseRequest();
        User mockUser = CommonObjectUtils.getDefaultUser();

        Expense savedExpense = CommonObjectUtils.getDefualtExpense1();
        savedExpense.setReceiptPath(receiptUrl);

        when(userRepository.findByEmail(mockUser.getEmail())).thenReturn(java.util.Optional.of(mockUser));
        when(expenseRepository.save(org.mockito.ArgumentMatchers.any(Expense.class))).thenReturn(savedExpense);

        ExpensceResponseDto result = expenseService.addExpenseWithReceipt(request, mockUser.getEmail(), receiptUrl);

        verify(userRepository).findByEmail(mockUser.getEmail());
        verify(expenseRepository).save(org.mockito.ArgumentMatchers.any(Expense.class));

        assertEquals(savedExpense.getId(), result.getId());
        assertEquals(savedExpense.getDescription(), result.getDescription());
        assertEquals(savedExpense.getAmount(), result.getAmount());
        assertEquals(receiptUrl, result.getReceiptPath());
        assertEquals(savedExpense.getExpenseType(), result.getExpenseType());
        assertEquals(savedExpense.getStatus(), result.getStatus());
    }

    @Test
    public void testAddExpenseWithReceipt_InvalidAmount() {
        String userEmail = "test@example.com";
        String receiptUrl = "https://storage.example.com/receipts/test123.jpg";

        ExpenseRequest request = CommonObjectUtils.getDefaultExpenseRequest();
        request.setAmount(0.0);

        IllegalArgumentException exception =assertThrows(
                IllegalArgumentException.class,
                () -> expenseService.addExpenseWithReceipt(request, userEmail, receiptUrl)
        );

        assertEquals("Expense amount must be greater than 0", exception.getMessage());
    }

    @Test
    public void testAddExpenseWithReceipt_UserNotFound() {
        ExpenseRequest request = CommonObjectUtils.getDefaultExpenseRequest();

        when(userRepository.findByEmail(DUMMY_EMAIL)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> expenseService.addExpenseWithReceipt(request, DUMMY_EMAIL, RECEIPT_URL)
        );

        assertEquals("User not found with email: " + DUMMY_EMAIL, exception.getMessage());
        verify(userRepository).findByEmail(DUMMY_EMAIL);
    }

    @Test
    public void testUpdateStatus() {
        Expense expense = CommonObjectUtils.getDefualtExpense1();
        Expense updatedExpense = CommonObjectUtils.getDefualtExpense2();

        when(expenseRepository.findById(expense.getId())).thenReturn(Optional.of(expense));
        when(expenseRepository.save(org.mockito.ArgumentMatchers.any(Expense.class))).thenReturn(updatedExpense);

        Expense result = expenseService.updateStatus(expense.getId(), updatedExpense.getStatus());

        verify(expenseRepository).findById(expense.getId());
        verify(expenseRepository).save(expense);
        assertEquals(updatedExpense.getId(), result.getId());
        assertEquals(updatedExpense.getStatus(), result.getStatus());
    }

    @Test
    public void testUpdateStatus_NotFound() {
        Long expenseId = 999L;
        ExpenseStatus newStatus = ExpenseStatus.REJECTED;

        when(expenseRepository.findById(expenseId)).thenReturn(java.util.Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> expenseService.updateStatus(expenseId, newStatus)
        );

        assertEquals("Expense not found with id: " + expenseId, exception.getMessage());
        verify(expenseRepository).findById(expenseId);
    }
}
