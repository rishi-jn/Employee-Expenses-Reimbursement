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
import in.zeta.employeeExpenseManagement.util.CommonObjectUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
    public void testGetAllClaims_success() {
        Expense expense1 = CommonObjectUtils.getDefualtExpense1();
        Expense expense2 = CommonObjectUtils.getDefualtExpense2();

        when(expenseRepository.findAll()).thenReturn(Arrays.asList(expense1, expense2));

        List<ClaimResponseDTO> result = adminClaimService.getAllClaims();

        assertEquals(2, result.size());
        assertEquals(expense1.getId(), result.get(0).getId());
        assertEquals(expense1.getExpenseType(), result.get(0).getExpenseType());
        assertEquals(expense2.getId(), result.get(1).getId());
        assertEquals(expense2.getExpenseType(), result.get(1).getExpenseType());
        verify(expenseRepository, times(1)).findAll();
    }

    @Test
    public void testGetClaimByIdAsList_Success() {
        Expense expense = CommonObjectUtils.getDefualtExpense1();

        when(expenseRepository.findById(expense.getId())).thenReturn(Optional.of(expense));

        ClaimResponseDTO result = adminClaimService.getClaimById(expense.getId());

        assertEquals(expense.getId(), result.getId());
        assertEquals(ExpenseType.TRAVEL, result.getExpenseType());
        verify(expenseRepository, times(1)).findById(expense.getId());
    }

    @Test
    public void testGetClaimByIdAsList_NotFound() {
        Long claimId = 999L;
        when(expenseRepository.findById(claimId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            adminClaimService.getClaimById(claimId);
        });
        verify(expenseRepository, times(1)).findById(claimId);
    }

    @Test
    public void testReviewClaim_Success() {
        User admin = CommonObjectUtils.getAdminUser();
        Expense expense = CommonObjectUtils.getDefualtExpense1();
        ClaimReviewRequest request = new ClaimReviewRequest();
        request.setStatus(ExpenseStatus.APPROVED);

        when(expenseRepository.findById(expense.getId())).thenReturn(Optional.of(expense));
        when(userRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));

        Map<String, String> result = adminClaimService.reviewClaim(expense.getId(), request, admin.getEmail());

        assertEquals("Status has been APPROVED", result.get("message"));
        assertEquals(ExpenseStatus.APPROVED, expense.getStatus());
        assertEquals(admin, expense.getReviewedBy());
        assertNotNull(expense.getReviewedAt());
        verify(expenseRepository, times(1)).findById(expense.getId());
        verify(userRepository, times(1)).findByEmail(admin.getEmail());
        verify(expenseRepository, times(1)).save(expense);
    }

    @Test
    public void testReviewClaim_ClaimNotFound() {
        Long claimId = 999L;
        String adminEmail = "admin@example.com";

        ClaimReviewRequest request = new ClaimReviewRequest();
        request.setStatus(ExpenseStatus.APPROVED);

        when(expenseRepository.findById(claimId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            adminClaimService.reviewClaim(claimId, request, adminEmail);
        });

        verify(expenseRepository, times(1)).findById(claimId);
        verify(userRepository, never()).findByEmail(anyString());
        verify(expenseRepository, never()).save(any(Expense.class));
    }

    @Test
    public void testReviewClaim_NotPendingStatus() {
        String adminEmail = "admin@example.com";

        Expense expense = CommonObjectUtils.getDefualtExpense2();// Already approved

        ClaimReviewRequest request = new ClaimReviewRequest();
        request.setStatus(ExpenseStatus.REJECTED);

        when(expenseRepository.findById(expense.getId())).thenReturn(Optional.of(expense));

        assertThrows(IllegalStateException.class, () -> {
            adminClaimService.reviewClaim(expense.getId(), request, adminEmail);
        });

        verify(expenseRepository, times(1)).findById(expense.getId());
        verify(userRepository, never()).findByEmail(anyString());
        verify(expenseRepository, never()).save(any(Expense.class));
    }

    @Test
    public void testReviewClaim_AdminNotFound() {
        String adminEmail = "admin@example.com";

        Expense expense = CommonObjectUtils.getDefualtExpense1();

        ClaimReviewRequest request = new ClaimReviewRequest();
        request.setStatus(ExpenseStatus.APPROVED);

        when(expenseRepository.findById(expense.getId())).thenReturn(Optional.of(expense));
        when(userRepository.findByEmail(adminEmail)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            adminClaimService.reviewClaim(expense.getId(), request, adminEmail);
        });
        verify(expenseRepository, times(1)).findById(expense.getId());
        verify(userRepository, times(1)).findByEmail(adminEmail);
        verify(expenseRepository, never()).save(any(Expense.class));
    }
}