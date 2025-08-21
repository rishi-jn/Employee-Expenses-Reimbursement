package in.zeta.employeeExpenseManagement.dto;

import in.zeta.employeeExpenseManagement.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentResponseDTO {
    private Long id;
    private String text;
    private String userEmail;
    private String userName;
    private Role role;
    private Date createdAt;
}
