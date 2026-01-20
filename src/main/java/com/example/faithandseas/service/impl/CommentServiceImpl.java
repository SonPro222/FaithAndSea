package com.example.faithandseas.service.impl;

import com.example.faithandseas.dto.CommentDTO;
import com.example.faithandseas.entity.Comment;
import com.example.faithandseas.entity.User;
import com.example.faithandseas.mapper.CommentMapper;
import com.example.faithandseas.repo.CommentRepository;
import com.example.faithandseas.repo.UserRepository;
import com.example.faithandseas.service.CommentService;
import com.example.faithandseas.service.email.EmailService;
import com.example.faithandseas.util.SensitiveWordFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final SensitiveWordFilter sensitiveWordFilter;
    private static final String TYPE_ARTWORK = "ARTWORK";
    private final EmailService emailService;

    @Override
    @Transactional
    public CommentDTO addComment(CommentDTO dto) {
        if (sensitiveWordFilter.containsBadWord(dto.getContent())) {
            throw new RuntimeException("Bình luận chứa từ ngữ không phù hợp hoặc vi phạm tiêu chuẩn cộng đồng.");
        }
        // 1. Kiểm tra User
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));

        if ("BLOCKED".equals(user.getStatus())) {
            throw new RuntimeException("Tài khoản của bạn đã bị khóa chức năng bình luận.");
        }

        // 2. TÌM COMMENT CHA (Nếu có parentId)
        Comment parentComment = null;
        if (dto.getParentId() != null) {
            parentComment = commentRepository.findById(dto.getParentId())
                    .orElseThrow(() -> new RuntimeException("Bình luận cha không tồn tại"));
        }

        // 3. Chuyển đổi và lưu (Truyền parentComment vào đây)
        Comment entity = CommentMapper.toEntity(dto, user, parentComment);
        entity.setCreatedAt(LocalDateTime.now());

        Comment savedComment = commentRepository.save(entity);

        // [MỚI] LOGIC GỬI EMAIL THÔNG BÁO
        // ========================================================
        if (parentComment != null) {
            // Lấy email của người đã viết comment cha
            String parentEmail = parentComment.getUser().getEmail();

            // Không gửi nếu tự mình trả lời mình (User A reply User A)
            if (!parentEmail.equals(user.getEmail())) {
                emailService.sendReplyNotification(
                        parentEmail,       // Gửi cho ai (Cha)
                        user.getFullName(), // Ai vừa trả lời (Con)
                        dto.getContent()    // Nội dung trả lời
                );
            }
        }
        return CommentMapper.toDTO(savedComment);
    }

    @Override
    public List<CommentDTO> getCommentsByArtwork(Long artworkId) {
        // 1. Lấy tất cả comment từ DB (Sắp xếp cũ nhất lên trước để hiển thị đúng dòng thời gian)
        // Lưu ý: Nên để ASC (tăng dần) thì hội thoại đọc mới xuôi.
        List<Comment> allComments = commentRepository.findAllByTargetIdAndTargetTypeOrderByCreatedAtDesc(artworkId, TYPE_ARTWORK);

        // 2. Chuyển đổi sang DTO
        List<CommentDTO> allDTOs = allComments.stream().map(CommentMapper::toDTO).toList();

        // 3. [SỬA ĐỔI QUAN TRỌNG]
        // Trả về luông danh sách phẳng (Flat List), KHÔNG cần gom nhóm cha-con ở đây.
        // Để Frontend (VueJS) tự dùng hàm getChildren() để lọc.
        return allDTOs;
    }
//    @Override
//    public List<CommentDTO> getCommentsByArtwork(Long artworkId) {
//        // Lấy tất cả comment của Artwork (cả cha và con)
//        List<Comment> allComments = commentRepository.findAllByTargetIdAndTargetTypeOrderByCreatedAtDesc(artworkId, TYPE_ARTWORK);
//
//        // Chuyển đổi sang DTO
//        List<CommentDTO> allDTOs = allComments.stream().map(CommentMapper::toDTO).toList();
//
//        // LOGIC SẮP XẾP CÂY (PARENT - CHILD)
//        List<CommentDTO> rootComments = new ArrayList<>();
//        Map<Long, CommentDTO> map = new HashMap<>();
//
//        // Đưa tất cả vào Map để dễ tìm kiếm
//        for (CommentDTO c : allDTOs) {
//            map.put(c.getId(), c);
//        }
//
//        // Duyệt lại để gom con vào cha
//        for (CommentDTO c : allDTOs) {
//            if (c.getParentId() == null) {
//                // Đây là comment gốc
//                rootComments.add(c);
//            } else {
//                // Đây là reply -> Tìm cha và add vào list replies của cha
//                CommentDTO parent = map.get(c.getParentId());
//                if (parent != null) {
//                    parent.getReplies().add(c);
//                }
//            }
//        }
//
//        // Vì list gốc đang sort DESC (Mới nhất lên đầu),
//        // nhưng Replies thường muốn sort ASC (Cũ nhất lên đầu để đọc theo thứ tự thời gian)
//        // đoạn này tùy chọn, nếu muốn đảo ngược list con thì làm ở đây.
//
//        return rootComments; // Chỉ trả về list cha (đã chứa con bên trong)
//    }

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