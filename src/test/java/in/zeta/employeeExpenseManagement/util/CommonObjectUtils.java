package in.zeta.employeeExpenseManagement.util;

import in.zeta.employeeExpenseManagement.dto.AdminSummaryDTO;
import in.zeta.employeeExpenseManagement.dto.ClaimResponseDTO;
import in.zeta.employeeExpenseManagement.dto.CommentResponseDTO;
import in.zeta.employeeExpenseManagement.dto.EmployeeSummaryDTO;
import in.zeta.employeeExpenseManagement.dto.ExpensceResponseDto;
import in.zeta.employeeExpenseManagement.dto.ExpenseRequest;
import in.zeta.employeeExpenseManagement.dto.LoginRequest;
import in.zeta.employeeExpenseManagement.dto.MonthlyTotalDTO;
import in.zeta.employeeExpenseManagement.dto.RegisterRequest;
import in.zeta.employeeExpenseManagement.dto.TypeBreakdownDTO;
import in.zeta.employeeExpenseManagement.dto.UserDTO;
import in.zeta.employeeExpenseManagement.enums.ExpenseStatus;
import in.zeta.employeeExpenseManagement.enums.ExpenseType;
import in.zeta.employeeExpenseManagement.enums.Role;
import in.zeta.employeeExpenseManagement.model.Comment;
import in.zeta.employeeExpenseManagement.model.Expense;
import in.zeta.employeeExpenseManagement.model.User;
import in.zeta.employeeExpenseManagement.projection.MonthlyTotalView;
import in.zeta.employeeExpenseManagement.projection.TypeBreakdownView;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class CommonObjectUtils {
    public static final LocalDate START_DATE = LocalDate.of(2023, 1, 1);
    public static final LocalDate END_DATE = LocalDate.of(2023, 12, 31);
    public static final String DUMMY_EMAIL = "dummy@gmail.com";
    public static final String EXPENSE_TYPE = "TRAVEL";
    public static final UUID uuid = UUID.randomUUID();
    public static final String RECEIPT_URL = "https://storage.example.com/receipts/test123.jpg";
    public static final String JWT_TOKEN = "fake.jwt.token";


    public static List<MonthlyTotalView> getMonthlyTotalViews() {
        return Arrays.asList(
                new MonthlyTotalView() {
                    @Override
                    public String getMonth() {
                        return "2023-01";
                    }

                    @Override
                    public Double getTotal() {
                        return 100.0;
                    }
                },
                new MonthlyTotalView() {
                    @Override
                    public String getMonth() {
                        return "2023-02";
                    }

                    @Override
                    public Double getTotal() {
                        return 200.0;
                    }
                }
        );
    }

    public static List<MonthlyTotalDTO> getMonthlyTotalDTOs() {
        return Arrays.asList(
                new MonthlyTotalDTO("2023-01", 500.0),
                new MonthlyTotalDTO("2023-02", 1000.0)
        );
    }

    public static  List<TypeBreakdownView> getTypeBreakdownViews() {
        return Arrays.asList(new TypeBreakdownView() {
            @Override
            public String getType() {
                return "FOOD";
            }

            @Override
            public Double getTotal() {
                return 700.0;
            }

            @Override
            public Long getCnt() {
                return 1L;
            }
        },
        new TypeBreakdownView() {
            @Override
            public String getType() {
                return "TRAVEL";
            }

            @Override
            public Double getTotal() {
                return 800.0;
            }

            @Override
            public Long getCnt() {
                return 1L;
            }
        }
        );
    }

    public static List<TypeBreakdownDTO> getTypeBreakdownDTOs() {
        return Arrays.asList(
                new TypeBreakdownDTO("FOOD", 700.0, 1L),
                new TypeBreakdownDTO("TRAVEL", 800.0, 1L)
        );
    }

    public static User getDefaultUser() {
        return User.builder()
                .id(uuid)
                .firstName("John")
                .lastName("Doe")
                .email("john@gmail.com")
                .role(Role.EMPLOYEE)
                .build();
    }

    public static Expense getDefualtExpense1() {
        return Expense.builder()
                .id(1L)
                .user(getDefaultUser())
                .expenseType(ExpenseType.TRAVEL)
                .amount(100.00)
                .status(ExpenseStatus.PENDING)
                .date(LocalDate.now())
                .build();
    }

    public static Expense getDefualtExpense2() {
        return Expense.builder()
                .id(2L)
                .user(getDefaultUser())
                .expenseType(ExpenseType.MEALS)
                .amount(50.00)
                .status(ExpenseStatus.APPROVED)
                .date(LocalDate.now())
                .build();
    }

    public static User getAdminUser() {
        return User.builder()
                .id(UUID.randomUUID())
                .firstName("Admin")
                .lastName("User")
                .email("admin@example.com")
                .role(Role.ADMIN)
                .build();
    }

    public static RegisterRequest getDefaultRegisterRequest() {
        return RegisterRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john@gmail.com")
                .password("Password@123")
                .employeeId("EMP123")
                .role(Role.EMPLOYEE)
                .build();
    }

    public static LoginRequest getDefaultLoginRequest() {
        return LoginRequest.builder()
                .email("john@gmail.com")
                .password("Password@123")
                .build();
    }

    public static Comment getDefaultComment1() {
        return Comment.builder()
                .id(1L)
                .text("First comment")
                .user(getDefaultUser())
                .expense(getDefualtExpense2())
                .userRole(Role.EMPLOYEE)
                .build();
    }

    public static Comment getDefaultComment2() {
        return Comment.builder()
                .id(2L)
                .text("Second comment")
                .user(getAdminUser())
                .expense(getDefualtExpense2())
                .userRole(Role.EMPLOYEE)
                .build();
    }

    public static ExpenseRequest getDefaultExpenseRequest() {
        return ExpenseRequest.builder()
                .description(getDefualtExpense1().getDescription())
                .amount(getDefualtExpense1().getAmount())
                .date(LocalDate.now())
                .expenseType(getDefualtExpense1().getExpenseType())
                .build();
    }

    public static ClaimResponseDTO getDefaultClaimResponseDTO() {
        return ClaimResponseDTO.builder()
                .id(1L)
                .user(UserDTO.builder()
                        .id(uuid)
                        .firstName("John")
                        .lastName("Doe")
                        .email("john@gmail.com").build())
                .expenseType(ExpenseType.TRAVEL)
                .receiptPath(RECEIPT_URL)
                .description("Travel expense")
                .amount(1000.0)
                .date(LocalDate.now())
                .userEmail("john@gmail.com")
                .status(ExpenseStatus.PENDING.name())
                .reviewedBy(UserDTO.builder()
                        .id(uuid)
                        .firstName("admin")
                        .lastName("admin")
                        .email("admin@gmail.com").build())
                .reviewedAt(LocalDateTime.now())
                .build();
    }

    public static CommentResponseDTO getDefaultCommentResponseDTO() {
        return CommentResponseDTO.builder()
                .id(1L)
                .text("Looks fine")
                .userEmail(getDefaultUser().getEmail())
                .role(Role.ADMIN)
                .createdAt(new Date())
                .build();
    }

    public static ExpensceResponseDto getDefaultExpenseResponseDto() {
        return ExpensceResponseDto.builder()
                .id(1L)
                .amount(1000.0)
                .description("Travel expense")
                .expenseType(ExpenseType.TRAVEL)
                .receiptPath(RECEIPT_URL)
                .userEmail(getDefaultUser().getEmail())
                .build();
    }

    public static EmployeeSummaryDTO getDefaultEmployeeSummaryDTO() {
        return EmployeeSummaryDTO.builder()
                .totalAmount(0.0)
                .monthlyTotals(new ArrayList<>())
                .typeBreakdown(new ArrayList<>())
                .build();
    }

    public static AdminSummaryDTO getDefaultAdminSummaryDTO() {
        return AdminSummaryDTO.builder()
                .totalAmount(5000.0)
                .monthlyTotals(List.of(
                        MonthlyTotalDTO.builder()
                                .month("February")
                                .total(2500.0)
                                .build()
                ))
                .typeBreakdown(List.of(
                        TypeBreakdownDTO.builder()
                                .expenseType("Travel")
                                .totalAmount(3000.0)
                                .count(5L)
                                .build(),
                        TypeBreakdownDTO.builder()
                                .expenseType("Food")
                                .totalAmount(2000.0)
                                .count(3L)
                                .build()
                ))
                .build();
    }

    public static UserDTO getDefaultUserDTO() {
        return UserDTO.builder()
                .id(UUID.randomUUID())
                .email("testuser@example.com")
                .firstName("Test")
                .lastName("User")
                .role(Role.EMPLOYEE)
                .build();
    }
}
