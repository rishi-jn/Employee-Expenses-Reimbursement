package in.zeta.employeeExpenseManagement.controller;

import in.zeta.employeeExpenseManagement.dto.AdminSummaryDTO;
import in.zeta.employeeExpenseManagement.dto.EmployeeSummaryDTO;
import in.zeta.employeeExpenseManagement.service.summary.AdminSummaryService;
import in.zeta.employeeExpenseManagement.service.summary.EmployeeSummaryService;
import in.zeta.employeeExpenseManagement.utility.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/")
@RequiredArgsConstructor
public class SummaryController {

    private final EmployeeSummaryService employeeSummaryService;
    private final AdminSummaryService adminSummaryService;
    private final JwtUtil jwtUtil;

    @GetMapping("/claims/summary")
    public ResponseEntity<EmployeeSummaryDTO> employeeSummary(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(value = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(value="expenseType", required = false) String expenseType
            ) {

        String token = authHeader.substring(7);
        String userEmail = jwtUtil.extractEmail(token);

        EmployeeSummaryDTO dto = employeeSummaryService.getSummary(userEmail, startDate, endDate,expenseType);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/admin/summary")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdminSummaryDTO> adminSummary(
            @RequestParam(value = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        AdminSummaryDTO dto = adminSummaryService.getSummary(startDate, endDate);
        return ResponseEntity.ok(dto);
    }
}
