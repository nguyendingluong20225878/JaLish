# Handoff — E3

Branch `codex/014-e3-self-introduction-plan`, [PR #11 draft](https://github.com/nguyendingluong20225878/JaLish/pull/11) xếp trên PR #10. PR này chỉ chuẩn bị prototype/contract; chưa có API/schema/activity E3 hoặc học liệu published. Chủ dự án đã chốt 1A/2A/3A và cho phép code thử trong PR draft; gate Publisher khác tác giả và Auth/kiến trúc reviewer độc lập chuyển sang **trước merge hoặc mời learner học thử**, chưa đạt. Xem `evals.md` cho lệnh và giới hạn.

Đã tạo prototype dev-only bấm được, kiểm AX/keyboard và screenshot ở 320/768/1280; đã sửa ví dụ làm lộ đáp án và khóa state lab khi submit chưa xác nhận. Build/tests web đạt. Docker daemon trước đây không có nên không có Auth/PG E2E local; zoom 200%, screen reader thật và kiểm người học vẫn mở. PR code đầu tiên được mở draft với PostgreSQL test; xem `plan.md`.

## Bổ sung 05/12/2026

Rà lại PR #11: prototype giờ hiển thị riêng `submitting`, ACK/mất ACK giả lập; retry giữ một attempt ID/đáp án, lượt mới xóa lựa chọn và tạo ID mới. Offline trước submit giữ lựa chọn. Thêm error state và copy nêu rõ mọi màn đều mô phỏng, không có Auth/content published. Ảnh mới và lệnh/exit trong `evals.md`. `npm test` 13/13, build và diff check exit 0; Docker vẫn exit 1. Không đánh dấu T001 Done vì chưa có UI reviewer, zoom 200%, screen reader hoặc thử với người học.

Ở lần rà prototype trước, ADR 0006 còn Proposed. Chủ dự án nay đã chốt 1A/2A/3A; xem mục bàn giao mới bên dưới. Chưa viết migration/API/activity trong PR này. PR #11 giữ draft.

CI của code commit `23c400e`: [run 47474591433](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47474591433) xanh 4/4. Head trước lượt cập nhật ADR là `26f9b30`: [run 47474855634](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47474855634) xanh 4/4; cả hai không xác nhận working tree tài liệu mới.

## Quyết định chủ dự án 05/12/2026 và việc chờ

- ADR 0006 đã nhận 1A: mở rộng Content CMS; Publisher duyệt Anh–Nhật khác tác giả revision, gồm unit/activity, đáp án, distractor, giải thích, provenance. Content owner là vai trò **Lead biên tập JA←EN**; chưa ghi cá nhân. Học liệu đầu tiên chỉ tự soạn có hồ sơ quyền; nguồn ngoài duyệt từng asset, thiếu bằng chứng/người duyệt thì draft.
- 2A: attempt practice mới commit tăng progress.version một lần; UI báo lưu sau ACK, retry cùng ID/payload không tăng thêm; không suy ra unit complete/mastery. 3A: attempt mới trên revision thu hồi trả 410 không ghi; attempt đã commit giữ audit/replay cho đúng learner.
- [Checklist reviewer](review-checklist.md) chưa có bằng chứng Content owner hoặc Auth/kiến trúc. Bước nhỏ kế tiếp: hai reviewer xác nhận hồ sơ/contract trước code; sau đó mở PR Content CMS một unit/một MCQ như `plan.md`. PR #11 giữ draft, không seed fixture thành published và không tự triển khai API/schema/activity E3.

## Điều chỉnh gate của chủ dự án 05/12/2026

Chủ dự án làm Content owner và lập trình viên cho N5 đầu. Được triển khai API/schema trong PR **draft riêng** với fixture test và PostgreSQL thật trước review độc lập. Publisher khác tác giả duyệt học liệu và reviewer kỹ thuật độc lập kiểm Auth/ownership, idempotency, `baseVersion`, race, rollback **trước merge hoặc mời người dùng đăng nhập học thử**; chưa có bằng chứng hai review. Tài liệu lịch sử phía trên phản ánh gate cũ ở thời điểm đó.

Ba repo [tham khảo](../../docs/research/reference-repos-audit.md) chỉ cho luồng/cấu trúc, không nhập học liệu/asset. Unit đầu JA←EN tự biên soạn, ghi tác giả, nguồn tham khảo và quyền từng thành phần; fixture test không trở thành published. Bước tiếp: PR Content CMS một unit/một MCQ revision với migration/OpenAPI/client DTO/PostgreSQL tests, chưa có learner attempt. Hoàn thiện N5 qua gate nội dung rồi lần lượt N4 → N3 → N2, biên soạn/duyệt riêng từng level.

## Triển khai thử trên branch riêng 05/12/2026

PR #11 head `28244e9` vẫn draft, [CI 47478737800](https://github.com/nguyendingluong20225878/JaLish/actions/runs/47478737800) 4/4. [PR #12 draft](https://github.com/nguyendingluong20225878/JaLish/pull/12) trên branch `codex/015-e3-content-cms` xếp trên head đó: V7 additive, CMS một unit/một MCQ revision, provenance từng thành phần, kiểm Editor/Publisher khác tác giả, pair published, draft isolation và published immutability. Có OpenAPI sinh từ controller và DTO web. `JALISH_LEARNING_LOCAL_PUBLISH_ENABLED` mặc định false; fixture chỉ ở test PostgreSQL, không seed hoặc learner GET/attempt/progress.

Local targeted PostgreSQL sau guard cuối 3/3, full backend 26/26 trước guard refinement cuối; `npm test` 13/13 và `tsc --noEmit` đạt. Secret scan staged và 38 link docs đạt. Xem `evals.md` cho lệnh/giới hạn. Chờ CI của SHA mới, PR draft và review độc lập. Bước code kế tiếp sau Content CMS là learner GET gắn Auth/profile rồi attempt/progress theo 2A/3A trong PR riêng; không tự bắt đầu học thử.
