package com.example.faithandseas.repo.content;

import com.example.faithandseas.entity.content.HomepageTitle1;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HomepageTitle1Repository extends JpaRepository<HomepageTitle1, Long> {
    // Hiện tại chỉ cần các hàm có sẵn của JpaRepository là đủ CRUD
}