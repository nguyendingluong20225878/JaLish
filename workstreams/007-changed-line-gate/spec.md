# Spec — Changed-line check

Workflow checkout với `fetch-depth: 0` tại job `credential-gate` hiện có (thêm changed-line check vào cùng job, giữ tên status check). Với event `pull_request`, dùng `git diff --check "origin/$BASE_REF...HEAD"`; với event `push`, dùng `git diff --check "$BEFORE_SHA..HEAD"`. Nếu `BEFORE_SHA` toàn số 0 (push đầu tiên), lấy empty tree hash từ Git để so sánh. Event/base được truyền qua environment variables, không ghép thẳng expression GitHub vào shell.

`git diff --check` trả nonzero cho trailing whitespace hoặc conflict markers trong patch. CI in thông báo sửa lỗi sau khi Git đã in file/dòng. Job backend/frontend/Compose phụ thuộc gate này. Không dùng `git diff --check` không có range trên checkout sạch.
