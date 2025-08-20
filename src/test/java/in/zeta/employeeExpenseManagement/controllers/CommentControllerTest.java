package in.zeta.employeeExpenseManagement.controllers;

import in.zeta.employeeExpenseManagement.controller.CommentController;
import in.zeta.employeeExpenseManagement.dto.CommentDTO;
import in.zeta.employeeExpenseManagement.dto.CommentResponseDTO;
import in.zeta.employeeExpenseManagement.service.CommentService;
import in.zeta.employeeExpenseManagement.utility.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.springframework.http.ResponseEntity;

class CommentControllerTest {

    private JwtUtil jwtUtil;
    private CommentService commentService;
    private CommentController controller;

    @BeforeEach
    void setUp() {
        jwtUtil = mock(JwtUtil.class);
        commentService = mock(CommentService.class);
        controller = new CommentController();
        org.springframework.test.util.ReflectionTestUtils.setField(controller, "jwtUtil", jwtUtil);
        org.springframework.test.util.ReflectionTestUtils.setField(controller, "commentService", commentService);
    }

    @Test
    void testAddComment() {
        Long expenseId = 1L;
        String token = "dummy-token";
        String authHeader = "Bearer " + token;
        CommentDTO comment = CommentDTO.builder()
                .comment("Test Comment")
                .build();
        when(jwtUtil.extractEmail(token)).thenReturn("user@test.com");
        doNothing().when(commentService).addComment(expenseId, "user@test.com", "Test Comment");
        ResponseEntity<String> response = controller.addComment(expenseId, authHeader, comment);
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Comment added successfully", response.getBody());
        ArgumentCaptor<Long> idCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<String> emailCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> commentCaptor = ArgumentCaptor.forClass(String.class);
        verify(commentService).addComment(idCaptor.capture(), emailCaptor.capture(), commentCaptor.capture());
        assertEquals(expenseId, idCaptor.getValue());
        assertEquals("user@test.com", emailCaptor.getValue());
        assertEquals("Test Comment", commentCaptor.getValue());
    }

    @Test
    void testGetCommentsByExpenseId() {
        Long expenseId = 5L;
        String token = "dummy-token";
        String authHeader = "Bearer " + token;
        CommentResponseDTO responseDTO = CommentResponseDTO.builder()
                .id(1L)
                .userEmail("user@test.com")
                .text("Sample Comment")
                .createdAt(new Date())
                .build();
        when(jwtUtil.extractEmail(token)).thenReturn("user@test.com");
        when(commentService.getCommentsByExpenseId("user@test.com", expenseId)).thenReturn(List.of(responseDTO));
        ResponseEntity<List<CommentResponseDTO>> response = controller.getCommentsByExpenseId(expenseId, authHeader);
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(1, response.getBody().size());
        assertEquals("Sample Comment", response.getBody().get(0).getText());
        assertEquals("user@test.com", response.getBody().get(0).getUserEmail());
        verify(commentService).getCommentsByExpenseId("user@test.com", expenseId);
    }

    @Test
    void testAddCommentWithInvalidAuthHeader() {
        Long expenseId = 2L;
        CommentDTO comment = CommentDTO.builder()
                .comment("Invalid header test")
                .build();
        String badHeader = "Bear";
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> controller.addComment(expenseId, badHeader, comment));
    }

    @Test
    void testGetCommentsWithInvalidAuthHeader() {
        Long expenseId = 3L;
        String badHeader = "Token";
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> controller.getCommentsByExpenseId(expenseId, badHeader));
    }
}
