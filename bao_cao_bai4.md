# Báo cáo Bài 4: Quản lý Giỏ hàng tạm & Đồng bộ Kho

## Phần 1: Phân tích & Đề xuất

### Phân tích I/O

- **Đầu vào**: `productId`, `quantity` (checkout) | `reservationId` (thanh toán/hủy)
- **Đầu ra**: Reservation trạng thái `PENDING` → `PAID` / `EXPIRED` / `CANCELLED`
- **Ràng buộc**: Giữ hàng tối đa 15 phút, hết hạn → tự động hoàn kho

### Giải pháp 1: Transaction ngắn + Trạng thái Pending

- Checkout: mở transaction → trừ kho → tạo reservation PENDING → commit ngay
- Thanh toán: kiểm tra hạn → chuyển PAID → commit
- Hủy/Hết hạn: hoàn kho → chuyển CANCELLED/EXPIRED → commit

### Giải pháp 2: Scheduled Task quét hoàn kho

- `@Scheduled` chạy mỗi 60 giây
- Quét reservation PENDING có `expiresAt < now()` → hoàn kho → chuyển EXPIRED

### Xử lý bẫy dữ liệu

- SP bị xóa khỏi danh mục khi hoàn kho → chỉ chuyển trạng thái, không hoàn kho
- Session timeout → Scheduled Task tự xử lý khi hết 15 phút

---

## Phần 2: So sánh & Lựa chọn

| Tiêu chí | GP1: Transaction + Pending | GP2: Scheduled Task |
|----------|---------------------------|---------------------|
| Tốc độ | Nhanh, transaction ngắn | Trễ ≤ 60s khi hoàn kho |
| An toàn dữ liệu | Cao | Cao |
| Tài nguyên | Thấp | Thấp |
| Độ phức tạp | Đơn giản | Cần quản lý Scheduler |

**Chốt**: Kết hợp cả 2 — Transaction ngắn tránh deadlock + Scheduled Task tự động hoàn kho đơn hết hạn.

---

## Phần 3: Thiết kế

### Sơ đồ luồng

```
[Checkout] → [Kiểm tra tồn kho]
               ↓ Đủ              ↓ Không đủ
         [Trừ kho + Tạo          [Báo lỗi]
          Reservation PENDING]
               ↓
      [Chờ thanh toán ≤ 15 phút]
       ↓                    ↓
  [Thanh toán]         [Hết hạn / Hủy]
       ↓                    ↓
  [→ PAID]            [SP còn active?]
                       ↓ Có       ↓ Không
                  [Hoàn kho]  [Không hoàn]
                  [→ EXPIRED/ [→ EXPIRED/
                   CANCELLED]  CANCELLED]
```
