# Evals — Foundation

**Trạng thái:** Chưa chạy. Điền lệnh, môi trường, exit code, link CI/PR và ngày sau khi có code.

| Kiểm chứng | Kỳ vọng | Bằng chứng |
|---|---|---|
| Fresh checkout + Compose | API, worker, DB, Mailpit khởi động theo README | TODO |
| `GET /health/live` với DB hoạt động | 200 | TODO |
| `GET /health/ready` với DB hoạt động | 200 | TODO |
| Tắt DB rồi gọi hai health endpoint | live 200, ready 503; response/log không lộ secret | TODO |
| Migration trên DB mới và chạy lại | Thành công, schema khớp model E0 | TODO |
| CI format/build/test Spring Boot và ReactJS | Các job xanh; lỗi giả định làm job đỏ | TODO |
| Secret scan + kiểm tra env example | Không có secret thật; startup fail rõ khi thiếu env | TODO |

Khi thất bại, tạo issue hoặc task sửa và chạy lại eval liên quan. Không chấm pass khi chưa có bằng chứng.

