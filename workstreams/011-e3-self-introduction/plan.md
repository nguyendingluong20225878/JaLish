# Plan — E3

1. PR chuẩn bị này: prototype không kết nối API, state inventory, contract đề xuất và ADR; browser screenshots/accessibility, web test/build. Không publish nội dung.
2. Sau khi ADR 0006 và học liệu đầu tiên được chủ sản phẩm/người biên tập duyệt: PR code nhỏ cho một unit, một `single_choice` activity. Migration mở rộng thêm bảng unit/activity revision và attempt/progress riêng (không động `demo_*`), FK tới `pair_revisions`, unique user/attempt; publish guard và rollback transaction. OpenAPI sinh từ route, TypeScript DTO/adapter và PostgreSQL tests đi **cùng PR**.
3. PR kế: nối Account thật → unit/activity web, retry ID bền trong phiên, result/review và browser E2E trên Auth/PostgreSQL thật. Nếu content chưa được duyệt, test fixture chỉ trong môi trường test và UI nói rõ chưa phát hành.

Migration chỉ thêm bảng/constraint, không xóa dữ liệu; rollback code giữ schema mở rộng, không đảo migration đã có attempt. Không triển khai khi PR #10 chưa đủ Auth/UI review và môi trường thử thật.

## PR code đầu tiên, phạm vi nhỏ

Một `GET` unit và `POST` attempt cho một MCQ đã duyệt, không có audio, checkpoint tổng unit, FSRS hoặc lesson catalog tổng quát. Acceptance quan sát được: learner đúng direction thấy unit published với không đáp án; submit đúng/sai nhận kết quả sau commit; retry cùng ID không tăng progress; khác payload/stale trả 409; user khác không đọc được; DB lỗi giữa hai ghi rollback; draft/retired không xuất hiện. Evals: PostgreSQL Testcontainers/migration restart, OpenAPI response/DTO contract, browser smoke sau khi có UI, secret scan.
