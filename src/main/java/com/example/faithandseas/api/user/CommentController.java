package com.example.faithandseas.api.user;

import com.example.faithandseas.dto.CommentDTO;
import com.example.faithandseas.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    // 1. Xem danh sách bình luận của một Artwork (Ai cũng xem được)
    @GetMapping("/artwork/{artworkId}")
    public ResponseEntity<List<CommentDTO>> getArtworkComments(@PathVariable Long artworkId) {
        return ResponseEntity.ok(commentService.getCommentsByArtwork(artworkId));
    }

    // 2. User viết bình luận mới (User đã đăng nhập)
    @PostMapping
    public ResponseEntity<CommentDTO> postComment(@RequestBody CommentDTO dto) {
        return ResponseEntity.ok(commentService.addComment(dto));
    }

    // 3. User xóa bình luận CỦA CHÍNH MÌNH
    // Cần userId để service check xem có đúng là chủ nhân không
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteMyComment(@PathVariable Long id, @RequestParam Long userId) {
        commentService.deleteComment(id, userId);
        return ResponseEntity.ok("Deleted successfully");
    }
}