package in.zeta.employeeExpenseManagement.service;

import in.zeta.employeeExpenseManagement.dto.CommentResponseDTO;
import in.zeta.employeeExpenseManagement.enums.Role;
import in.zeta.employeeExpenseManagement.exception.ResourceNotFoundException;
import in.zeta.employeeExpenseManagement.model.Comment;
import in.zeta.employeeExpenseManagement.model.Expense;
import in.zeta.employeeExpenseManagement.model.User;
import in.zeta.employeeExpenseManagement.respository.CommentRepository;
import in.zeta.employeeExpenseManagement.respository.ExpenseRepository;
import in.zeta.employeeExpenseManagement.respository.UserRepository;
import in.zeta.employeeExpenseManagement.util.CommonObjectUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
        String commentText = "Test comment";
        User user = CommonObjectUtils.getDefaultUser();
        Expense expense = CommonObjectUtils.getDefualtExpense1();

        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(expenseRepository.findById(expense.getId())).thenReturn(Optional.of(expense));

        commentService.addComment(expense.getId(), user.getEmail(), commentText);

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
        Long expenseId = 1L;
        String userEmail = "nonexistent@example.com";
        String commentText = "Test comment";

        when(userRepository.findByEmail(userEmail)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                commentService.addComment(expenseId, userEmail, commentText));

        verify(commentRepository, never()).save(any());
    }

    @Test
    public void testAddComment_ExpenseNotFound() {
        Long expenseId = 999L;
        String commentText = "Test comment";

        User user = CommonObjectUtils.getDefaultUser();

        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                commentService.addComment(expenseId, user.getEmail(), commentText));

        verify(commentRepository, never()).save(any());
    }

    @Test
    public void testAddComment_EmployeeNoPermission() {
        String commentText = "Test comment";
        User employee = CommonObjectUtils.getDefaultUser();
        employee.setId(UUID.randomUUID());
        Expense expense = CommonObjectUtils.getDefualtExpense2();

        when(userRepository.findByEmail(employee.getEmail())).thenReturn(Optional.of(employee));
        when(expenseRepository.findById(expense.getId())).thenReturn(Optional.of(expense));

        assertThrows(AccessDeniedException.class, () ->
                commentService.addComment(expense.getId(), employee.getEmail(), commentText));

        verify(commentRepository, never()).save(any());
    }

    @Test
    public void testGetCommentsByExpenseId_Success() {
        User user = CommonObjectUtils.getDefaultUser();

        Expense expense = CommonObjectUtils.getDefualtExpense1();

        Comment comment1 = CommonObjectUtils.getDefaultComment1();
        Comment comment2 = CommonObjectUtils.getDefaultComment2();

        List<Comment> commentList = List.of(comment1, comment2);

        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(expenseRepository.findById(expense.getId())).thenReturn(Optional.of(expense));
        when(commentRepository.findByExpenseIdOrderByCreatedAtAsc(expense.getId())).thenReturn(commentList);

        List<CommentResponseDTO> result = commentService.getCommentsByExpenseId(user.getEmail(), expense.getId());

        assertEquals(2, result.size());
        assertEquals(comment1.getId(), result.get(0).getId());
        assertEquals(comment1.getText(), result.get(0).getText());
        assertEquals(comment1.getUser().getEmail(), result.get(0).getUserEmail());
        assertEquals(comment1.getUserRole(), result.get(0).getRole());
        assertEquals(comment2.getId(), result.get(1).getId());
    }

    @Test
    public void testGetCommentsByExpenseId_UserNotFound() {
        Long expenseId = 1L;
        String userEmail = "nonexistent@example.com";

        when(userRepository.findByEmail(userEmail)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                commentService.getCommentsByExpenseId(userEmail, expenseId));

        verify(commentRepository, never()).findByExpenseIdOrderByCreatedAtAsc(any());
    }

    @Test
    public void testGetCommentsByExpenseId_ExpenseNotFound() {
        Long expenseId = 999L;
        User user = CommonObjectUtils.getDefaultUser();

        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                commentService.getCommentsByExpenseId(user.getEmail(), expenseId));

        verify(commentRepository, never()).findByExpenseIdOrderByCreatedAtAsc(any());
    }

    @Test
    public void testGetCommentsByExpenseId_EmployeeNoPermission() {
        UUID userId2 = UUID.randomUUID();
        User employee = CommonObjectUtils.getDefaultUser();
        Expense expense = Expense.builder()
                .id(1L)
                .user(User.builder().id(userId2).build()) // Different user
                .build();

        when(userRepository.findByEmail(employee.getEmail())).thenReturn(Optional.of(employee));
        when(expenseRepository.findById(expense.getId())).thenReturn(Optional.of(expense));

        assertThrows(AccessDeniedException.class, () ->
                commentService.getCommentsByExpenseId(employee.getEmail(), expense.getId()));

        verify(commentRepository, never()).findByExpenseIdOrderByCreatedAtAsc(any());
    }

    @Test
    public void testGetCommentsByExpenseId_ManagerCanAccessAnyExpense() {
        User manager = CommonObjectUtils.getAdminUser();
        User employee = CommonObjectUtils.getDefaultUser();
        Expense expense = CommonObjectUtils.getDefualtExpense1();

        Comment comment = CommonObjectUtils.getDefaultComment1();

        List<Comment> commentList = List.of(comment);

        when(userRepository.findByEmail(manager.getEmail())).thenReturn(Optional.of(manager));
        when(expenseRepository.findById(expense.getId())).thenReturn(Optional.of(expense));
        when(commentRepository.findByExpenseIdOrderByCreatedAtAsc(expense.getId())).thenReturn(commentList);

        List<CommentResponseDTO> result = commentService.getCommentsByExpenseId(manager.getEmail(), expense.getId());

        assertEquals(1, result.size());
        assertEquals(comment.getId(), result.get(0).getId());
        assertEquals(comment.getText(), result.get(0).getText());
        verify(commentRepository).findByExpenseIdOrderByCreatedAtAsc(expense.getId());
    }
}
