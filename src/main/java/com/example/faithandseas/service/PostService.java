package com.example.faithandseas.service;

import com.example.faithandseas.dto.PostDTO;

import java.util.List;

public interface PostService {
    List<PostDTO> getAllPosts();
    PostDTO getPostById(Long id);
    PostDTO createPost(PostDTO dto);
    PostDTO updatePost(Long id, PostDTO dto);
    void deletePost(Long id);
    List<PostDTO> getPostsByArtworkId(Long artworkId);
    // Hàm tìm kiếm theo yêu cầu của bạn
    List<PostDTO> search(String keyword);
}