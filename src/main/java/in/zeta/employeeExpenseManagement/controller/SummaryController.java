package in.zeta.employeeExpenseManagement.controller;

import in.zeta.employeeExpenseManagement.dto.AdminSummaryDTO;
import in.zeta.employeeExpenseManagement.dto.EmployeeSummaryDTO;
import in.zeta.employeeExpenseManagement.service.SummaryService;
import in.zeta.employeeExpenseManagement.utility.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/")
@RequiredArgsConstructor
public class SummaryController {

    private final SummaryService summaryService;
    private final JwtUtil jwtUtil;

    @GetMapping("/claims/summary")
    public ResponseEntity<EmployeeSummaryDTO> employeeSummary(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(value = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        String token = authHeader.substring(7);
        String userEmail = jwtUtil.extractEmail(token);

        EmployeeSummaryDTO dto = summaryService.getEmployeeSummary(userEmail, startDate, endDate);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/admin/summary")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdminSummaryDTO> adminSummary(
            @RequestParam(value = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        AdminSummaryDTO dto = summaryService.getAdminSummary(startDate, endDate);
        return ResponseEntity.ok(dto);
    }
}
