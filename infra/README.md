# Infrastructure

Sẽ chứa Docker Compose local, cấu hình CI và hạ tầng triển khai. Secret thật luôn nằm ngoài Git. E0 chỉ dựng local/CI; production cần ADR sizing và runbook.

## Auth local

Tạo `infra/.env` từ `.env.example`, rồi tạo `JALISH_OUTBOX_KEY` bằng 32 byte ngẫu nhiên mã hóa base64. File `.env` được Git bỏ qua. Chạy `pwsh -File infra/start-demo.ps1`; Mailpit ở `http://localhost:8025`, web/API ở `http://localhost:5173`. Chạy `pwsh -File evals/smoke-auth.ps1` để kiểm register → Mailpit → verify → login → refresh/reuse → logout bằng email `example.invalid`.

Compose dùng khóa RSA sinh trong tiến trình và tắt cờ Secure của refresh cookie chỉ cho localhost HTTP. Restart API làm access JWT cũ hết hiệu lực; refresh cookie vẫn cấp JWT mới. Không dùng cấu hình này cho HTTPS/production. Production cần private/public key ngoài repo, outbox key ổn định, provider email và quy trình cấp role đã duyệt. Publication API mặc định tắt ngoài Compose local.

