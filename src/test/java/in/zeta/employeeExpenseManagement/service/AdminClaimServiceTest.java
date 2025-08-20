package in.zeta.employeeExpenseManagement.service;

import in.zeta.employeeExpenseManagement.dto.ClaimResponseDTO;
import in.zeta.employeeExpenseManagement.dto.ClaimReviewRequest;
import in.zeta.employeeExpenseManagement.enums.ExpenseStatus;
import in.zeta.employeeExpenseManagement.enums.ExpenseType;
import in.zeta.employeeExpenseManagement.exception.ResourceNotFoundException;
import in.zeta.employeeExpenseManagement.mapper.ClaimMapper;
import in.zeta.employeeExpenseManagement.mapper.UserMapper;
import in.zeta.employeeExpenseManagement.model.Expense;
import in.zeta.employeeExpenseManagement.model.User;
import in.zeta.employeeExpenseManagement.respository.ExpenseRepository;
import in.zeta.employeeExpenseManagement.respository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
public class AdminClaimServiceTest {
    @Mock
    private ExpenseRepository expenseRepository;
    @Mock
    private UserRepository userRepository;
    private  ClaimMapper claimMapper;
    private AdminClaimService adminClaimService;

    @BeforeEach
    public void setUp() {
        claimMapper = new ClaimMapper(new UserMapper());
        adminClaimService = new AdminClaimService(expenseRepository, userRepository,claimMapper);
    }

    @Test
    public void testGetAllClaims() {
        // Arrange
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setEmail("john.doe@example.com");

        Expense expense1 = new Expense();
        expense1.setId(1L);
        expense1.setUser(user);
        expense1.setExpenseType(ExpenseType.TRAVEL);
        expense1.setAmount(100.00);
        expense1.setStatus(ExpenseStatus.PENDING);
        expense1.setDate(LocalDate.now());

        Expense expense2 = new Expense();
        expense2.setId(2L);
        expense2.setUser(user);
        expense2.setExpenseType(ExpenseType.MEALS);
        expense2.setAmount(50.00);
        expense2.setStatus(ExpenseStatus.APPROVED);
        expense2.setDate(LocalDate.now());

        when(expenseRepository.findAll()).thenReturn(Arrays.asList(expense1, expense2));

        // Act
        List<ClaimResponseDTO> result = adminClaimService.getAllClaims();

        // Assert
        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals(ExpenseType.TRAVEL, result.get(0).getExpenseType());
        assertEquals(2L, result.get(1).getId());
        assertEquals(ExpenseType.MEALS, result.get(1).getExpenseType());
        verify(expenseRepository, times(1)).findAll();
    }

    @Test
    public void testGetClaimByIdAsList_Success() {
        // Arrange
        Long claimId = 1L;
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setFirstName("John");
        user.setLastName("Doe");

        Expense expense = new Expense();
        expense.setId(claimId);
        expense.setUser(user);
        expense.setExpenseType(ExpenseType.TRAVEL);
        expense.setAmount(100.00);
        expense.setStatus(ExpenseStatus.PENDING);

        when(expenseRepository.findById(claimId)).thenReturn(Optional.of(expense));

        // Act
        ClaimResponseDTO result = adminClaimService.getClaimById(claimId);

        // Assert
        assertEquals(claimId, result.getId());
        assertEquals(ExpenseType.TRAVEL, result.getExpenseType());
        verify(expenseRepository, times(1)).findById(claimId);
    }

    @Test
    public void testGetClaimByIdAsList_NotFound() {
        // Arrange
        Long claimId = 999L;
        when(expenseRepository.findById(claimId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            adminClaimService.getClaimById(claimId);
        });
        verify(expenseRepository, times(1)).findById(claimId);
    }

    @Test
    public void testReviewClaim_Success() {
        // Arrange
        Long claimId = 1L;
        String adminEmail = "admin@example.com";

        User admin = new User();
        admin.setId(UUID.randomUUID());
        admin.setEmail(adminEmail);

        Expense expense = new Expense();
        expense.setId(claimId);
        expense.setStatus(ExpenseStatus.PENDING);

        ClaimReviewRequest request = new ClaimReviewRequest();
        request.setStatus(ExpenseStatus.APPROVED);

        when(expenseRepository.findById(claimId)).thenReturn(Optional.of(expense));
        when(userRepository.findByEmail(adminEmail)).thenReturn(Optional.of(admin));

        // Act
        Map<String, String> result = adminClaimService.reviewClaim(claimId, request, adminEmail);

        // Assert
        assertEquals("Status has been APPROVED", result.get("message"));
        assertEquals(ExpenseStatus.APPROVED, expense.getStatus());
        assertEquals(admin, expense.getReviewedBy());
        assertNotNull(expense.getReviewedAt());
        verify(expenseRepository, times(1)).findById(claimId);
        verify(userRepository, times(1)).findByEmail(adminEmail);
        verify(expenseRepository, times(1)).save(expense);
    }

    @Test
    public void testReviewClaim_ClaimNotFound() {
        // Arrange
        Long claimId = 999L;
        String adminEmail = "admin@example.com";

        ClaimReviewRequest request = new ClaimReviewRequest();
        request.setStatus(ExpenseStatus.APPROVED);

        when(expenseRepository.findById(claimId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            adminClaimService.reviewClaim(claimId, request, adminEmail);
        });
        verify(expenseRepository, times(1)).findById(claimId);
        verify(userRepository, never()).findByEmail(anyString());
        verify(expenseRepository, never()).save(any(Expense.class));
    }

    @Test
    public void testReviewClaim_NotPendingStatus() {
        // Arrange
        Long claimId = 1L;
        String adminEmail = "admin@example.com";

        Expense expense = new Expense();
        expense.setId(claimId);
        expense.setStatus(ExpenseStatus.APPROVED); // Already approved

        ClaimReviewRequest request = new ClaimReviewRequest();
        request.setStatus(ExpenseStatus.REJECTED);

        when(expenseRepository.findById(claimId)).thenReturn(Optional.of(expense));

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> {
            adminClaimService.reviewClaim(claimId, request, adminEmail);
        });
        verify(expenseRepository, times(1)).findById(claimId);
        verify(userRepository, never()).findByEmail(anyString());
        verify(expenseRepository, never()).save(any(Expense.class));
    }

    @Test
    public void testReviewClaim_AdminNotFound() {
        // Arrange
        Long claimId = 1L;
        String adminEmail = "admin@example.com";

        Expense expense = new Expense();
        expense.setId(claimId);
        expense.setStatus(ExpenseStatus.PENDING);

        ClaimReviewRequest request = new ClaimReviewRequest();
        request.setStatus(ExpenseStatus.APPROVED);

        when(expenseRepository.findById(claimId)).thenReturn(Optional.of(expense));
        when(userRepository.findByEmail(adminEmail)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            adminClaimService.reviewClaim(claimId, request, adminEmail);
        });
        verify(expenseRepository, times(1)).findById(claimId);
        verify(userRepository, times(1)).findByEmail(adminEmail);
        verify(expenseRepository, never()).save(any(Expense.class));
    }
}