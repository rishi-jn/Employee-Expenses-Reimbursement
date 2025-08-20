package in.zeta.employeeExpenseManagement.controllers;

import in.zeta.employeeExpenseManagement.controller.AdminClaimController;
import in.zeta.employeeExpenseManagement.dto.ClaimResponseDTO;
import in.zeta.employeeExpenseManagement.dto.ClaimReviewRequest;
import in.zeta.employeeExpenseManagement.enums.ExpenseStatus;
import in.zeta.employeeExpenseManagement.service.AdminClaimService;
import in.zeta.employeeExpenseManagement.utility.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminClaimControllerTest {

    private AdminClaimService adminClaimService;
    private JwtUtil jwtUtil;
    private AdminClaimController controller;

    @BeforeEach
    void setUp() {
        adminClaimService = mock(AdminClaimService.class);
        jwtUtil = mock(JwtUtil.class);
        controller = new AdminClaimController(adminClaimService, jwtUtil);
    }

    @Test
    void testGetAllClaims() {
        ClaimResponseDTO dto = ClaimResponseDTO.builder()
                .id(1L)
                .userEmail("EMPLOYEE")
                .amount(200.0)
                .status("PENDING")
                .build();
        when(adminClaimService.getAllClaims()).thenReturn(List.of(dto));
        var response = controller.getAllClaims();
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(1, response.getBody().size());
        assertEquals("EMPLOYEE", response.getBody().get(0).getUserEmail());
        verify(adminClaimService, times(1)).getAllClaims();
    }

    @Test
    void testReviewClaim() {
        Long claimId = 10L;
        String authHeader = "Bearer dummy-token";
        ClaimReviewRequest request = ClaimReviewRequest.builder()
                .status(ExpenseStatus.APPROVED)
                .adminComment("All good")
                .build();
        when(jwtUtil.extractEmail("dummy-token")).thenReturn("admin@test.com");
        when(adminClaimService.reviewClaim(eq(claimId), eq(request), eq("admin@test.com")))
                .thenReturn(Map.of("message", "Claim approved"));

        var response = controller.reviewClaim(claimId, request, authHeader);
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Claim approved", response.getBody().get("message"));
        ArgumentCaptor<Long> idCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<ClaimReviewRequest> reqCaptor = ArgumentCaptor.forClass(ClaimReviewRequest.class);
        ArgumentCaptor<String> emailCaptor = ArgumentCaptor.forClass(String.class);
        verify(adminClaimService).reviewClaim(idCaptor.capture(), reqCaptor.capture(), emailCaptor.capture());
        assertEquals(claimId, idCaptor.getValue());
        assertEquals("APPROVED", reqCaptor.getValue().getStatus().name());
        assertEquals("admin@test.com", emailCaptor.getValue());
    }

    @Test
    void testGetClaimsWithId() {
        Long claimId = 5L;
        ClaimResponseDTO dto = ClaimResponseDTO.builder()
                .id(claimId)
                .userEmail("EMPLOYEE")
                .amount(500.0)
                .status("APPROVED")
                .build();
        when(adminClaimService.getClaimByIdAsList(claimId)).thenReturn(List.of(dto));
        var response = controller.getClaimsWithId(claimId);
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(1, response.getBody().size());
        assertEquals("APPROVED", response.getBody().get(0).getStatus());
        verify(adminClaimService, times(1)).getClaimByIdAsList(claimId);
    }

    @Test
    void testReviewClaimInvalidAuthHeader() {
        Long claimId = 20L;
        ClaimReviewRequest request = ClaimReviewRequest.builder()
                .status(ExpenseStatus.REJECTED)
                .adminComment("Invalid")
                .build();
        String badHeader = "Bearer";
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> controller.reviewClaim(claimId, request, badHeader));
    }
}