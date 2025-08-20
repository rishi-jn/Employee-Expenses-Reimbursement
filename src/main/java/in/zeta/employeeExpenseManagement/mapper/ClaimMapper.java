package in.zeta.employeeExpenseManagement.mapper;

import in.zeta.employeeExpenseManagement.dto.ClaimResponseDTO;
import in.zeta.employeeExpenseManagement.model.Expense;
import org.springframework.stereotype.Component;

@Component
public class ClaimMapper {
    private final UserMapper userMapper;

    public ClaimMapper(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public ClaimResponseDTO toClaimResponseDTO(Expense expense) {
        ClaimResponseDTO dto = new ClaimResponseDTO();
        dto.setId(expense.getId());
        dto.setUser(userMapper.toUserDTO(expense.getUser()));
        dto.setExpenseType(expense.getExpenseType());
        dto.setReceiptPath(expense.getReceiptPath());
        dto.setDescription(expense.getDescription());
        dto.setAmount(expense.getAmount());
        dto.setDate(expense.getDate());
        dto.setUserEmail(expense.getUserEmail());
        dto.setStatus(expense.getStatus().toString());
        dto.setReviewedBy(expense.getReviewedBy() != null
                ? userMapper.toUserDTO(expense.getReviewedBy())
                : null);
        dto.setReviewedAt(expense.getReviewedAt());
        return dto;
    }
}
