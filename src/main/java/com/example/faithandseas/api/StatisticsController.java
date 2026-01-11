package com.example.faithandseas.api;

import com.example.faithandseas.service.ViewLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats/views")
@RequiredArgsConstructor
public class StatisticsController {

    private final ViewLogService viewLogService;

    // 1. Thống kê tổng lượt xem của TẤT CẢ tác phẩm
    @GetMapping("/artworks/total")
    public ResponseEntity<Long> getTotalViews() {
        return ResponseEntity.ok(viewLogService.getTotalArtworksViews());
    }

    // 2. Thống kê lượt xem của MỘT tác phẩm cụ thể
    @GetMapping("/artwork/{id}")
    public ResponseEntity<Long> getArtworkViews(@PathVariable Long id) {
        return ResponseEntity.ok(viewLogService.getViewsByArtwork(id));
    }

    // 3. Thống kê lượt xem của MỘT bộ sưu tập (tổng các artwork trong đó)
    @GetMapping("/collection/{id}")
    public ResponseEntity<Long> getCollectionViews(@PathVariable Long id) {
        return ResponseEntity.ok(viewLogService.getViewsByCollection(id));
    }
}