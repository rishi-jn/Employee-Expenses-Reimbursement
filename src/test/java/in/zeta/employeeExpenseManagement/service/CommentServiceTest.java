package in.zeta.employeeExpenseManagement.service;

import in.zeta.employeeExpenseManagement.dto.CommentResponseDTO;
import in.zeta.employeeExpenseManagement.respository.CommentRepository;
import in.zeta.employeeExpenseManagement.respository.ExpenseRepository;
import in.zeta.employeeExpenseManagement.respository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import in.zeta.employeeExpenseManagement.enums.Role;
import in.zeta.employeeExpenseManagement.exception.ResourceNotFoundException;
import in.zeta.employeeExpenseManagement.model.Comment;
import in.zeta.employeeExpenseManagement.model.Expense;
import in.zeta.employeeExpenseManagement.model.User;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
public class CommentServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private ExpenseRepository expenseRepository;
    @Mock
    private CommentRepository commentRepository;
    private CommentService commentService;

    @BeforeEach
    public void setUp() {
        commentService = new CommentService(userRepository, expenseRepository, commentRepository);
    }

    @Test
    public void testAddComment_Success() {
        Long expenseId = 1L;
        String userEmail = "test@example.com";
        String commentText = "Test comment";

        UUID uuid = UUID.randomUUID();

        User user = User.builder()
                .id(uuid)
                .email(userEmail)
                .role(Role.EMPLOYEE)
                .build();

        Expense expense = Expense.builder()
                .id(expenseId)
                .user(User.builder().id(uuid).build())
                .build();

        when(userRepository.findByEmail(userEmail)).thenReturn(Optional.of(user));
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.of(expense));

        commentService.addComment(expenseId, userEmail, commentText);

        ArgumentCaptor<Comment> commentCaptor = ArgumentCaptor.forClass(Comment.class);
        verify(commentRepository).save(commentCaptor.capture());

        Comment savedComment = commentCaptor.getValue();
        assertEquals(commentText, savedComment.getText());
        assertEquals(user, savedComment.getUser());
        assertEquals(expense, savedComment.getExpense());
        assertEquals(Role.EMPLOYEE, savedComment.getUserRole());
    }

    @Test
    public void testAddComment_UserNotFound() {
        // Arrange
        Long expenseId = 1L;
        String userEmail = "nonexistent@example.com";
        String commentText = "Test comment";

        when(userRepository.findByEmail(userEmail)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () ->
                commentService.addComment(expenseId, userEmail, commentText));

        verify(commentRepository, never()).save(any());
    }

    @Test
    public void testAddComment_ExpenseNotFound() {
        // Arrange
        Long expenseId = 999L;
        String userEmail = "test@example.com";
        String commentText = "Test comment";

        User user = User.builder()
                .email(userEmail)
                .role(Role.EMPLOYEE)
                .build();

        when(userRepository.findByEmail(userEmail)).thenReturn(Optional.of(user));
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () ->
                commentService.addComment(expenseId, userEmail, commentText));

        verify(commentRepository, never()).save(any());
    }

    @Test
    public void testAddComment_EmployeeNoPermission() {
        // Arrange
        Long expenseId = 1L;
        String userEmail = "employee@example.com";
        String commentText = "Test comment";
        UUID uuid1 = UUID.randomUUID();
        UUID uuid2 = UUID.randomUUID();

        User employee = User.builder()
                .id(uuid1)
                .email(userEmail)
                .role(Role.EMPLOYEE)
                .build();

        Expense expense = Expense.builder()
                .id(expenseId)
                .user(User.builder().id(uuid2).build()) // Different user
                .build();

        when(userRepository.findByEmail(userEmail)).thenReturn(Optional.of(employee));
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.of(expense));

        assertThrows(AccessDeniedException.class, () ->
                commentService.addComment(expenseId, userEmail, commentText));

        verify(commentRepository, never()).save(any());
    }

    @Test
    public void testGetCommentsByExpenseId_Success() {
        // Arrange
        Long expenseId = 1L;
        String userEmail = "test@example.com";
        UUID userId = UUID.randomUUID();

        User user = User.builder()
                .id(userId)
                .email(userEmail)
                .role(Role.EMPLOYEE)
                .build();

        Expense expense = Expense.builder()
                .id(expenseId)
                .user(user)
                .build();

        Comment comment1 = Comment.builder()
                .id(1L)
                .text("First comment")
                .user(user)
                .expense(expense)
                .userRole(Role.EMPLOYEE)
                .build();

        Comment comment2 = Comment.builder()
                .id(2L)
                .text("Second comment")
                .user(user)
                .expense(expense)
                .userRole(Role.EMPLOYEE)
                .build();

        List<Comment> commentList = List.of(comment1, comment2);

        when(userRepository.findByEmail(userEmail)).thenReturn(Optional.of(user));
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.of(expense));
        when(commentRepository.findByExpenseIdOrderByCreatedAtAsc(expenseId)).thenReturn(commentList);

        // Act
        List<CommentResponseDTO> result = commentService.getCommentsByExpenseId(userEmail, expenseId);

        // Assert
        assertEquals(2, result.size());
        assertEquals(comment1.getId(), result.get(0).getId());
        assertEquals(comment1.getText(), result.get(0).getText());
        assertEquals(comment1.getUser().getEmail(), result.get(0).getUserEmail());
        assertEquals(comment1.getUserRole(), result.get(0).getRole());
        assertEquals(comment2.getId(), result.get(1).getId());
    }

    @Test
    public void testGetCommentsByExpenseId_UserNotFound() {
        // Arrange
        Long expenseId = 1L;
        String userEmail = "nonexistent@example.com";

        when(userRepository.findByEmail(userEmail)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () ->
                commentService.getCommentsByExpenseId(userEmail, expenseId));

        verify(commentRepository, never()).findByExpenseIdOrderByCreatedAtAsc(any());
    }

    @Test
    public void testGetCommentsByExpenseId_ExpenseNotFound() {
        // Arrange
        Long expenseId = 999L;
        String userEmail = "test@example.com";

        User user = User.builder()
                .email(userEmail)
                .role(Role.EMPLOYEE)
                .build();

        when(userRepository.findByEmail(userEmail)).thenReturn(Optional.of(user));
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () ->
                commentService.getCommentsByExpenseId(userEmail, expenseId));

        verify(commentRepository, never()).findByExpenseIdOrderByCreatedAtAsc(any());
    }

    @Test
    public void testGetCommentsByExpenseId_EmployeeNoPermission() {
        // Arrange
        Long expenseId = 1L;
        String userEmail = "employee@example.com";
        UUID userId1 = UUID.randomUUID();
        UUID userId2 = UUID.randomUUID();

        User employee = User.builder()
                .id(userId1)
                .email(userEmail)
                .role(Role.EMPLOYEE)
                .build();

        Expense expense = Expense.builder()
                .id(expenseId)
                .user(User.builder().id(userId2).build()) // Different user
                .build();

        when(userRepository.findByEmail(userEmail)).thenReturn(Optional.of(employee));
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.of(expense));

        // Act & Assert
        assertThrows(AccessDeniedException.class, () ->
                commentService.getCommentsByExpenseId(userEmail, expenseId));

        verify(commentRepository, never()).findByExpenseIdOrderByCreatedAtAsc(any());
    }

    @Test
    public void testGetCommentsByExpenseId_ManagerCanAccessAnyExpense() {
        // Arrange
        Long expenseId = 1L;
        String managerEmail = "manager@example.com";
        UUID managerId = UUID.randomUUID();
        UUID employeeId = UUID.randomUUID();

        User manager = User.builder()
                .id(managerId)
                .email(managerEmail)
                .role(Role.ADMIN)
                .build();

        User employee = User.builder()
                .id(employeeId)
                .role(Role.EMPLOYEE)
                .build();

        Expense expense = Expense.builder()
                .id(expenseId)
                .user(employee) // Employee's expense
                .build();

        Comment comment = Comment.builder()
                .id(1L)
                .text("Manager comment")
                .user(manager)
                .expense(expense)
                .userRole(Role.EMPLOYEE)
                .build();

        List<Comment> commentList = List.of(comment);

        when(userRepository.findByEmail(managerEmail)).thenReturn(Optional.of(manager));
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.of(expense));
        when(commentRepository.findByExpenseIdOrderByCreatedAtAsc(expenseId)).thenReturn(commentList);

        List<CommentResponseDTO> result = commentService.getCommentsByExpenseId(managerEmail, expenseId);

        assertEquals(1, result.size());
        assertEquals(comment.getId(), result.get(0).getId());
        assertEquals(comment.getText(), result.get(0).getText());
        verify(commentRepository).findByExpenseIdOrderByCreatedAtAsc(expenseId);
    }
}
