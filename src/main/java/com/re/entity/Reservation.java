package com.re.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    // Số lượng tạm giữ
    @Column(name = "reserved_quantity", nullable = false)
    private Integer reservedQuantity;

    // PENDING -> PAID / EXPIRED / CANCELLED
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ReservationStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // Thời điểm hết hạn giữ hàng (createdAt + 15 phút)
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    public enum ReservationStatus {
        PENDING,    // Đang tạm giữ
        PAID,       // Đã thanh toán thành công
        EXPIRED,    // Hết hạn, đã hoàn kho
        CANCELLED   // Khách hủy, đã hoàn kho
    }
}
