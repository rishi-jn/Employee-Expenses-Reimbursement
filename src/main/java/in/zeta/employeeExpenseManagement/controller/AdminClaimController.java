package in.zeta.employeeExpenseManagement.controller;

import in.zeta.employeeExpenseManagement.Utility.JwtUtil;
import in.zeta.employeeExpenseManagement.dto.ClaimReviewRequest;
import in.zeta.employeeExpenseManagement.model.Expense;
import in.zeta.employeeExpenseManagement.service.AdminClaimService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/claims")
@RequiredArgsConstructor
public class AdminClaimController {

    private final AdminClaimService adminClaimService;
    private final JwtUtil jwtUtil;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Expense>> getAllClaims() {
        return ResponseEntity.ok(adminClaimService.getAllClaims());
    }

    @PutMapping("/{claimId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Expense> reviewClaim(
            @PathVariable Long claimId,
            @RequestBody ClaimReviewRequest request,
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        String adminEmail = jwtUtil.extractEmail(token);
        Expense reviewed = adminClaimService.reviewClaim(claimId, request, adminEmail);
        return ResponseEntity.ok(reviewed);
    }
}
