package com.example.faithandseas.service.content;

import com.example.faithandseas.dto.content.HomepageTitle1DTO;
import java.util.List;

public interface HomepageTitle1Service {
    List<HomepageTitle1DTO> getAllTitles();
    HomepageTitle1DTO getTitleById(Long id);
    HomepageTitle1DTO createTitle(HomepageTitle1DTO dto);
    HomepageTitle1DTO updateTitle(Long id, HomepageTitle1DTO dto);
    void deleteTitle(Long id);
}