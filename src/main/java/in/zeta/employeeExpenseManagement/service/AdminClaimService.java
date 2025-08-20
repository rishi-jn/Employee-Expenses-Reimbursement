package in.zeta.employeeExpenseManagement.service;

import in.zeta.employeeExpenseManagement.dto.ClaimResponseDTO;
import in.zeta.employeeExpenseManagement.dto.ClaimReviewRequest;
import in.zeta.employeeExpenseManagement.enums.ExpenseStatus;
import in.zeta.employeeExpenseManagement.exception.ResourceNotFoundException;
import in.zeta.employeeExpenseManagement.mapper.ClaimMapper;
import in.zeta.employeeExpenseManagement.model.Expense;
import in.zeta.employeeExpenseManagement.model.User;
import in.zeta.employeeExpenseManagement.respository.ExpenseRepository;
import in.zeta.employeeExpenseManagement.respository.UserRepository;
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
    private final ClaimMapper claimMapper;

    @Autowired
    public AdminClaimService(ExpenseRepository expenseRepository,
                             UserRepository userRepository,
                             ClaimMapper claimMapper) {
        this.expenseRepository = expenseRepository;
        this.userRepository = userRepository;
        this.claimMapper = claimMapper;
    }

    public List<ClaimResponseDTO> getAllClaims() {
        return expenseRepository.findAll().stream()
                .map(claimMapper::toClaimResponseDTO)
                .collect(Collectors.toList());
    }

    public ClaimResponseDTO getClaimById(Long claimId) {
        Expense expense = expenseRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found with id: " + claimId));
        return claimMapper.toClaimResponseDTO(expense);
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
