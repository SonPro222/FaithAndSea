package com.example.faithandseas.api;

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

    // 1. Gửi bình luận mới
    @PostMapping
    public ResponseEntity<CommentDTO> postComment(@RequestBody CommentDTO dto) {
        return ResponseEntity.ok(commentService.addComment(dto));
    }

    // 2. Lấy danh sách bình luận của một Artwork
    @GetMapping("/artwork/{artworkId}")
    public ResponseEntity<List<CommentDTO>> getArtworkComments(@PathVariable Long artworkId) {
        return ResponseEntity.ok(commentService.getCommentsByArtwork(artworkId));
    }

    // 3. Xóa bình luận
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteComment(@PathVariable Long id, @RequestParam Long userId) {
        commentService.deleteComment(id, userId);
        return ResponseEntity.ok("Deleted successfully");
    }
}