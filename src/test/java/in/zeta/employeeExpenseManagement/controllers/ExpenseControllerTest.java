package in.zeta.employeeExpenseManagement.controllers;

import in.zeta.employeeExpenseManagement.controller.ExpenseController;
import in.zeta.employeeExpenseManagement.dto.ExpensceResponseDto;
import in.zeta.employeeExpenseManagement.dto.ExpenseRequest;
import in.zeta.employeeExpenseManagement.service.CloudinaryService;
import in.zeta.employeeExpenseManagement.service.ExpenseService;
import in.zeta.employeeExpenseManagement.utility.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExpenseControllerTest {

    private ExpenseService expenseService;
    private CloudinaryService cloudinaryService;
    private JwtUtil jwtUtil;
    private ExpenseController controller;

    @BeforeEach
    void setUp() {
        expenseService = mock(ExpenseService.class);
        cloudinaryService = mock(CloudinaryService.class);
        jwtUtil = mock(JwtUtil.class);
        controller = new ExpenseController(expenseService, cloudinaryService, jwtUtil);
    }

    @Test
    void testAddExpenseWithReceipt_Success() throws Exception {
        String token = "dummy-token";
        String authHeader = "Bearer " + token;
        ExpenseRequest request = ExpenseRequest.builder()
                .description("Lunch")
                .amount(250.0)
                .build();
        MockMultipartFile file = new MockMultipartFile("file", "receipt.png", MediaType.IMAGE_PNG_VALUE, "dummy".getBytes());
        ExpensceResponseDto responseDto = ExpensceResponseDto.builder()
                .id(1L)
                .description("Lunch")
                .amount(250.0)
                .receiptPath("http://cloudinary/receipt.png")
                .userEmail("user@test.com")
                .build();
        when(jwtUtil.extractEmail(token)).thenReturn("user@test.com");
        when(cloudinaryService.uploadFile(file)).thenReturn("http://cloudinary/receipt.png");
        when(expenseService.addExpenseWithReceipt(request, "user@test.com", "http://cloudinary/receipt.png"))
                .thenReturn(responseDto);
        ResponseEntity<?> response = controller.addExpenseWithReceipt(authHeader, request, file);
        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody() instanceof ExpensceResponseDto);
        ExpensceResponseDto body = (ExpensceResponseDto) response.getBody();
        assertEquals("Lunch", body.getDescription());
        assertEquals(250.0, body.getAmount());
        ArgumentCaptor<ExpenseRequest> reqCaptor = ArgumentCaptor.forClass(ExpenseRequest.class);
        ArgumentCaptor<String> emailCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> receiptCaptor = ArgumentCaptor.forClass(String.class);
        verify(expenseService).addExpenseWithReceipt(reqCaptor.capture(), emailCaptor.capture(), receiptCaptor.capture());
        assertEquals("Lunch", reqCaptor.getValue().getDescription());
        assertEquals("user@test.com", emailCaptor.getValue());
        assertEquals("http://cloudinary/receipt.png", receiptCaptor.getValue());
    }

    @Test
    void testAddExpenseWithReceipt_Failure() throws Exception {
        String authHeader = "Bearer dummy-token";
        ExpenseRequest request = ExpenseRequest.builder().description("Dinner").amount(500.0).build();
        MockMultipartFile file = new MockMultipartFile("file", "bad.png", MediaType.IMAGE_PNG_VALUE, "bad".getBytes());
        when(jwtUtil.extractEmail("dummy-token")).thenReturn("user@test.com");
        when(cloudinaryService.uploadFile(file)).thenThrow(new RuntimeException("Cloud error"));
        ResponseEntity<?> response = controller.addExpenseWithReceipt(authHeader, request, file);
        assertEquals(500, response.getStatusCodeValue());
        assertTrue(response.getBody().toString().contains("Cloud error"));
    }

    @Test
    void testGetExpenses() {
        String token = "dummy-token";
        String authHeader = "Bearer " + token;
        ExpensceResponseDto dto = ExpensceResponseDto.builder()
                .id(2L)
                .description("Snacks")
                .amount(100.0)
                .receiptPath("http://url")
                .userEmail("user@test.com")
                .build();
        when(jwtUtil.extractEmail(token)).thenReturn("user@test.com");
        when(expenseService.getUserExpenses("user@test.com")).thenReturn(List.of(dto));
        ResponseEntity<List<ExpensceResponseDto>> response = controller.getExpenses(authHeader);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(1, response.getBody().size());
        assertEquals("Snacks", response.getBody().get(0).getDescription());
        verify(expenseService).getUserExpenses("user@test.com");
    }

    @Test
    void testGetExpenseWithIDAndUserEmail() {
        String token = "dummy-token";
        String authHeader = "Bearer " + token;
        ExpensceResponseDto dto = ExpensceResponseDto.builder()
                .id(3L)
                .description("Travel")
                .amount(1200.0)
                .receiptPath("http://url2")
                .userEmail("user@test.com")
                .build();
        when(jwtUtil.extractEmail(token)).thenReturn("user@test.com");
        when(expenseService.getExpenseByIdAndUserEmail(3L, "user@test.com")).thenReturn(dto);
        ResponseEntity<ExpensceResponseDto> response = controller.getExpenseWithIDAndUserEmail(3L, authHeader);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Travel", response.getBody().getDescription());
        assertEquals(1200.0, response.getBody().getAmount());
    }

    @Test
    void testGetExpensesWithInvalidAuthHeader() {
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> controller.getExpenses("Bear"));
    }

    @Test
    void testGetExpenseByIdWithInvalidAuthHeader() {
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> controller.getExpenseWithIDAndUserEmail(1L, "Tok"));
    }
}
