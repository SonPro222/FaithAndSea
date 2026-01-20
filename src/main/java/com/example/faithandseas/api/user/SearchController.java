package com.example.faithandseas.api.user;


import com.example.faithandseas.dto.GlobalSearchDTO;
import com.example.faithandseas.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
//@CrossOrigin(origins = "http://localhost:8080") // Hoặc domain frontend của anh
public class SearchController {

    private final SearchService searchService;

    /**
     * API Tìm kiếm tổng hợp
     * URL: GET /api/search?keyword=biển
     */
    @GetMapping
    public ResponseEntity<List<GlobalSearchDTO>> search(@RequestParam(name = "keyword", required = false) String keyword) {
        List<GlobalSearchDTO> results = searchService.searchAll(keyword);
        System.out.println(">>> Đang tìm kiếm từ khóa: " + keyword);
        System.out.println(">>> Tìm thấy: " + results.size() + " kết quả.");
        return ResponseEntity.ok(results);
    }
}