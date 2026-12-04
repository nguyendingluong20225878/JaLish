# Spec — Profile level và timezone

Profile API dùng `null` cho trình độ chưa biết; chuỗi `"unknown"`, chuỗi rỗng và giá trị enum khác bị từ chối. Hai level độc lập. Timezone là tên trong Java TZDB (`ZoneId.getAvailableZoneIds`), không nhận offset tùy ý hoặc chuỗi trống. Version/ownership/CSRF giữ nguyên.

Migration V6 thêm CHECK level dạng `NOT VALID`: PostgreSQL kiểm bản ghi mới/được cập nhật nhưng không chặn startup do dữ liệu cũ. Trước production phải đếm, xử lý có phê duyệt và `VALIDATE CONSTRAINT` sau khi sạch; không tự sửa dữ liệu.

OpenAPI request schema ghi enum/nullable ở API DTO; application DTO vẫn là chuỗi để không phụ thuộc Springdoc. Client TypeScript thu hẹp union. Không thay đổi response shape/status hợp lệ.
