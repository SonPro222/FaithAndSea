package com.example.faithandseas.api.admin;

import com.example.faithandseas.service.ShareService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/shares") // Khu vực Admin
@RequiredArgsConstructor
public class AdminShareController {

    private final ShareService shareService;


    @GetMapping("/report")
    public ResponseEntity<List<Map<String, Object>>> getAdminReport() {
        return ResponseEntity.ok(shareService.getMostSharedArtworksReport());
    }
}