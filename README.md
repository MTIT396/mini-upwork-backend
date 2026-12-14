# 📌 Mini-Upwork

## 📖 Giới Thiệu

Mini-Upwork là nền tảng freelance marketplace thu nhỏ, mô phỏng quy trình làm việc thực tế giữa **Client** và **Freelancer**: đăng việc, ứng tuyển, ký hợp đồng, bàn giao sản phẩm, thanh toán và đánh giá uy tín. Dự án được xây dựng theo kiến trúc module hóa, giúp sinh viên thực hành phát triển backend theo hướng nghiệp vụ thực tế.

---

## 🚀 Công Nghệ Sử Dụng

| Thành phần | Công nghệ |
|---|---|
| Ngôn ngữ | Java 21 |
| Framework | Spring Boot, Spring Security |
| Cơ sở dữ liệu | PostgreSQL |
| API | RESTful API |
| Auth | JWT (Bearer Token), Role-based Access Control |
| File Storage | Local / S3 |
| Containerization | Docker |
| Testing | Postman, Integration Test |

---

## 📌 Các Tính Năng Backend Chính

### 1️⃣ Identity & Access Management

- Đăng ký, đăng nhập, refresh token, logout.
- Phân quyền theo Roles (Admin, Client, Freelancer).
- Kiểm tra quyền sở hữu tài nguyên với mọi API ghi dữ liệu.

### 2️⃣ User Profile & Skills

- Client Profile và Freelancer Profile cho cùng một tài khoản.
- Quản lý kỹ năng Freelancer: proficiency level, years of experience.
- Skill inactive không được phép thêm mới.

### 3️⃣ Job Management

- Tạo, cập nhật, publish, đóng, hủy job.
- Tìm kiếm theo keyword, category, skill, budget, currency.
- Quản lý vòng đời job: `DRAFT → OPEN → IN_PROGRESS → COMPLETED`.

### 4️⃣ Proposal Management

- Freelancer gửi, rút đơn ứng tuyển.
- Client accept/reject proposal.
- Khi accept, hệ thống tự động tạo Contract trong cùng transaction.

### 5️⃣ Contract & Milestone Management

- Contract tự động sinh từ proposal được chấp nhận.
- Quản lý milestone theo từng giai đoạn công việc.
- Ràng buộc: tổng milestone không vượt quá giá trị hợp đồng.

### 6️⃣ Work Delivery & Submission

- Freelancer nộp sản phẩm theo milestone (versioned, bất biến lịch sử).
- Client approve hoặc yêu cầu revision.
- Upload/xóa file đính kèm submission.

### 7️⃣ Payment Management

- Phân biệt rõ `payments` (nghĩa vụ thanh toán) và `payment_transactions` (giao dịch thực tế).
- Xử lý idempotency, callback từ payment provider (webhook có xác thực chữ ký).
- Không tin trạng thái thanh toán do client gửi lên.

### 8️⃣ Review & Reputation

- Đánh giá chéo giữa Client và Freelancer sau khi contract COMPLETED.
- Rating 1–5, mỗi user chỉ đánh giá đối phương một lần cho mỗi contract.
- Reviewer được lấy từ JWT, không nhận từ request body.

---

## 📜 Cài Đặt & Chạy Dự Án

### 📌 Yêu cầu hệ thống

- Java 21
- Maven / Gradle
- Docker & Docker Compose
- PostgreSQL

### 🚀 Các bước chạy

```bash
# 1. Clone dự án
git clone <repository-url>
cd mini-upwork

# 2. Cấu hình database trong application.yml
#    (hoặc dùng file .env nếu có)

# 3. Khởi động PostgreSQL (nếu dùng Docker)
docker-compose up -d postgres

# 4. Build và chạy ứng dụng
./mvnw spring-boot:run

# Hoặc build jar
./mvnw clean package
java -jar target/mini-upwork.jar
```

### 📌 Base URL

```text
http://localhost:8080/api/v1
```

### 📌 Cấu trúc module triển khai

```text
Phase 1 – Foundation
├── Identity & Access Management
├── User Profile
└── Skills & Categories

Phase 2 – Marketplace Core
├── Job Management
├── Proposal Management
└── Contract Management

Phase 3 – Work Execution
├── Milestone Management
├── Submission Management
└── Payment Management

Phase 4 – Trust & Completion
├── Review & Reputation
├── Dashboard & Statistics
└── Testing & Optimization
```

---

## 📄 License

Dự án phục vụ mục đích học tập.
