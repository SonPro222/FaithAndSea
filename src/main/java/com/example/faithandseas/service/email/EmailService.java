package com.example.faithandseas.service.email;


import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException; // [MỚI] Nhớ import cái này

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Async
    public void sendReplyNotification(String toEmail, String userNameReply, String contentReply) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            // [SỬA ĐOẠN NÀY]
            // Tham số 1: Email thật của anh
            // Tham số 2: Tên hiển thị anh muốn người ta thấy (Cái này là cái anh cần nè)
            helper.setFrom("lehoangson11041996@gmail.com", "Faith & Sea - Thông Báo");

            helper.setTo(toEmail);
            helper.setSubject("🔔 Có phản hồi mới về bình luận của bạn");

            String htmlMsg = "<div style='font-family: Arial, sans-serif; color: #333;'>"
                    + "<h2 style='color: #0052cc;'>Faith & Sea Art Gallery</h2>"
                    + "<p>Xin chào,</p>"
                    + "<p><strong>" + userNameReply + "</strong> vừa trả lời bình luận của bạn:</p>"
                    + "<div style='background-color: #f5f5f5; border-left: 4px solid #0052cc; padding: 15px; margin: 15px 0; font-style: italic;'>"
                    + "\"" + contentReply + "\""
                    + "</div>"
                    + "<p>Truy cập website để tham gia thảo luận ngay.</p>"
                    + "<hr style='border: none; border-top: 1px solid #eee;' />"
                    + "<small style='color: #888;'>Đây là email tự động, vui lòng không trả lời trực tiếp email này.</small>"
                    + "</div>";

            helper.setText(htmlMsg, true);
            mailSender.send(message);
            System.out.println("Đã gửi email cho: " + toEmail);

        } catch (MessagingException | UnsupportedEncodingException e) {
            // [LƯU Ý] Thêm UnsupportedEncodingException vào catch
            System.err.println("Lỗi gửi email: " + e.getMessage());
        }
    }
}