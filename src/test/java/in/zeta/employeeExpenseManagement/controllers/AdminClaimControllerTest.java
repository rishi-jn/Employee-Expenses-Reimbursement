package in.zeta.employeeExpenseManagement.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import in.zeta.employeeExpenseManagement.controller.AdminClaimController;
import in.zeta.employeeExpenseManagement.dto.ClaimResponseDTO;
import in.zeta.employeeExpenseManagement.dto.ClaimReviewRequest;
import in.zeta.employeeExpenseManagement.service.AdminClaimService;
import in.zeta.employeeExpenseManagement.util.CommonObjectUtils;
import in.zeta.employeeExpenseManagement.utility.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Map;

import static in.zeta.employeeExpenseManagement.util.CommonObjectUtils.DUMMY_EMAIL;
import static org.junit.jupiter.api.Assertions.assertEquals;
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
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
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
    void testReviewClaim_success() throws Exception {
        Long claimId = 1L;
        ClaimReviewRequest request = new ClaimReviewRequest();
        Map<String, String> mockResponse = Map.of("status", "APPROVED");

        Mockito.when(jwtUtil.extractEmail("jwt.token")).thenReturn(DUMMY_EMAIL);
        Mockito.when(adminClaimService.reviewClaim(claimId, request, DUMMY_EMAIL)).thenReturn(mockResponse);

        mockMvc.perform(put("/admin/claims/{claimId}", claimId)
                        .header("Authorization", "Bearer jwt.token")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(mockResponse)));

        Mockito.verify(jwtUtil).extractEmail("jwt.token");
        Mockito.verify(adminClaimService).reviewClaim(claimId, request, DUMMY_EMAIL);
    }

    @Test
    void testGetClaimsWithId_success() throws Exception {
        ClaimResponseDTO claim = CommonObjectUtils.getDefaultClaimResponseDTO();

        Mockito.when(adminClaimService.getClaimById(claim.getId())).thenReturn(claim);

        ResultActions resultActions = mockMvc.perform(get("/admin/claims/{claimId}", claim.getId()))
                .andExpect(status().isOk());
        MockHttpServletResponse mockHttpServletResponse = resultActions.andReturn().getResponse();
        String responseContent = mockHttpServletResponse.getContentAsString();
        ClaimResponseDTO responseClaim = objectMapper.readValue(responseContent, ClaimResponseDTO.class);

        assertEquals(claim.getId(), responseClaim.getId());
        assertEquals(claim.getUserEmail(), responseClaim.getUserEmail());
        assertEquals(claim.getStatus(), responseClaim.getStatus());
        Mockito.verify(adminClaimService).getClaimById(claim.getId());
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