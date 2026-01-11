package com.example.faithandseas.api;

import com.example.faithandseas.dto.ShareLogDTO;
import com.example.faithandseas.service.ShareService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shares")
@RequiredArgsConstructor
public class ShareController {

    private final ShareService shareService;

    // 1. Ghi nhận một lượt share mới (Từ Frontend gọi khi User bấm nút Share)
    @PostMapping
    public ResponseEntity<String> recordShare(@RequestBody ShareLogDTO dto) {
        shareService.recordShare(dto);
        return ResponseEntity.ok("Shared successfully");
    }

    // 2. Lấy lượt share của 1 tác phẩm
    @GetMapping("/artwork/{id}/count")
    public ResponseEntity<Long> getCount(@PathVariable Long id) {
        return ResponseEntity.ok(shareService.getShareCount(id));
    }

    // 3. Xem danh sách ai đã share tác phẩm này và share đi đâu
    @GetMapping("/artwork/{id}/details")
    public ResponseEntity<List<ShareLogDTO>> getDetails(@PathVariable Long id) {
        return ResponseEntity.ok(shareService.getShareDetails(id));
    }

    // 4. Báo cáo tổng hợp cho Admin (Top tác phẩm lan tỏa nhất)
    @GetMapping("/admin/report")
    public ResponseEntity<List<Map<String, Object>>> getAdminReport() {
        return ResponseEntity.ok(shareService.getMostSharedArtworksReport());
    }
}