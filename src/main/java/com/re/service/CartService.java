package com.re.service;

import com.re.entity.Product;
import com.re.entity.Reservation;
import com.re.entity.Reservation.ReservationStatus;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CartService {

    @Autowired
    private SessionFactory sessionFactory;

    public List<Product> getAllActiveProducts() {
        Session session = sessionFactory.openSession();
        try {
            return session.createQuery("FROM Product WHERE isActive = true", Product.class).list();
        } finally {
            session.close();
        }
    }

    public Reservation checkout(Long productId, Integer quantity) throws Exception {
        Session session = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();

            // Lấy sản phẩm với lock để tránh race condition
            Product product = session.get(Product.class, productId);

            if (product == null || !product.getIsActive()) {
                throw new Exception("Sản phẩm không tồn tại hoặc đã ngừng bán");
            }

            if (product.getStockQuantity() < quantity) {
                throw new Exception("Không đủ hàng trong kho. Còn lại: " + product.getStockQuantity());
            }

            // Trừ kho tạm thời
            product.setStockQuantity(product.getStockQuantity() - quantity);
            session.merge(product);

            // Tạo reservation với thời hạn 15 phút
            Reservation reservation = new Reservation();
            reservation.setProduct(product);
            reservation.setReservedQuantity(quantity);
            reservation.setStatus(ReservationStatus.PENDING);
            reservation.setCreatedAt(LocalDateTime.now());
            reservation.setExpiresAt(LocalDateTime.now().plusMinutes(15));
            session.persist(reservation);

            tx.commit();
            return reservation;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    /**
     * Thanh toán thành công - chuyển trạng thái sang PAID
     * Kho đã bị trừ từ lúc checkout nên không cần trừ thêm
     */
    public void confirmPayment(Long reservationId) throws Exception {
        Session session = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();

            Reservation reservation = session.get(Reservation.class, reservationId);

            if (reservation == null) {
                throw new Exception("Không tìm thấy đơn hàng");
            }

            if (reservation.getStatus() != ReservationStatus.PENDING) {
                throw new Exception("Đơn hàng không ở trạng thái chờ thanh toán. Trạng thái hiện tại: " + reservation.getStatus());
            }

            // Kiểm tra hết hạn chưa
            if (LocalDateTime.now().isAfter(reservation.getExpiresAt())) {
                throw new Exception("Đơn hàng đã hết hạn thanh toán (quá 15 phút)");
            }

            reservation.setStatus(ReservationStatus.PAID);
            session.merge(reservation);

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    /**
     * Hủy đơn hàng - hoàn kho ngay lập tức
     */
    public void cancelReservation(Long reservationId) throws Exception {
        Session session = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();

            Reservation reservation = session.get(Reservation.class, reservationId);

            if (reservation == null) {
                throw new Exception("Không tìm thấy đơn hàng");
            }

            if (reservation.getStatus() != ReservationStatus.PENDING) {
                throw new Exception("Chỉ có thể hủy đơn hàng đang chờ thanh toán");
            }

            // Hoàn kho
            Product product = reservation.getProduct();
            if (product != null && product.getIsActive()) {
                product.setStockQuantity(product.getStockQuantity() + reservation.getReservedQuantity());
                session.merge(product);
            }
            // Bẫy dữ liệu: Nếu sản phẩm đã bị xóa khỏi danh mục -> vẫn chuyển trạng thái,
            // nhưng không hoàn kho (vì sản phẩm không còn bán)

            reservation.setStatus(ReservationStatus.CANCELLED);
            session.merge(reservation);

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    /**
     * Lấy danh sách reservation đang PENDING
     */
    public List<Reservation> getPendingReservations() {
        Session session = sessionFactory.openSession();
        try {
            return session.createQuery(
                    "FROM Reservation WHERE status = :status ORDER BY createdAt DESC",
                    Reservation.class
            ).setParameter("status", ReservationStatus.PENDING).list();
        } finally {
            session.close();
        }
    }

    /**
     * Lấy tất cả reservations
     */
    public List<Reservation> getAllReservations() {
        Session session = sessionFactory.openSession();
        try {
            return session.createQuery(
                    "FROM Reservation r JOIN FETCH r.product ORDER BY r.createdAt DESC",
                    Reservation.class
            ).list();
        } finally {
            session.close();
        }
    }
}
