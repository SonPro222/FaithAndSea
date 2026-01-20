package com.example.faithandseas.api.admin;

import com.example.faithandseas.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/comments") // Khu vực cấm, chỉ Admin vào
@RequiredArgsConstructor
public class AdminCommentController {

    private final CommentService commentService;

    // 1. Admin xóa bình luận vi phạm (Force Delete)
    // Không cần userId vì Admin có quyền tối cao
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteComment(@PathVariable Long id, @RequestParam Long userId) {
        commentService.deleteComment(id, userId);
        return ResponseEntity.ok("Deleted successfully");

    }
}