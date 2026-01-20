package com.example.faithandseas.api.user;

import com.example.faithandseas.dto.ArtworkDTO;
import com.example.faithandseas.dto.UserDTO;
import com.example.faithandseas.service.LikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/likes")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    // Thực hiện Like hoặc Unlike
    @PostMapping("/artwork/{artworkId}")
    public ResponseEntity<String> toggleLike(@RequestParam Long userId, @PathVariable Long artworkId) {
        likeService.toggleLike(userId, artworkId);
        return ResponseEntity.ok("Success");
    }

    // Lấy số lượng like
    @GetMapping("/artwork/{artworkId}/count")
    public ResponseEntity<Long> getLikeCount(@PathVariable Long artworkId) {
        return ResponseEntity.ok(likeService.getLikeCount(artworkId));
    }

    // Xem danh sách những người đã like tác phẩm này
    @GetMapping("/artwork/{artworkId}/users")
    public ResponseEntity<List<UserDTO>> getUsersWhoLiked(@PathVariable Long artworkId) {
        return ResponseEntity.ok(likeService.getUsersWhoLiked(artworkId));
    }
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ArtworkDTO>> getLikedArtworks(@PathVariable Long userId) {
        List<ArtworkDTO> list = likeService.getLikedArtworksByUserId(userId);
        return ResponseEntity.ok(list);
    }
}