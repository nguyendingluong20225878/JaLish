# Plan

1. Tách `ProfileEditor` nhỏ trong feature auth, nhận profile từ Workspace; tránh thay đổi API/schema.
2. Thêm form hai direction, level nullable, timezone, goal; ACK, stale và unconfirmed-save states. Cập nhật Auth API helper nếu cần refresh 401.
3. Test component cho null/version, ACK, stale/network/reload; chạy web test/build, scanner/diff, xem UI thật ở các kích thước và ghi giới hạn.
4. PR draft xếp trên #9; CI đúng SHA, handoff review UI/accessibility độc lập.
