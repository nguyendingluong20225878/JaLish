# Spec — Credential gate

`node evals/check-repo-secrets.mjs` quét `git ls-files` từ gốc repo. File `.env` và `.env.*` đang theo dõi bị chặn, trừ `.env.example`. Các tên private key phổ biến và PEM private key trong nội dung bị chặn. Một số định dạng token phổ biến được nhận diện bằng regex; khi báo lỗi chỉ in loại, đường dẫn và dòng, không in chuỗi khớp.

Không quét file chưa theo dõi, lịch sử Git, remote secret store hay chuỗi không có định dạng nhận diện. Vì vậy gate này bổ sung cho review/secret scan chuyên dụng trước phát hành, không thay thế chúng.

CI chạy script và bài kiểm tra fixture bằng Node 22.14.0. Không cần mạng hoặc package mới. Exit 0 khi không có phát hiện, exit 1 khi có phát hiện hoặc không đọc được file theo dõi.
