package com.example.faithandseas.api.user;

import com.example.faithandseas.dto.ShareLogDTO;
import com.example.faithandseas.service.ShareService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shares")
@RequiredArgsConstructor
public class ShareController {

    private final ShareService shareService;

    // 1. Ghi nhận một lượt share mới (User action)
    // POST /api/shares
    @PostMapping
    public ResponseEntity<String> recordShare(@RequestBody ShareLogDTO dto) {
        shareService.recordShare(dto);
        return ResponseEntity.ok("Shared successfully");
    }

    // 2. Lấy số lượng share của 1 tác phẩm
    // GET /api/shares/artwork/{id}/count
    @GetMapping("/artwork/{id}/count")
    public ResponseEntity<Long> getCount(@PathVariable Long id) {
        return ResponseEntity.ok(shareService.getShareCount(id));
    }

    // 3. Xem danh sách chi tiết (Ai share, share đi đâu)
    // GET /api/shares/artwork/{id}/details
    @GetMapping("/artwork/{id}/details")
    public ResponseEntity<List<ShareLogDTO>> getDetails(@PathVariable Long id) {
        return ResponseEntity.ok(shareService.getShareDetails(id));
    }
}