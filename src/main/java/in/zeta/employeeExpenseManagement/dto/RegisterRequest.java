package in.zeta.employeeExpenseManagement.dto;

import in.zeta.employeeExpenseManagement.enums.Role;
import lombok.Data;

@Data
public class RegisterRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String employeeId;
    private Role role = Role.EMPLOYEE;
}

