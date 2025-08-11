package in.zeta.employeeExpenseManagement.dto;

import in.zeta.employeeExpenseManagement.enums.ExpenseType;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
@Data
public class ClaimResponseDTO {

    private Long id;
    private UserDTO user;
    private ExpenseType expenseType;
    private String receiptPath;
    private String description;
    private Double amount;
    private LocalDate date;
    private String userEmail;
    private String status;
    private String adminComment;
    private UserDTO reviewedBy;
    private LocalDateTime reviewedAt;
}
