package in.zeta.employeeExpenseManagement.dto;

import in.zeta.employeeExpenseManagement.enums.Role;
import lombok.Data;

@Data
public class RegisterRequest {
    private String name;
    private String email;
    private String password;
    private Role role = Role.EMPLOYEE;
}

