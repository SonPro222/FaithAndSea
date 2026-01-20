package com.example.faithandseas.api.user;

import com.example.faithandseas.dto.PostDTO;
import com.example.faithandseas.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts") // URL Public
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    // 1. Lấy toàn bộ bài viết
    @GetMapping
    public ResponseEntity<List<PostDTO>> getAll() {
        return ResponseEntity.ok(postService.getAllPosts());
    }

    // 2. Chi tiết bài viết
    @GetMapping("/{id}")
    public ResponseEntity<PostDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(postService.getPostById(id));
    }

    // 3. Tìm kiếm bài viết
    @GetMapping("/search")
    public ResponseEntity<List<PostDTO>> search(@RequestParam String keyword) {
        return ResponseEntity.ok(postService.search(keyword));
    }

    // 4. Lấy bài viết liên quan đến tranh (Artwork)
    @GetMapping("/artwork/{id}")
    public ResponseEntity<List<PostDTO>> getByArtwork(@PathVariable Long id) {
        return ResponseEntity.ok(postService.getPostsByArtworkId(id));
    }
}