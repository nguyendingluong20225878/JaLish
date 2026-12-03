# Evals

Bộ kiểm chứng xuyên workstream: `smoke-demo.ps1`, `smoke-auth.ps1`, `check-repo-secrets.mjs` và fixture test của gate. Script outage nằm tại workstream 002/003. Evals và giới hạn của từng lát cắt nằm trong `workstreams/*/evals.md`.

Chạy credential gate từ gốc repo: `node --test evals/check-repo-secrets.test.mjs`, rồi `node evals/check-repo-secrets.mjs`. Gate chỉ quét file Git đang theo dõi, nhận diện file môi trường riêng/private key và một số định dạng token. Kết quả pass không chứng minh toàn bộ lịch sử hoặc secret không có định dạng nhận diện đều sạch.

