package com.example.faithandseas.service.content;

import com.example.faithandseas.dto.content.HomepageTitle2DTO;
import java.util.List;

public interface HomepageTitle2Service {
    List<HomepageTitle2DTO> getAllTitles();
    HomepageTitle2DTO getTitleById(Long id);
    HomepageTitle2DTO createTitle(HomepageTitle2DTO dto);
    HomepageTitle2DTO updateTitle(Long id, HomepageTitle2DTO dto);
    void deleteTitle(Long id);
}