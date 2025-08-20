package in.zeta.employeeExpenseManagement.service.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.zeta.employeeExpenseManagement.controller.CommentController;
import in.zeta.employeeExpenseManagement.dto.CommentDTO;
import in.zeta.employeeExpenseManagement.dto.CommentResponseDTO;
import in.zeta.employeeExpenseManagement.enums.Role;
import in.zeta.employeeExpenseManagement.service.CommentService;

import in.zeta.employeeExpenseManagement.utility.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Date;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
public class CommentControllerTest {

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private CommentService commentService;

    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @BeforeEach
    public void setup() {
        CommentController commentController = new CommentController();
        ReflectionTestUtils.setField(commentController, "jwtUtil", jwtUtil);
        ReflectionTestUtils.setField(commentController, "commentService", commentService);
        mockMvc = MockMvcBuilders.standaloneSetup(commentController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void testAddComment() throws Exception {
        Long expenseId = 10L;
        String token = "jwt.token";
        String userEmail = "user@example.com";
        CommentDTO dto = new CommentDTO();
        dto.setComment("Great job!");
        Mockito.when(jwtUtil.extractEmail("token")).thenReturn(userEmail);
        Mockito.doNothing().when(commentService).addComment(expenseId, userEmail, dto.getComment());
        mockMvc.perform(post("/comment/add/{expenseId}", expenseId)
                        .header("Authorization", "Bearer token")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().string("Comment added successfully"));
        Mockito.verify(jwtUtil).extractEmail("token");
        Mockito.verify(commentService).addComment(expenseId, userEmail, dto.getComment());
    }

    @Test
    void testGetCommentsByExpenseId() throws Exception {
        Long expenseId = 20L;
        String token = "jwt.token";
        String userEmail = "admin@example.com";
        List<CommentResponseDTO> mockComments = List.of(
                CommentResponseDTO.builder()
                        .id(1L)
                        .text("Looks fine")
                        .userEmail(userEmail)
                        .role(Role.ADMIN)
                        .createdAt(new Date())
                        .build()
        );
        Mockito.when(jwtUtil.extractEmail("token")).thenReturn(userEmail);
        Mockito.when(commentService.getCommentsByExpenseId(userEmail, expenseId)).thenReturn(mockComments);
        mockMvc.perform(get("/comment/getAll/{expenseId}", expenseId)
                        .header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(mockComments)));
        Mockito.verify(jwtUtil).extractEmail("token");
        Mockito.verify(commentService).getCommentsByExpenseId(userEmail, expenseId);
    }
}

