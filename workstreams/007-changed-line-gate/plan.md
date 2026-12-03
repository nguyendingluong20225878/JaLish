# Plan

1. Ghi hiện trạng workflow và phép đối chiếu thực tế trên branch.
2. Sửa job đầu tiên của CI: checkout đủ history, xác định range theo event, chạy `git diff --check`, thông báo cách sửa; bỏ bước no-op trong frontend.
3. Kiểm range trên branch và thử negative case trong Git repo tạm; chạy credential gate và staged diff check.
4. Ghi exit code, phạm vi và giới hạn; giữ task chưa Done đến khi có CI/PR và review.

Rollback: hoàn nguyên workflow và file workstream 007; không có migration hay dữ liệu.
