package com.example.faithandseas.api.admin; // 1. Chuyển sang package Admin

import com.example.faithandseas.service.ViewLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
public class AdminStatisticsController {

    private final ViewLogService viewLogService;


    @GetMapping("/views/total")
    public ResponseEntity<Long> getTotalViews() {
        return ResponseEntity.ok(viewLogService.getTotalArtworksViews());
    }

    @GetMapping("/views/artwork/{id}")
    public ResponseEntity<Long> getArtworkViews(@PathVariable Long id) {
        return ResponseEntity.ok(viewLogService.getViewsByArtwork(id));
    }

    @GetMapping("/views/collection/{id}")
    public ResponseEntity<Long> getCollectionViews(@PathVariable Long id) {
        return ResponseEntity.ok(viewLogService.getViewsByCollection(id));
    }
}