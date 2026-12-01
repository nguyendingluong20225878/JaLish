# Evals — Harness baseline

| Gate | Kỳ vọng | Bằng chứng |
|---|---|---|
| ArchUnit trong Maven | Bốn rule pass; test được Surefire phát hiện | 30/11/2026: `mvn -B -q -Dtest=ArchitectureTest test` exit 0; Surefire 4/4. Sau khi mở rộng package cấm, chạy lại trong full test ở dưới. |
| PostgreSQL integration | Các test cũ pass, gồm idempotency, baseVersion, ownership, rollback | 30/11/2026: `mvn -B -q test` exit 0 trên embedded PostgreSQL thật; Surefire `DemoSlicePostgresTest` 8/8 (7 test cũ + health 200), `ArchitectureTest` 4/4, `HealthControllerTest` 1/1; tổng 13, lỗi/failure/skipped 0. Chạy bằng JDK 23.0.1, Java target 21. |
| Health HTTP | Live 200; ready 200 với DB đang chạy; live 200 và ready 503 khi DB dừng; response không lộ chi tiết DB | 30/11/2026: MockMvc + PostgreSQL kiểm live/ready 200; unit test mô phỏng probe ném lỗi kiểm live độc lập, ready 503. 01/12/2026: kiểm HTTP qua Compose với PostgreSQL thật đang chạy/dừng/khởi động lại; kết quả chi tiết bên dưới. |
| Package | Jar build được | 30/11/2026: `mvn -B -q -DskipTests package` exit 0. |
| Diff | `git diff --check` không lỗi whitespace; file mới được quét riêng | 30/11/2026: `git diff --check` exit 0 (chỉ warning CRLF của `.gitignore` có trước); quét trailing whitespace trên file mới không có match. Repo đang có nhiều thay đổi chưa commit từ trước; lệnh Git không kiểm file untracked, nên đã quét riêng. |
| Remote CI | Backend job chạy cả ArchUnit và PostgreSQL test | Chưa có run; không đánh dấu pass |
| Readiness outage ≤ 5 giây | API trực tiếp và web proxy trả đúng 503/body; lỗi timeout/sai contract trả exit khác 0; DB được phục hồi | 01/12/2026: harness chạy trước/sau thay đổi cấu hình. Trước: exit 1, API 30.025 giây, proxy 30.009 giây. Sau: exit 0, API 2.006 giây, proxy 2.005 giây. Thử timeout 1 giây: exit 1 với curl 28; DB được phục hồi. Chi tiết bên dưới. |

Lệnh chạy từ thư mục `backend`: `mvn -B -q -Dtest=ArchitectureTest test`, rồi `mvn -B -q test`. Trên máy này Maven nằm trong `.tools/apache-maven-3.9.9/bin/mvn.cmd` nếu chưa có trong PATH. Remote CI vẫn chưa chạy; các gate UI/người học của workstream 001 và Foundation không được đánh dấu đạt bởi workstream này.

## Kiểm tra HTTP khi dừng PostgreSQL — 01/12/2026

Chạy từ gốc repo trên Docker Desktop 29.8.0. Ban đầu Docker Engine chưa chạy (`docker compose -f infra/compose.yaml ps` exit 1, không kết nối được Linux engine); khởi động Docker Desktop, sau đó `docker info --format '{{.ServerVersion}}'` trả `29.8.0`, exit 0. `docker compose -f infra/compose.yaml up --build -d` exit 0, build API/web và chạy db/api/web; Compose báo db `healthy`. HTTP đi qua cổng web `127.0.0.1:5173` tới API.

| Trạng thái | Lệnh | Kết quả |
|---|---|---|
| DB đang chạy | `Invoke-WebRequest -Uri 'http://127.0.0.1:5173/health/live' -SkipHttpErrorCheck` và tương tự `/health/ready` | HTTP 200 `{"status":"live"}`; HTTP 200 `{"status":"ready"}`; lệnh kiểm exit 0. |
| Dừng DB | `docker compose -f infra/compose.yaml stop db`; `docker compose -f infra/compose.yaml ps -a` | Stop exit 0; db `Exited (0)`, api/web vẫn `Up`. |
| DB đã dừng | Cùng hai request HTTP; `/health/ready` được gọi lại với `-TimeoutSec 60` và `$ErrorActionPreference='Stop'` | `/health/live`: HTTP 200 `{"status":"live"}`. `/health/ready`: HTTP 503 `{"status":"not_ready"}`, lệnh kiểm lại exit 0 sau khi xác nhận status/body. Không lộ chuỗi kết nối hay exception. |
| Phục hồi | `docker compose -f infra/compose.yaml start db`; gọi lại hai endpoint; `docker compose -f infra/compose.yaml ps` | Start exit 0; db `Up (healthy)`, api/web `Up`; live 200 `{"status":"live"}`, ready 200 `{"status":"ready"}`; lệnh xác nhận exit 0. DB đang chạy khi kết thúc kiểm tra. |

Giới hạn của phép thử thủ công ban đầu: request `/health/ready` đầu tiên khi DB dừng bị `HttpClient.Timeout` ở 15 giây; script PowerShell thử lần đầu vẫn exit 0 vì lỗi không được nâng thành terminating error và đã in lại response cũ. Kết quả 503 ở trên lấy từ request độc lập với `-TimeoutSec 60` và kiểm tra status/body rõ ràng. Khi đó chưa có gate độ trễ; gate lặp lại được và bản sửa nằm ở phần tiếp theo. Phép thử chỉ dừng container PostgreSQL cục bộ; chưa kiểm mạng chập chờn, migration lỗi, replica hay remote CI. Không chạy lại bộ 13 test Maven trong lượt thử thủ công này; kết quả test ở bảng trên là từ 30/11/2026.

