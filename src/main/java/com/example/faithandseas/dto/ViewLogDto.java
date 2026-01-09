package com.example.faithandseas.dto;
import lombok.*;
import java.time.LocalDateTime;
@Data
public class ViewLogDTO {
    private Long id;
    private String targetType;
    private Long targetId;
    private String ipAddress;
    private LocalDateTime viewedAt;
}