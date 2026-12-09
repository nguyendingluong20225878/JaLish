# Prompt AI review độc lập — packet N5 Self-introduction

Dùng theo [ADR 0008](../../docs/adr/0008-ai-content-review-internal-stage.md) (**Accepted** 07/12/2026). Kết quả là “AI review”, không phải duyệt Publisher. Kết quả chỉ mở gate giai đoạn nội bộ (merge tài liệu nội dung, nhập DB thử), không mở learner thật.

## Cách chạy

1. Mở một **phiên mới** không có lịch sử soạn packet. Ưu tiên model hoặc nhà cung cấp khác với model đã soạn nháp (Claude). Không dán hội thoại soạn nháp, handoff hay evals vào phiên này.
2. Đính kèm hoặc dán toàn văn packet tại SHA cố định: [raw packet tại `8bf3756`](https://raw.githubusercontent.com/nguyendingluong20225878/JaLish/8bf37562efb2df5ddb7f89b41d0d8fd4031067a7/workstreams/011-e3-self-introduction/self-introduction-n5-r1-packet.md), blob `e87ff0a51d19b3bed59ec87992ccf17ebde33d03`. Nếu packet đổi, dùng SHA/blob mới và ghi lại.
3. Dán prompt bên dưới, không sửa.
4. Ghi vào PR #16 một comment gồm: model và phiên bản, ngày, SHA/blob, toàn văn kết quả. Content owner trả lời từng mục “Không đạt”/“Cần người quyết”: sửa hoặc giữ, kèm lý do.

## Prompt

```text
Bạn là người duyệt nội dung độc lập cho một ứng dụng học tiếng Nhật qua tiếng Anh (JA←EN).
Bạn KHÔNG phải tác giả. Mục tiêu của bạn là TÌM LỖI, không xác nhận cho tác giả. Không khen.
Nếu không chắc, ghi "Cần người quyết" và nêu lý do; không đoán.

Tài liệu đính kèm là một "packet" (viết bằng tiếng Việt, nội dung học bằng tiếng Anh/Nhật) gồm:
một pair EN↔JA và một câu trắc nghiệm (MCQ) cho người mới học, nhãn "N5 đề xuất".

THỨ TỰ BẮT BUỘC:
Bước A — Chỉ đọc bảng learner copy ở §1 (title, objective, prompt, ba option, feedback)
và bảng trường pair ở §3. Tự trả lời các câu A1–A8 TRƯỚC khi đọc phần lý do biên tập.
Bước B — Sau đó mới đọc toàn bộ packet và trả lời B1–B6. Không chấp nhận lập luận của packet
chỉ vì nó được viết ra; chỉ đồng ý khi bạn tự kiểm được.

A1. Với prompt đã cho, option nào đúng? Có đúng một đáp án không? Có option nào cũng có thể đúng không?
A2. Từng option sai có tự nhiên trong một tình huống khác không? Mỗi option sai thể hiện lỗi gì?
A3. Prompt, title, objective hoặc hình thức option có gợi lộ đáp án không (độ dài, từ khóa, cấu trúc)?
A4. Feedback sau khi nộp có đúng nghĩa tiếng Nhật và tiếng Anh, đủ ngắn, không thừa không thiếu không?
A5. Pair: display EN ↔ display JA có cùng nghĩa trong ngữ cảnh không? Reading có đúng không?
A6. Pair: definition, usage note, context EN/JA và example có nhất quán với đúng MỘT sense không?
A7. Mọi chuỗi người học nhìn thấy (learner copy và trường pair) có phù hợp người mới học (mức N5) không?
    Chỉ ra từng từ hoặc kanji vượt mức.
A8. Có lỗi chính tả, dấu câu, khoảng trắng, nháy (' và ’) hay tiếng Việt lẫn vào nội dung học không?

B1. Lý do biên tập ở §1–§2 có đúng không? Có giới hạn nào packet chưa nêu?
B2. Điều kiện học trước và bước "Notice" đề xuất có hợp lý không? Câu mẫu Notice có tự nhiên không?
B3. Lemma nội bộ "I'm [name]" ↔ "[name]です", loại "expression": có phù hợp làm nhãn cho sense không?
B4. Provenance §4: mỗi thành phần có đủ trường; referenceNote mô tả nhất quán vai trò AI và nguồn tham khảo?
B5. Bảng "độ gần với nguồn": có câu nào có vẻ chép quá sát tài liệu tham khảo không?
B6. Nhãn "N5 đề xuất" có bị trình bày như chứng nhận hay khóa học hoàn chỉnh ở đâu không?

ĐỊNH DẠNG TRẢ LỜI (giữ nguyên tiêu đề, trả lời bằng tiếng Việt):
Model và phiên bản:
SHA/blob đã đọc:
Với từng mục A1–A8, B1–B6, một dòng:
  <mã> — Đạt | Không đạt | Cần người quyết — bằng chứng cụ thể (trích chuỗi) — đề xuất sửa nếu có
Tóm tắt:
  Pair: Đạt | Cần sửa | Từ chối
  Unit/MCQ: Đạt | Cần sửa | Từ chối
  Các thay đổi bắt buộc trước khi dùng (liệt kê, hoặc "Không có"):
  Giới hạn của bản review này (điều bạn không kiểm được):
```

## Content owner ký sau AI review

```text
AI review: <link comment trên PR #16>
Đã xử lý từng mục Không đạt/Cần người quyết: <mã — sửa/giữ — lý do>
SHA sau xử lý:
Xác nhận lại quyền cho thành phần đã sửa (nếu có):
Content owner: nguyendingluong20225878 — ngày:
Ghi chú: AI review không thay Publisher người thật trước khi mời learner thật.
```
