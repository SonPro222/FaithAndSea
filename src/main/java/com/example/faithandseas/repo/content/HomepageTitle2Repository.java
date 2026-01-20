package com.example.faithandseas.repo.content;

import com.example.faithandseas.entity.content.HomepageTitle2;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HomepageTitle2Repository extends JpaRepository<HomepageTitle2, Long> {
    // Hiện tại chỉ cần các hàm có sẵn của JpaRepository là đủ CRUD
}