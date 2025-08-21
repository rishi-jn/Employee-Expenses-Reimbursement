package in.zeta.employeeExpenseManagement.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import in.zeta.employeeExpenseManagement.controller.ExpenseController;
import in.zeta.employeeExpenseManagement.dto.ExpensceResponseDto;
import in.zeta.employeeExpenseManagement.dto.ExpenseRequest;
import in.zeta.employeeExpenseManagement.service.CloudinaryService;
import in.zeta.employeeExpenseManagement.service.ExpenseService;
import in.zeta.employeeExpenseManagement.util.CommonObjectUtils;
import in.zeta.employeeExpenseManagement.utility.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static in.zeta.employeeExpenseManagement.util.CommonObjectUtils.JWT_TOKEN;
import static in.zeta.employeeExpenseManagement.util.CommonObjectUtils.RECEIPT_URL;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
public class ExpenseControllerTest {

    @Mock
    private ExpenseService expenseService;

    @Mock
    private CloudinaryService cloudinaryService;

    @Mock
    private JwtUtil jwtUtil;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        ExpenseController expenseController = new ExpenseController(expenseService, cloudinaryService, jwtUtil);
        mockMvc = MockMvcBuilders.standaloneSetup(expenseController).build();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Test
    void testAddExpenseWithReceipt_Success() throws Exception {
        ExpenseRequest request = CommonObjectUtils.getDefaultExpenseRequest();
        ExpensceResponseDto response = CommonObjectUtils.getDefaultExpenseResponseDto();
        MockMultipartFile requestPart = new MockMultipartFile(
                "expense", "", "application/json",
                objectMapper.writeValueAsBytes(request)
        );
        MockMultipartFile filePart = new MockMultipartFile(
                "file", "receipt.png", "image/png", "dummy image content".getBytes()
        );

        Mockito.when(jwtUtil.extractEmail(JWT_TOKEN)).thenReturn(response.getUserEmail());
        Mockito.when(cloudinaryService.uploadFile(filePart)).thenReturn(RECEIPT_URL);
        Mockito.when(expenseService.addExpenseWithReceipt(request, response.getUserEmail(), RECEIPT_URL))
                .thenReturn(response);

        mockMvc.perform(multipart("/claim/add")
                        .file(requestPart)
                        .file(filePart)
                        .header("Authorization", "Bearer " + JWT_TOKEN)
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(response)));

        Mockito.verify(jwtUtil).extractEmail(JWT_TOKEN);
        Mockito.verify(cloudinaryService).uploadFile(filePart);
        Mockito.verify(expenseService).addExpenseWithReceipt(request, response.getUserEmail(), RECEIPT_URL);
    }

    @Test
    void testAddExpenseWithReceipt_Failure() throws Exception {
        ExpenseRequest request = CommonObjectUtils.getDefaultExpenseRequest();
        MockMultipartFile requestPart = new MockMultipartFile(
                "expense", "", "application/json",
                objectMapper.writeValueAsBytes(request)
        );
        MockMultipartFile filePart = new MockMultipartFile(
                "file", "receipt.png", "image/png", "dummy image content".getBytes()
        );

        Mockito.when(jwtUtil.extractEmail(JWT_TOKEN)).thenThrow(new RuntimeException("Invalid token"));
        mockMvc.perform(multipart("/claim/add")
                        .file(requestPart)
                        .file(filePart)
                        .header("Authorization", "Bearer " + JWT_TOKEN)
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Error: Invalid token")));
    }

    @Test
    void testGetExpenses() throws Exception {
        ExpensceResponseDto dto = CommonObjectUtils.getDefaultExpenseResponseDto();

        Mockito.when(jwtUtil.extractEmail(JWT_TOKEN)).thenReturn(dto.getUserEmail());
        Mockito.when(expenseService.getUserExpenses(dto.getUserEmail())).thenReturn(List.of(dto));
        mockMvc.perform(get("/claim/getAll")
                        .header("Authorization", "Bearer " + JWT_TOKEN))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(List.of(dto))));

        Mockito.verify(expenseService).getUserExpenses(dto.getUserEmail());
    }

    @Test
    void testGetExpenseWithIDAndUserEmail() throws Exception {
        Long claimId = 10L;
        ExpensceResponseDto dto = CommonObjectUtils.getDefaultExpenseResponseDto();

        Mockito.when(jwtUtil.extractEmail(JWT_TOKEN)).thenReturn(dto.getUserEmail());
        Mockito.when(expenseService.getExpenseByIdAndUserEmail(claimId, dto.getUserEmail())).thenReturn(dto);
        mockMvc.perform(get("/claim/my/{claimId}", claimId)
                        .header("Authorization", "Bearer " + JWT_TOKEN))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(dto)));
        Mockito.verify(expenseService).getExpenseByIdAndUserEmail(claimId, dto.getUserEmail());
    }
}