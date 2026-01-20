package com.example.faithandseas.repo.content;


import com.example.faithandseas.entity.content.Milestone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MilestoneRepository extends JpaRepository<Milestone, Long> {
    // Tự động sắp xếp theo năm tăng dần (Năm thấp lên trước)
    List<Milestone> findAllByOrderByEventYearAsc();
}