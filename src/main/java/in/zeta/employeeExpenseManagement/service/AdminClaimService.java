package in.zeta.employeeExpenseManagement.service;

import in.zeta.employeeExpenseManagement.dto.ClaimResponseDTO;
import in.zeta.employeeExpenseManagement.dto.ClaimReviewRequest;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminClaimService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;

    @Autowired
    public AdminClaimService(ExpenseRepository expenseRepository, UserRepository userRepository) {
        this.expenseRepository = expenseRepository;
        this.userRepository = userRepository;
    }

    public List<ClaimResponseDTO> getAllClaims() {
        return expenseRepository.findAll().stream()
                .map(this::mapToExpenseResponseDto)
                .collect(Collectors.toList());
    }

    private ClaimResponseDTO mapToExpenseResponseDto(Expense expense) {
        ClaimResponseDTO dto = new ClaimResponseDTO();
        dto.setId(expense.getId());
        dto.setUser(mapToUserResponseDto(expense.getUser()));
        dto.setExpenseType(expense.getExpenseType());
        dto.setReceiptPath(expense.getReceiptPath());
        dto.setDescription(expense.getDescription());
        dto.setAmount(expense.getAmount());
        dto.setDate(expense.getDate());
        dto.setUserEmail(expense.getUserEmail());
        dto.setStatus(expense.getStatus().toString());
        dto.setReviewedBy(expense.getReviewedBy() != null ? mapToUserResponseDto(expense.getReviewedBy()) : null);
        dto.setReviewedAt(expense.getReviewedAt());
        return dto;
    }

    private UserDTO mapToUserResponseDto(User user) {
        if(user == null)
            return null;
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setEmployeeId(user.getEmployeeId());
        dto.setRole(user.getRole());
        return dto;
    }

    public List<ClaimResponseDTO> getClaimByIdAsList(Long claimId) {
        Expense expense = expenseRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found with id: " + claimId));
        return List.of(mapToExpenseResponseDto(expense));
    }


    public Map<String, String> reviewClaim(Long claimId, ClaimReviewRequest request, String adminEmail) {
        Expense expense = expenseRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found"));

        if (expense.getStatus() != ExpenseStatus.PENDING) {
            throw new IllegalStateException("Only PENDING claims can be reviewed");
        }

        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found"));

        expense.setStatus(request.getStatus());
        expense.setReviewedBy(admin);
        expense.setReviewedAt(LocalDateTime.now());

        expenseRepository.save(expense);

        return Map.of("message", "Status has been " + request.getStatus().name());
    }

    
}
