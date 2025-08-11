package in.zeta.employeeExpenseManagement.controller;

import in.zeta.employeeExpenseManagement.utility.JwtUtil;
import in.zeta.employeeExpenseManagement.dto.CommentDTO;
import in.zeta.employeeExpenseManagement.dto.CommentResponseDTO;
import in.zeta.employeeExpenseManagement.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/comment")
public class CommentController {
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private CommentService commentService;

    @PostMapping("/add/{expenseId}")
    public ResponseEntity<String> addComment(@PathVariable Long expenseId, @RequestHeader("Authorization") String authHeader, @RequestBody CommentDTO comment) {
        String token = authHeader.substring(7);
       String userEmail = jwtUtil.extractEmail(token);
       commentService.addComment(expenseId, userEmail, comment.getComment());
       return ResponseEntity.ok("Comment added successfully");
    }

    @GetMapping("/getAll/{expenseId}")
    public ResponseEntity<List<CommentResponseDTO>> getCommentsByExpenseId(@PathVariable Long expenseId, @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        String userEmail = jwtUtil.extractEmail(token);
        return ResponseEntity.ok(commentService.getCommentsByExpenseId(userEmail, expenseId));
    }
}
