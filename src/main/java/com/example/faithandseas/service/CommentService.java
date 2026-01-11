package com.example.faithandseas.service;

import com.example.faithandseas.dto.CommentDTO;

import java.util.List;

public interface CommentService {
    CommentDTO addComment(CommentDTO dto);
    List<CommentDTO> getCommentsByArtwork(Long artworkId);
    void deleteComment(Long commentId, Long userId);
}
