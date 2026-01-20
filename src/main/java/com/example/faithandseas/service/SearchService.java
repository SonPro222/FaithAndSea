package com.example.faithandseas.service;

import com.example.faithandseas.dto.GlobalSearchDTO;
import java.util.List;

public interface SearchService {
    List<GlobalSearchDTO> searchAll(String keyword);
}