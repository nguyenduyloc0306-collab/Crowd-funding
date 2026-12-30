# Chạy đồ án (SQL Server)

Mã gốc: https://github.com/pot-oie/sparkhub-platform (commit 1bcd30a, giấy phép MIT, giữ file LICENSE và ghi nguồn trong báo cáo).

Cần: JDK 17 trở lên, Maven (hoặc mvnw), Node.js, Docker.

1. Đặt biến môi trường `DB_PASSWORD` (mật khẩu mạnh) và `JWT_SECRET` (chuỗi ngẫu nhiên từ 32 ký tự) ở cả terminal chạy Docker và backend.
2. `docker compose up -d`
3. Trong SSMS hoặc Azure Data Studio, chạy `mssql_schema.sql` rồi `mssql_data.sql`.
4. Backend: `cd sparkhub` rồi `mvn spring-boot:run` (cổng 8080).
5. Frontend: `cd sparkhub-frontend`, `npm install`, `npm run dev`.

## Đã đổi so với bản gốc
- Driver và chuỗi kết nối SQL Server, phương ngữ PageHelper `sqlserver2012`.
- `FOR UPDATE` thành `WITH (UPDLOCK, ROWLOCK)`; `user` thành `[user]`; `true/false` thành `1/0`.
- Tiền `DECIMAL(18,2)` (bản gốc `DECIMAL(10,2)` chỉ tới 99.999.999,99).
- Mật khẩu CSDL và khóa JWT đọc từ biến môi trường.
- Bỏ một số `ON DELETE CASCADE` vì SQL Server cấm nhiều đường cascade.

## Còn thiếu so với bản đồ án
- Chưa hoàn tiền khi dự án thất bại (`ProjectScheduler` chỉ đổi trạng thái và gửi thông báo, chạy mỗi giờ).
- Chưa có pre-order, cổng thanh toán sandbox (đang là thanh toán giả lập), giao hàng, sổ cái.
- Giao diện đã Việt hóa; thông báo lỗi và thông báo hệ thống từ backend, cùng dữ liệu mẫu, còn tiếng Trung.

## Sửa thêm
`ProjectScheduler` đọc lại dự án bằng `findProjectByIdForUpdate` trước khi đổi trạng thái, tránh ghi đè `current_amount` bằng giá trị cũ.
