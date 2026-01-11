package com.example.faithandseas.service;

import com.example.faithandseas.dto.CommentDTO;
import com.example.faithandseas.entity.Comment;
import com.example.faithandseas.entity.User;
import com.example.faithandseas.mapper.CommentMapper;
import com.example.faithandseas.repo.CommentRepository;
import com.example.faithandseas.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final UserRepository userRepository;

    private static final String TYPE_ARTWORK = "ARTWORK";

    @Override
    @Transactional
    public CommentDTO addComment(CommentDTO dto) {
        // 1. Kiểm tra User
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));

        // 2. CHẶN NẾU BỊ BLOCKED: Yêu cầu quan trọng từ Admin
        if ("BLOCKED".equals(user.getStatus())) {
            throw new RuntimeException("Tài khoản của bạn đã bị khóa chức năng bình luận.");
        }

        // 3. Chuyển đổi và lưu
        Comment entity = CommentMapper.toEntity(dto, user);
        entity.setCreatedAt(LocalDateTime.now());

        Comment savedComment = commentRepository.save(entity);
        return CommentMapper.toDTO(savedComment);
    }

    @Override
    public List<CommentDTO> getCommentsByArtwork(Long artworkId) {
        return commentRepository.findAllByTargetIdAndTargetTypeOrderByCreatedAtDesc(artworkId, TYPE_ARTWORK)
                .stream()
                .map(CommentMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional
    public void deleteComment(Long commentId, Long userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Bình luận không tồn tại"));

        // Kiểm tra quyền: Phải là chủ nhân bình luận mới được xóa
        if (!comment.getUser().getId().equals(userId)) {
            throw new RuntimeException(" bạn không có quyền xóa bình luận này.");
        }

        commentRepository.delete(comment);
    }
}