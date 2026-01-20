package com.example.faithandseas.mapper.content;

import com.example.faithandseas.dto.content.HomepageTitle1DTO;
import com.example.faithandseas.entity.content.HomepageTitle1;

public class HomepageTitle1Mapper {

    public static HomepageTitle1DTO toDTO(HomepageTitle1 entity) {
        if (entity == null) return null;
        HomepageTitle1DTO dto = new HomepageTitle1DTO();
        dto.setId(entity.getId());
        dto.setMainTitle(entity.getMainTitle());
        dto.setSubTitle(entity.getSubTitle());
        return dto;
    }

    public static HomepageTitle1 toEntity(HomepageTitle1DTO dto) {
        if (dto == null) return null;
        HomepageTitle1 entity = new HomepageTitle1();
        entity.setId(dto.getId());
        entity.setMainTitle(dto.getMainTitle());
        entity.setSubTitle(dto.getSubTitle());
        return entity;
    }
}