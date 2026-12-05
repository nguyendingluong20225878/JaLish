# JaLish — Đối chiếu ba repository tham khảo

Ngày rà soát: 18/11/2026. Phạm vi bằng chứng: README và cây thư mục công khai của ba repository, đối chiếu với tài liệu quyền sử dụng của nguồn học liệu được nêu. Chưa clone/chạy code và chưa kiểm tra toàn bộ file seed; vì vậy kết luận về nguồn không được nêu trong README là **chưa xác minh**, không phải khẳng định repo không có dữ liệu hay quyền sử dụng.

## 1. Kết luận để đưa vào JaLish

| Nguồn | Có thể áp dụng cho JaLish | Điều chỉnh bắt buộc | Chưa đưa vào pilot/MVP |
|---|---|---|---|
| [NihongoSekai](https://github.com/LuongFu/SWRT_D11-RT01_Nihongo_Sekai) | Cấu trúc khóa học → bài → quiz, theo dõi tiến độ, vai trò learner/editor/admin và duyệt nội dung. README mô tả khóa có mục tiêu và tiến độ video/quiz. | JaLish tổ chức theo Program→Level→Unit→Lesson→Activity; tiến độ theo kỹ năng và chiều học. Dùng source/license/version cho từng học liệu. | Marketplace khóa học, giỏ hàng, thanh toán, partner class/Google Meet, đánh giá khóa học, Google Calendar và chatbot chung. |
| [AppHocTiengNhat](https://github.com/nguyenkyanh2003/AppHocTIengNhat) | Vòng học bài theo tình huống → luyện → ôn thẻ đến hạn → xem tiến độ; từ/kanji/ngữ pháp gắn bài; bài tập có giải thích; quy trình import có dry-run, upsert, kiểm xung đột; cache đọc offline. | Viết lại nội dung EN↔JA theo đúng sense, không dùng nghĩa/giải thích tiếng Việt. SRS hai chiều có idempotency và chống tranh chấp. Phân biệt cache đọc với đồng bộ kết quả học. | CSV giáo trình, video/script MEXT, đề JLPT, bảng xếp hạng/nhóm học và offline ghi lượt ôn cho đến khi có bằng chứng quyền dùng, contract và nhu cầu. |
| [Oboe](https://github.com/OboeProjectTeam/OboeProject) | Tra cứu từ/kanji, flashcard, CMS, quản lý người dùng và ý tưởng AI tạo quiz có người kiểm duyệt. README cho thấy frontend/backend tách rõ. | API, schema và AI phải bám cặp nghĩa hai ngôn ngữ và nội dung đã duyệt; AI không được sửa catalog hay quyết định mastery. | Forum/chat, premium/payment, hạ tầng WAF/autoscaling/WebSocket và dịch tự động không kiểm chứng. |

**Quyết định:** dùng ba repo để học **pattern và tiêu chí sản phẩm**, không sao chép stack hoặc nhập học liệu của họ. Stack JaLish đã chốt trong [ADR 0001](../adr/0001-stack-and-platform.md). Các tính năng được chọn phù hợp với `product-learning-spec.md` P0–P3; không thêm module chỉ vì repo tham khảo có sẵn.

## 2. Kiểm tra nguồn dữ liệu và quyền sử dụng

### NihongoSekai

[README](https://github.com/LuongFu/SWRT_D11-RT01_Nihongo_Sekai) mô tả khóa học, video, quiz, lớp trực tiếp, tiến độ; cây thư mục có `Data`, `Migrations`, `Models`, `wwwroot`. README chỉ hướng dẫn chạy migration/seed dữ liệu mẫu, **không nêu rõ nguồn, giấy phép của bài học/video/quiz**. Cây thư mục gốc công khai không hiển thị `LICENSE`. Nếu tác giả/đội dự án cấp quyền riêng cho JaLish thì cần lưu giấy phép hoặc xác nhận bằng văn bản, đồng thời kiểm tra asset bên thứ ba trước khi nhập. Quyền với code và quyền với video/học liệu là hai vấn đề riêng.

### AppHocTiengNhat

[README — kho từ vựng và video](https://github.com/nguyenkyanh2003/AppHocTIengNhat) nêu CSV N5/N4 dựa trên *Minna no Nihongo I/II*, N3–N1 dựa trên *Mimikara Oboeru Goi*; dữ liệu có nghĩa tiếng Việt, âm Hán Việt và các chỉnh sửa đi kèm. Repo cũng nêu 40 bài/160 video theo *つながるひろがる にほんごでのくらし* của MEXT, kèm lời thoại/bản dịch tiếng Việt; video gốc không commit vào Git. [FAQ chính thức của MEXT](https://tsunagarujp.mext.go.jp/faq) nói video của site không được tải xuống để sử dụng ngoài site; họ cho phép liên kết tới trang. Vì vậy **không nhập CSV giáo trình hoặc tải/lưu lại video/script** vào JaLish chỉ từ việc repo công khai; cần quyền từ chủ sở hữu tương ứng nếu muốn dùng. Tình huống học như tự giới thiệu/đi tàu có thể lấy làm ý tưởng chung và viết lại từ đầu.

Repo không hiển thị `LICENSE` ở thư mục gốc được thấy trong lần rà soát. [GitHub giải thích](https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/customizing-your-repository/licensing-a-repository) repository công khai không đồng nghĩa người khác được phép sao chép/phân phối code khi thiếu license. Vì vậy JaLish triển khai lại pattern import/learning loop bằng code riêng.

### Oboe

[README](https://github.com/OboeProjectTeam/OboeProject) mô tả từ điển N5–N1, flashcard, AI quiz, CMS và có file [MIT LICENSE](https://github.com/OboeProjectTeam/OboeProject/blob/main/LICENSE). MIT là bằng chứng quyền tái sử dụng **phần code do tác giả có quyền cấp** theo điều kiện license; không tự chứng minh quyền tái phân phối dữ liệu từ điển, ví dụ, ảnh, audio hoặc dữ liệu bên thứ ba. README không liệt kê provenance/giấy phép cho kho từ điển N5–N1 và nội dung học. Do đó không nhập dữ liệu từ Oboe vào JaLish nếu chưa truy ra nguồn gốc và điều kiện của từng bộ dữ liệu. AI quiz của họ là gợi ý chức năng, không phải đảm bảo độ chính xác học thuật.

## 3. Nguồn dữ liệu thay thế cho JaLish

1. **Biên soạn unit/bài/giải thích/đáp án bởi JaLish** theo ma trận mục tiêu đã duyệt. Mỗi cặp là hai sense trong ngữ cảnh, người tạo và người duyệt khác nhau.
2. Dùng [JMdict/EDRDG](https://www.edrdg.org/edrdg/newlic.html) làm nguồn ứng viên từ/reading/English gloss theo giấy phép và attribution của họ; không coi gloss là bản dịch đúng cho mọi câu.
3. Dùng [Tatoeba](https://en.wiki.tatoeba.org/articles/show/using-the-tatoeba-corpus) làm ứng viên câu ví dụ có attribution; kiểm tra [license của từng audio](https://tatoeba.org/en/downloads) riêng. Câu vẫn phải được biên tập viên kiểm tra naturalness và nghĩa.
4. Có thể thử [OpenJLPT](https://github.com/evanclan/OpenJLPT) trong **content spike** vì repo công bố nguồn và license CC BY-SA 4.0 theo field, nhưng phải xác minh `NOTICE.md`, điều kiện share-alike, version nguồn và chất lượng sample trước khi nhập. Level N5–N1 trong các dataset cộng đồng là xấp xỉ, không phải danh sách JLPT chính thức.
5. Audio bài học: tự thu với quyền sử dụng rõ hoặc chọn TTS có điều khoản phân phối phù hợp; lưu metadata voice/provider/license/consent, transcript và checksum. Không tái sử dụng audio từ ba repo mặc định.

Mọi record nhập có `source_id`, URL/commit hoặc release, tác giả, license, attribution, loại quyền (text/audio/code), ngày kiểm, checksum, transform, reviewer và trạng thái `candidate → reviewed → approved → published/rejected`. Import mặc định `dry-run`, báo trùng/xung đột và không overwrite revision đã xuất bản. Nếu không xác minh được quyền hoặc nghĩa trong ngữ cảnh, record ở `candidate/rejected`, không hiện cho learner.

## 4. Việc cần làm trước prototype và content pilot

- Lập **ma trận tính năng** của một unit N5: lesson theo tình huống, vocab/grammar/kanji gắn ngữ cảnh, đọc, nghe, bài luyện, unit check, SRS hai chiều và tiến độ. Dùng bảng §1 làm ranh giới khi thiết kế UI.
- Tạo 1 bộ dữ liệu mẫu **do JaLish tự biên soạn** cho unit "Self-introduction" (ví dụ 10–15 cặp, 1–2 điểm ngữ pháp, một đoạn đọc, một audio/transcript, bài luyện và đáp án). Đây là fixture prototype, chưa công bố như học liệu được duyệt.
- Làm content spike riêng: thử import 20 ứng viên từ JMdict/Tatoeba/OpenJLPT, ghi provenance và số mục bị loại vì sai nghĩa/reading/license. Kết quả spike quyết định pipeline thật; không nạp thẳng 500 mục.
- Với mỗi pattern lấy cảm hứng từ repo, ghi `nguồn tham khảo → hành vi JaLish → khác biệt → acceptance test`. Chỉ hiện trong backlog khi gắn được với một mục tiêu học.

## 5. Mức độ chắc chắn

Các tính năng và nguồn AppHocTiengNhat ở trên lấy từ README công khai. Với NihongoSekai và Oboe, dữ liệu gốc không có provenance đầy đủ trong tài liệu công khai đã đọc; vì vậy kết luận về khả năng nhập dữ liệu là **chưa đủ bằng chứng**. Một lần review code/seed sâu hơn có thể làm rõ thêm nhưng không thay thế xác nhận quyền sử dụng của chủ sở hữu nội dung.
