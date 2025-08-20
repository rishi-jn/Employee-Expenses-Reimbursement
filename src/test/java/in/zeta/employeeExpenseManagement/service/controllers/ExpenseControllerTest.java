package in.zeta.employeeExpenseManagement.service.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.zeta.employeeExpenseManagement.controller.ExpenseController;
import in.zeta.employeeExpenseManagement.dto.ExpensceResponseDto;
import in.zeta.employeeExpenseManagement.dto.ExpenseRequest;
import in.zeta.employeeExpenseManagement.enums.ExpenseType;
import in.zeta.employeeExpenseManagement.service.CloudinaryService;
import in.zeta.employeeExpenseManagement.service.ExpenseService;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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
    }

    @Test
    void testAddExpenseWithReceipt_Success() throws Exception {
        String token = "jwt.token";
        String userEmail = "employee@example.com";
        String receiptUrl = "http://cloudinary.com/receipt.png";
        ExpenseRequest request = ExpenseRequest.builder()
                .amount(1000.0)
                .description("Travel expense")
                .expenseType(ExpenseType.TRAVEL)
                .build();
        ExpensceResponseDto response = ExpensceResponseDto.builder()
                .id(1L)
                .amount(1000.0)
                .description("Travel expense")
                .expenseType(ExpenseType.TRAVEL)
                .receiptPath(receiptUrl)
                .userEmail(userEmail)
                .build();
        MockMultipartFile requestPart = new MockMultipartFile(
                "expense", "", "application/json",
                objectMapper.writeValueAsBytes(request)
        );
        MockMultipartFile filePart = new MockMultipartFile(
                "file", "receipt.png", "image/png", "dummy image content".getBytes()
        );
        Mockito.when(jwtUtil.extractEmail(token)).thenReturn(userEmail);
        Mockito.when(cloudinaryService.uploadFile(filePart)).thenReturn(receiptUrl);
        Mockito.when(expenseService.addExpenseWithReceipt(request, userEmail, receiptUrl))
                .thenReturn(response);
        mockMvc.perform(multipart("/claim/add")
                        .file(requestPart)
                        .file(filePart)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(response)));
        Mockito.verify(jwtUtil).extractEmail(token);
        Mockito.verify(cloudinaryService).uploadFile(filePart);
        Mockito.verify(expenseService).addExpenseWithReceipt(request, userEmail, receiptUrl);
    }

    @Test
    void testAddExpenseWithReceipt_Failure() throws Exception {
        String token = "jwt.token";
        ExpenseRequest request = ExpenseRequest.builder()
                .amount(500.0)
                .description("Food expense")
                .expenseType(ExpenseType.MEALS)
                .build();
        MockMultipartFile requestPart = new MockMultipartFile(
                "expense", "", "application/json",
                objectMapper.writeValueAsBytes(request)
        );
        MockMultipartFile filePart = new MockMultipartFile(
                "file", "receipt.png", "image/png", "dummy image content".getBytes()
        );
        Mockito.when(jwtUtil.extractEmail(token)).thenThrow(new RuntimeException("Invalid token"));
        mockMvc.perform(multipart("/claim/add")
                        .file(requestPart)
                        .file(filePart)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Error: Invalid token")));
    }

    @Test
    void testGetExpenses() throws Exception {
        String token = "jwt.token";
        String userEmail = "employee@example.com";
        ExpensceResponseDto dto = ExpensceResponseDto.builder()
                .id(1L)
                .amount(1200.0)
                .description("Hotel stay")
                .expenseType(ExpenseType.TRAVEL)
                .userEmail(userEmail)
                .build();
        Mockito.when(jwtUtil.extractEmail(token)).thenReturn(userEmail);
        Mockito.when(expenseService.getUserExpenses(userEmail)).thenReturn(List.of(dto));
        mockMvc.perform(get("/claim/getAll")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(List.of(dto))));
        Mockito.verify(expenseService).getUserExpenses(userEmail);
    }

    @Test
    void testGetExpenseWithIDAndUserEmail() throws Exception {
        String token = "jwt.token";
        String userEmail = "employee@example.com";
        Long claimId = 10L;
        ExpensceResponseDto dto = ExpensceResponseDto.builder()
                .id(claimId)
                .amount(1500.0)
                .description("Conference ticket")
                .expenseType(ExpenseType.TRAVEL)
                .userEmail(userEmail)
                .build();
        Mockito.when(jwtUtil.extractEmail(token)).thenReturn(userEmail);
        Mockito.when(expenseService.getExpenseByIdAndUserEmail(claimId, userEmail)).thenReturn(dto);
        mockMvc.perform(get("/claim/my/{claimId}", claimId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(dto)));
        Mockito.verify(expenseService).getExpenseByIdAndUserEmail(claimId, userEmail);
    }
}