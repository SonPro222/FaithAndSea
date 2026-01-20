package com.example.faithandseas.service.content;


import com.example.faithandseas.dto.content.MilestoneDTO;
import java.util.List;

public interface MilestoneService {
    List<MilestoneDTO> getAllMilestones(); // Lấy list (đã sort)
    MilestoneDTO createMilestone(MilestoneDTO dto);
    MilestoneDTO updateMilestone(Long id, MilestoneDTO dto);
    void deleteMilestone(Long id);
}