package com.example.faithandseas.api.content;

import com.example.faithandseas.dto.content.MilestoneDTO;
import com.example.faithandseas.service.content.MilestoneService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/milestones") // URL Public
@RequiredArgsConstructor
public class MilestoneController {

    private final MilestoneService milestoneService;

    // 1. Lấy danh sách hiển thị trang chủ (Ai cũng xem được)
    @GetMapping
    public ResponseEntity<List<MilestoneDTO>> getAll() {
        return ResponseEntity.ok(milestoneService.getAllMilestones());
    }
}