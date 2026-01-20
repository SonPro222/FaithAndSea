package com.example.faithandseas.util;


import org.springframework.stereotype.Component;
import java.util.Arrays;
import java.util.List;

@Component
public class SensitiveWordFilter {
    private String normalize(String text) {
        return text.toLowerCase()
                .replaceAll("[^a-zàáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễ"
                        + "ìíịỉĩòóọỏõôồốộổỗơờớợởỡ"
                        + "ùúụủũưừứựửữỳýỵỷỹđ ]", "")
                .replaceAll("\\s+", " ")
                .trim();
    }

    // Danh sách từ cấm (Em có thể thêm nhiều hơn tùy ý)
    // Lưu ý: Nên viết thường toàn bộ để dễ so sánh
    private static final List<String> BAD_WORDS = List.of(
            "dm", "đm", "vcl", "cc","vl","nc",

            "ngu", "chó", "rác", "phế", "xấu","xấu vl","fu","lồn","cứt","cut",
            "Như Cứt",
            "Như cut",
            "xấu vãi",
            "như lồn",
            "như cặc",
            "óc chó",
            "súc vật",
            "fuck you",
            "xấu vl",
            "chết đi",
            "lừa đảo",
            "bảo đụ bò"
    );


    public boolean containsBadWord(String content) {
        if (content == null || content.isEmpty()) {
            return false;
        }

        // 1. Chuyển về chữ thường để so sánh không phân biệt hoa thường
        String lowerContent = content.toLowerCase();

        // 2. Duyệt qua danh sách từ cấm
        for (String word : BAD_WORDS) {
            // Cách đơn giản nhất: Kiểm tra chuỗi con
            // Lưu ý: Cách này có thể bắt nhầm (ví dụ: "cúc" trong "hoa cúc" nếu từ cấm là "cuc")
            // Để chính xác hơn có thể dùng Regex, nhưng tạm thời cách này là đủ dùng
            if (lowerContent.contains(word)) {
                return true; // Phát hiện từ cấm
            }
        }
        return false; // Sạch
    }
}