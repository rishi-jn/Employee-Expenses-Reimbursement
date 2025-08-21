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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentService {

    private UserRepository userRepository;
    private ExpenseRepository expenseRepository;
    private CommentRepository  commentRepository;

    @Autowired
    public CommentService(UserRepository userRepository, ExpenseRepository expenseRepository, CommentRepository commentRepository) {
        this.userRepository = userRepository;
        this.expenseRepository = expenseRepository;
        this.commentRepository = commentRepository;
    }

    public void addComment(Long expenseId, String userEmail, String commentText) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense with ID " + expenseId + " not found"));

        if (user.getRole() == Role.EMPLOYEE && !expense.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("User does not have permission to comment on this expense");
        }

        Comment newComment = Comment.builder()
                .text(commentText)
                .expense(expense)
                .user(user)
                .userRole(user.getRole())
                .build();

        commentRepository.save(newComment);
    }

    public List<CommentResponseDTO> getCommentsByExpenseId(String userEmail, Long expenseId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense with ID " + expenseId + " not found"));

        if (user.getRole() == Role.EMPLOYEE && !expense.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("User does not have permission to view comments on this expense");
        }

        List<Comment> comments = commentRepository.findByExpenseIdOrderByCreatedAtAsc(expenseId);
        return comments.stream()
                .map(comment -> CommentResponseDTO.builder()
                        .id(comment.getId())
                        .text(comment.getText())
                        .createdAt(comment.getCreatedAt())
                        .userName(comment.getUser().getFirstName()+" "+comment.getUser().getLastName())
                        .userEmail(comment.getUser().getEmail())
                        .role(comment.getUserRole())
                        .build())
                .toList();
    }
}
