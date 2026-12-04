# Plan

1. Ghi contract và eval trước code; không sửa migration V2 đã phát hành.
2. Thêm V6 CHECK, validation service, request DTO có OpenAPI annotations và client union.
3. Test PostgreSQL/MockMvc và OpenAPI, chạy Maven/web/gate liên quan, ghi lệnh và CI đúng SHA.
4. PR draft xếp trên PR #8, handoff review và bước xử lý legacy rows.
