# Phân tích kỹ thuật: Phân loại Log Level và Quản lý Transaction

### 1. Phân loại Log Level trong hệ thống Thanh Toán
Việc xả rác log (spam log) khiến hệ thống giám sát bị nhiễu. Phân loại chuẩn xác giúp Dev/Ops thiết lập cảnh báo đúng người, đúng thời điểm:
* **INFO (Thành công/Vết truy cập):** Ghi nhận dòng chảy bình thường của hệ thống (Ví dụ: Thanh toán thành công). Không cần ai phải can thiệp.
* **WARN (Lỗi nghiệp vụ - Business Error):** Lỗi do người dùng thao tác sai (Ví dụ: Trả tiền cho đơn của người khác, tài khoản không đủ tiền, đơn đã thanh toán rồi). Hệ thống vẫn sống khỏe, code không lỗi, chỉ là luồng dữ liệu bị chặn lại theo quy tắc kinh doanh. Mức độ này dùng để thống kê hành vi khách hàng, Dev không cần thức dậy giữa đêm để sửa.
* **ERROR (Lỗi hệ thống - System Error):** Lỗi xuất phát từ hạ tầng hoặc code (Ví dụ: Đứt cáp DB, NullPointerException). Bắt buộc in kèm Stack Trace. Mức độ này sẽ kích hoạt Alert (SMS/Email) để Dev lập tức vào sửa chữa.

### 2. Ý nghĩa của @Transactional trong Thanh toán
Trong hàm thanh toán, ta có 2 hành động thay đổi Database: Trừ tiền (`UserAccount`) và Cập nhật trạng thái đơn (`Order`).
* Nếu trừ tiền xong mà server sập trước khi cập nhật đơn thành `PAID`, khách hàng sẽ mất tiền oan.
* `@Transactional` đảm bảo tính **ACID** (Tính toàn vẹn). Nó biến 2 thao tác trên thành một khối thống nhất (Transaction). Nếu có bất kỳ `RuntimeException` nào ném ra ở giữa chừng, toàn bộ các lệnh ghi trước đó sẽ bị **Rollback** (hoàn tác) về trạng thái ban đầu, bảo vệ an toàn tài chính cho hệ thống.