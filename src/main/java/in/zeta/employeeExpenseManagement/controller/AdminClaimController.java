package in.zeta.employeeExpenseManagement.controller;

import in.zeta.employeeExpenseManagement.utility.JwtUtil;
import in.zeta.employeeExpenseManagement.dto.ClaimResponseDTO;
import in.zeta.employeeExpenseManagement.dto.ClaimReviewRequest;
import in.zeta.employeeExpenseManagement.model.Expense;
import in.zeta.employeeExpenseManagement.service.AdminClaimService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/claims")
@RequiredArgsConstructor
public class AdminClaimController {

    private final AdminClaimService adminClaimService;
    private final JwtUtil jwtUtil;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ClaimResponseDTO>> getAllClaims() {
        return ResponseEntity.ok(adminClaimService.getAllClaims());
    }

    @PutMapping("/{claimId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> reviewClaim(
            @PathVariable Long claimId,
            @RequestBody ClaimReviewRequest request,
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        String adminEmail = jwtUtil.extractEmail(token);
        return ResponseEntity.ok(adminClaimService.reviewClaim(claimId, request, adminEmail));
    }

    @GetMapping("/{claimId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ClaimResponseDTO>> getClaimsWithId(
            @PathVariable Long claimId
    ) {
        return ResponseEntity.ok(adminClaimService.getClaimByIdAsList(claimId));
    }

}