## Gate độ trễ và tác động lên request học/review — 01/12/2026

Thêm `check-readiness-outage.ps1` ở workstream 002. Chạy từ gốc repo bằng `pwsh -NoProfile -File workstreams/002-harness-baseline/check-readiness-outage.ps1` (mặc định ngưỡng 5.000 ms, curl timeout 45 giây). Script dùng cùng `curl` trong container web: `http://api:8080/health/ready` gọi API trực tiếp, `http://127.0.0.1/health/ready` đi qua Nginx. Mỗi phép đo xác nhận HTTP code, JSON body chỉ có `status` và thời gian `%{time_total}`; `total_ms` còn gồm `docker compose exec` từ Windows. Script kiểm live 200 khi DB dừng, trả exit 1 nếu timeout/sai response/vượt ngưỡng, và luôn chạy `docker compose start db` trong `finally`, đợi DB healthy rồi đợi cả hai đường ready 200. Không in cookie, password hoặc payload review.

| Lần chạy | API trực tiếp khi DB dừng | Qua web proxy khi DB dừng | Kết quả |
|---|---|---|---|
| Trước sửa, image API cũ | HTTP 503 `{"status":"not_ready"}`; `http_ms=30025`, `total_ms=30299` | HTTP 503 cùng body; `http_ms=30009`, `total_ms=30216` | Harness exit 1 do cả hai vượt 5.000 ms. Live 200 cả hai đường; DB healthy và ready 200 sau khởi động lại. Độ chờ nằm ở API/DB, không phải proxy. |
| Sau `spring.datasource.hikari.connection-timeout=2000`, image API build lại | HTTP 503 cùng body; `http_ms=2006`, `total_ms=2205` | HTTP 503 cùng body; `http_ms=2005`, `total_ms=2226` | Harness exit 0. Live 200 cả hai đường; DB healthy và ready 200 sau khởi động lại. Một lần sau sửa khác đo 2.011/2.006 giây, cũng exit 0. |
| Fault injection: `pwsh -NoProfile -File workstreams/002-harness-baseline/check-readiness-outage.ps1 -CurlTimeoutSec 1` | curl exit 28 sau khoảng 1.002 giây | curl exit 28 sau khoảng 1.001 giây | Harness exit 1 như mong đợi; `finally` khởi động DB và xác nhận cả hai đường ready 200. |

Sửa đổi nhỏ nhất được chọn: một thuộc tính Hikari `connection-timeout=2000` trong `backend/src/main/resources/application.properties`, giảm thời gian chờ lấy kết nối khi DB dừng; giữ nguyên HTTP contract và truy vấn readiness. Đây là cấu hình pool dùng chung, nên request học/review cũng chịu timeout 2 giây khi thiếu kết nối. `docker compose -f infra/compose.yaml up --build -d` exit 0 để đóng gói lại API bằng JDK 21. `..\.tools\apache-maven-3.9.9\bin\mvn.cmd -B -q test` từ `backend` exit 0 trên JDK 23.0.1: ArchitectureTest 4/4, DemoSlicePostgresTest 8/8, HealthControllerTest 1/1; tổng 13, errors/failures/skipped 0. `pwsh -NoProfile -File evals/smoke-demo.ps1` exit 0, gồm session/profile/unit/attempt/review retry/stale baseVersion qua Compose.

Kiểm thêm bằng `pwsh -NoProfile -File workstreams/002-harness-baseline/check-db-request-impact.ps1`: tạo dữ liệu demo không chứa PII, dừng DB, gọi GET unit, GET reviews và POST review cùng eventId, rồi phục hồi và retry. Lần đầu script exit 1 vì thử request học ngay khi DB vừa báo healthy nhưng API chưa ready; đã sửa script đợi `/health/ready` 200. Lần chạy sau exit 0: khi DB dừng, GET unit HTTP 500/49 ms, GET reviews HTTP 500/2.016 giây, POST review HTTP 500/2.015 giây; không có ACK giả. Sau phục hồi, GET unit 200, review cùng eventId được chấp nhận một lần, retry giữ nguyên version/dueAt. Smoke học/review sau các phép thử exit 0. HTTP 500 khi DB lỗi là hành vi hiện tại, chưa đáp ứng hướng dẫn 503 của `system-spec.md` §12; việc chuẩn hóa lỗi cần contract/test riêng, không được coi là đã giải quyết bởi thay đổi timeout.

Giới hạn: số đo là một máy Windows/Docker Desktop, một lần baseline và vài lần sau sửa, không phải P95 hoặc đo tải. Khi DB khởi động lại, `healthy` của PostgreSQL có thể đi trước `ready` của API vài giây; harness cho phép tối đa 30 giây phục hồi. Cấu hình 2 giây có thể làm request học/review fail sớm khi pool cạn dù DB vẫn chạy; chưa có load test để định lượng. Chưa thử mất mạng từng phần, migration lỗi hay remote CI. `git diff --check` exit 0 với warning CRLF có trước ở `.gitignore`; file mới được quét trailing whitespace, 0 match. Repository còn nhiều file untracked, nên `git diff --check` không bao phủ các file đó.
