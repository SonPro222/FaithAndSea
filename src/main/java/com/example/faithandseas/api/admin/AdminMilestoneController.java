package com.example.faithandseas.api.admin;

import com.example.faithandseas.dto.content.MilestoneDTO;
import com.example.faithandseas.service.content.MilestoneService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/milestones") // URL riêng cho Admin
@RequiredArgsConstructor
public class AdminMilestoneController {

    private final MilestoneService milestoneService;

    // 2. ADMIN: Tạo mới
    @PostMapping
    public ResponseEntity<MilestoneDTO> create(@RequestBody MilestoneDTO dto) {
        return ResponseEntity.ok(milestoneService.createMilestone(dto));
    }

    // 3. ADMIN: Cập nhật
    @PutMapping("/{id}")
    public ResponseEntity<MilestoneDTO> update(@PathVariable Long id, @RequestBody MilestoneDTO dto) {
        return ResponseEntity.ok(milestoneService.updateMilestone(id, dto));
    }

    // 4. ADMIN: Xóa
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        milestoneService.deleteMilestone(id);
        return ResponseEntity.noContent().build();
    }
}