# Hướng dẫn chạy (Windows, PowerShell)

Mã gốc: https://github.com/pot-oie/sparkhub-platform (commit 1bcd30a, giấy phép MIT). Giữ file LICENSE và ghi nguồn trong báo cáo.

## Cần cài
JDK 21, Node.js 20.19+ hoặc 22.12+, Docker Desktop (đang chạy, "Engine running"), SSMS.

## 1. Biến môi trường (tại thư mục gốc dự án)
    $env:DB_PASSWORD = "MatKhauManh@2026"
    $env:JWT_SECRET  = "thay-bang-chuoi-ngau-nhien-dai-it-nhat-32-ky-tu"
`DB_PASSWORD` do bạn tự đặt (mật khẩu `sa`, từ 8 ký tự, đủ 3 trong 4 loại: hoa, thường, số, ký hiệu). Mở terminal mới thì đặt lại đúng giá trị cũ.

## 2. SQL Server và Redis
    docker compose up -d
Đợi khoảng 30 giây. Cổng 1433 đã bị SQL Server trên máy chiếm thì chạy `docker compose up -d redis` và dùng SQL Server đó.

## 3. Cơ sở dữ liệu
SSMS: server `localhost,1433`, user `sa`, chọn Trust server certificate. Chạy `mssql_schema.sql` rồi `mssql_data.sql`.

Tạo lại từ đầu (xóa toàn bộ database `sparkhub`):

    USE master;
    GO
    ALTER DATABASE sparkhub SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE sparkhub;

Sau đó chạy lại hai script, rồi xóa cache: `docker compose exec redis redis-cli FLUSHALL`.

## 4. Backend (terminal đã đặt biến ở bước 1)
    cd sparkhub
    .\mvnw.cmd spring-boot:run
Thành công khi thấy `Started SparkhubApplication`. Giữ terminal này mở.

## 5. Frontend (terminal mới)
    cd sparkhub-frontend
    npm install
    npm run dev
Mở đúng `http://localhost:5173` (CORS của backend chỉ cho phép địa chỉ này).

## Tài khoản mẫu (mật khẩu 123456)
`admin` (quản trị); `alice`, `bob`, `eve` (người tạo dự án); `charlie`, `dave` (người ủng hộ).

## Lỗi thường gặp
- `npm is not recognized`: cài Node.js (`winget install OpenJS.NodeJS.LTS`), mở lại VS Code.
- `npm.ps1 cannot be loaded`: `Set-ExecutionPolicy -Scope CurrentUser RemoteSigned`.
- `@tsconfig/node22 ... not found`: chạy `npm install`, rồi Restart TS Server.
- `failed to connect to the docker API`: mở Docker Desktop.
- `connection is broken` trong SSMS: kiểm tra `docker compose ps -a`, kết nối lại.
- "Lỗi mạng" trên web: backend chưa chạy, hoặc mở sai địa chỉ/cổng.

## Đã thay đổi so với bản gốc
- Chuyển sang SQL Server: driver, chuỗi kết nối, phương ngữ PageHelper, `WITH (UPDLOCK, ROWLOCK)`, `[user]`, `1/0`, bỏ bớt `ON DELETE CASCADE`.
- Tiền `DECIMAL(18,2)`; mật khẩu CSDL và khóa JWT đọc từ biến môi trường.
- `ProjectScheduler` đọc lại dự án có khóa trước khi đổi trạng thái.
- Việt hóa giao diện và dữ liệu mẫu (số tiền nhân 1000).
- `package-lock.json` trỏ về `registry.npmjs.org`.

## Còn thiếu
- Thông báo lỗi và thông báo mới do backend sinh ra còn tiếng Trung.
- Chưa có hoàn tiền, pre-order, cổng thanh toán sandbox thật (VNPAY mới ở sandbox), giao hàng, sổ cái.

## Thanh toán VNPAY-QR (sandbox)
1. Đăng ký merchant test tại https://sandbox.vnpayment.vn/devreg/ để nhận `vnp_TmnCode` và `vnp_HashSecret` qua email.
2. Trong terminal chạy backend: `$env:VNP_TMN_CODE="..."` và `$env:VNP_HASH_SECRET="..."`.
3. Không ghi HashSecret vào mã nguồn hay đưa lên Git.

Luồng: tạo đơn, `POST /api/payments/vnpay/{id}`, chuyển sang VNPAY, quay về `/return`, kiểm tra chữ ký, số tiền, trạng thái.
Trạng thái đơn 3 = đã trả tiền nhưng hết suất hoặc dự án đã đóng, cần hoàn tiền thủ công.
Demo xác nhận ở cả Return URL vì IPN không gọi tới được localhost; triển khai thật chỉ nên cập nhật đơn từ IPN.
