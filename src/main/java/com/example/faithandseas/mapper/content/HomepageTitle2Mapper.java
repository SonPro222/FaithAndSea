package com.example.faithandseas.mapper.content;

import com.example.faithandseas.dto.content.HomepageTitle2DTO;
import com.example.faithandseas.entity.content.HomepageTitle2;

public class HomepageTitle2Mapper {

    public static HomepageTitle2DTO toDTO(HomepageTitle2 entity) {
        if (entity == null) return null;
        HomepageTitle2DTO dto = new HomepageTitle2DTO();
        dto.setId(entity.getId());
        dto.setMainTitle(entity.getMainTitle());
        dto.setSubTitle(entity.getSubTitle());
        return dto;
    }

    public static HomepageTitle2 toEntity(HomepageTitle2DTO dto) {
        if (dto == null) return null;
        HomepageTitle2 entity = new HomepageTitle2();
        entity.setId(dto.getId());
        entity.setMainTitle(dto.getMainTitle());
        entity.setSubTitle(dto.getSubTitle());
        return entity;
    }
}