package in.zeta.employeeExpenseManagement.dto;

import in.zeta.employeeExpenseManagement.enums.ExpenseType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Setter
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
    private UserDTO reviewedBy;
    private LocalDateTime reviewedAt;
}
