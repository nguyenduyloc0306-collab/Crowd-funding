# Nền tảng gọi vốn cộng đồng SparkHub (星火计划), phần Frontend

> 🔗 **Dự án liên quan:** [Liên kết kho mã nguồn Backend SparkHub](../sparkhub)

Dự án này là ứng dụng phía client của nền tảng gọi vốn cộng đồng SparkHub, được xây dựng bằng bộ công nghệ frontend hiện đại Vue 3 + Vite + Element Plus, nhằm mang lại trải nghiệm người dùng mượt mà với hiệu năng cao.

## 🛠️ Tổng quan công nghệ

- **Framework chính**: Vue 3 (Composition API)
- **Công cụ build**: Vite
- **Thư viện thành phần UI**: Element Plus
- **Quản lý trạng thái**: Pinia (kèm plugin lưu trữ bền vững)
- **Ngôn ngữ**: TypeScript
- **Thư viện gửi request**: Axios

## ✨ Điểm nổi bật và thiết kế bảo mật

- **Thống nhất giao diện và phong cách**: Sử dụng các biến CSS tùy chỉnh trong `global.css` để định nghĩa màu thương hiệu (xanh ngọc tràn đầy sức sống) và ghi đè toàn bộ màu chủ đề của Element Plus, đảm bảo giao diện chuyên nghiệp và nhất quán về thị giác.
- **Quản lý trạng thái tập trung**: Sử dụng Pinia để quản lý trạng thái xác thực người dùng (`token`, `userInfo`) và số thông báo chưa đọc (`unreadCount`), đồng thời dùng plugin lưu trữ bền vững để tránh mất trạng thái khi tải lại trang.
- **Bảo vệ route**: Thông qua hook `beforeEach` của Vue Router, thực hiện kiểm tra quyền dựa trên trạng thái trong Pinia, ngăn chặn chặt chẽ người dùng không có quyền truy cập các route được bảo vệ như trang quản trị (`/admin`) hoặc trang cá nhân (`/profile`), và hướng dẫn họ đăng nhập.
- **Xử lý API thống nhất**: Instance Axios được đóng gói sẽ tự động đính kèm JWT Token vào header của request, đồng thời chặn và xử lý tập trung các mã lỗi do backend trả về. Ví dụ, khi gặp lỗi 401, hệ thống tự động xóa Token cục bộ và chuyển hướng đến trang đăng nhập.

## ⚙️ Cấu trúc thư mục chính

Dự án tuân theo cấu trúc chuẩn của Vue CLI / Vite, logic nghiệp vụ cốt lõi nằm trong thư mục `src/`:

```plaintext
sparkhub-frontend/
├── src/
│   ├── api/          # Đóng gói tất cả API của backend (auth.ts, project.ts, ...)
│   │   └── types/    # Định nghĩa DTO (đối tượng truyền dữ liệu) bằng TypeScript
│   ├── components/   # Component dùng chung và component nghiệp vụ (CommentItem.vue, ProjectForm.vue)
│   ├── router/       # Cấu hình route và bộ bảo vệ quyền toàn cục (index.ts)
│   ├── stores/       # Các module quản lý trạng thái Pinia (user.ts)
│   ├── styles/       # Style toàn cục và định nghĩa màu chủ đề (global.css)
│   ├── utils/        # Hàm tiện ích (request.ts, format.ts)
│   └── views/        # Giao diện các trang
│       ├── admin/    # Các trang quản trị (AdminLayout.vue, AdminProjectsView.vue)
│       └── layout/   # Bố cục chính phía người dùng (LayoutView.vue)
└── ...
```

## 🚀 Hướng dẫn chạy dự án

Trước khi chạy frontend, hãy đảm bảo môi trường Node.js đã sẵn sàng và **dịch vụ API backend đã được khởi động** tại `http://localhost:8080`.

### 1. Yêu cầu môi trường

- Node.js: `^20.19.0` hoặc `>=22.12.0`

### 2. Cài đặt thư viện phụ thuộc

```bash
npm install
```

### 3. Chạy ở chế độ phát triển (hot reload)

Dịch vụ sẽ khởi động tại http://localhost:5173/.

```bash
npm run dev
```

### 4. Build gói production

```bash
npm run build
```

### 5. Kiểm tra chất lượng mã nguồn

```bash
npm run lint
```
