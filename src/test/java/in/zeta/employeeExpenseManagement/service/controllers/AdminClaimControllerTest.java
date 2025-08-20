package in.zeta.employeeExpenseManagement.service.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.zeta.employeeExpenseManagement.controller.AdminClaimController;
import in.zeta.employeeExpenseManagement.dto.ClaimResponseDTO;
import in.zeta.employeeExpenseManagement.dto.ClaimReviewRequest;
import in.zeta.employeeExpenseManagement.service.AdminClaimService;
import in.zeta.employeeExpenseManagement.utility.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
public class AdminClaimControllerTest {

    @Mock
    private AdminClaimService adminClaimService;

    @Mock
    private JwtUtil jwtUtil;

    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @BeforeEach
    public void setup() {
        AdminClaimController adminClaimController = new AdminClaimController(adminClaimService, jwtUtil);
        mockMvc = MockMvcBuilders.standaloneSetup(adminClaimController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void testGetAllClaims() throws Exception {
        List<ClaimResponseDTO> mockClaims = List.of(new ClaimResponseDTO());
        Mockito.when(adminClaimService.getAllClaims()).thenReturn(mockClaims);
        mockMvc.perform(get("/admin/claims"))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(mockClaims)));
        Mockito.verify(adminClaimService).getAllClaims();
    }

    @Test
    void testReviewClaim() throws Exception {
        Long claimId = 1L;
        ClaimReviewRequest request = new ClaimReviewRequest();
        String token = "fake.jwt.token";
        String email = "admin@zeta.com";
        Map<String, String> mockResponse = Map.of("status", "APPROVED");
        Mockito.when(jwtUtil.extractEmail("jwt.token")).thenReturn(email);
        Mockito.when(adminClaimService.reviewClaim(claimId, request, email)).thenReturn(mockResponse);
        mockMvc.perform(put("/admin/claims/{claimId}", claimId)
                        .header("Authorization", "Bearer jwt.token")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(mockResponse)));
        Mockito.verify(jwtUtil).extractEmail("jwt.token");
        Mockito.verify(adminClaimService).reviewClaim(claimId, request, email);
    }

    @Test
    void testGetClaimsWithId() throws Exception {
        Long claimId = 1L;
        ClaimResponseDTO claim = new ClaimResponseDTO();
        claim.setId(claimId);
        Mockito.when(adminClaimService.getClaimById(claimId)).thenReturn(claim);
        mockMvc.perform(get("/admin/claims/{claimId}", claimId))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(claim)));
        Mockito.verify(adminClaimService).getClaimById(claimId);
    }

    @Test
    void testGetClaimsWithId_NotFound() throws Exception {
        Long claimId = 999L;
        Mockito.when(adminClaimService.getClaimById(claimId)).thenReturn(null);
        mockMvc.perform(get("/admin/claims/{claimId}", claimId))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
        Mockito.verify(adminClaimService).getClaimById(claimId);
    }

}