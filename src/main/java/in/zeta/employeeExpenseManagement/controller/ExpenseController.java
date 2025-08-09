package in.zeta.employeeExpenseManagement.controller;

import in.zeta.employeeExpenseManagement.dto.ExpensceResponseDto;
import in.zeta.employeeExpenseManagement.dto.ExpenseRequest;
import in.zeta.employeeExpenseManagement.enums.ExpenseStatus;
import in.zeta.employeeExpenseManagement.model.Expense;
import in.zeta.employeeExpenseManagement.service.ExpenseService;
import in.zeta.employeeExpenseManagement.service.CloudinaryService;
import in.zeta.employeeExpenseManagement.utility.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/claim")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;
    private final CloudinaryService cloudinaryService;
    private final JwtUtil jwtUtil;

    @PostMapping(value="/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> addExpenseWithReceipt(
            @RequestHeader("Authorization") String authHeader,
            @RequestPart("expense") ExpenseRequest request,
            @RequestPart("file") MultipartFile file) {

        try {
            String token = authHeader.substring(7);
            String userEmail = jwtUtil.extractEmail(token);
            String receiptUrl = cloudinaryService.uploadFile(file);
            ExpensceResponseDto response = expenseService.addExpenseWithReceipt(request, userEmail, receiptUrl);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<ExpensceResponseDto>> getExpenses(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        String userEmail = jwtUtil.extractEmail(token);
        return ResponseEntity.ok(expenseService.getUserExpenses(userEmail));
    }

    @GetMapping("/my/{claimId}")
    public ResponseEntity<Expense> getExpenseWithIDAndUserEmail(@PathVariable Long claimId,
                                                    @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        String userEmail = jwtUtil.extractEmail(token);
        return ResponseEntity.ok(expenseService.getExpenseByIdAndUserEmail(claimId, userEmail));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id,
                                          @RequestParam ExpenseStatus status) {
        Expense expense = expenseService.updateStatus(id, status);
        return ResponseEntity.ok(expense);
    }

}
