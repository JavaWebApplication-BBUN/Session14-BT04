package com.re.scheduler;

import com.re.entity.Product;
import com.re.entity.Reservation;
import com.re.entity.Reservation.ReservationStatus;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ReservationCleanupTask {

    @Autowired
    private SessionFactory sessionFactory;

    @Scheduled(fixedRate = 60000)
    public void releaseExpiredReservations() {
        Session session = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();

            // Tìm tất cả reservation PENDING đã hết hạn
            List<Reservation> expiredList = session.createQuery(
                    "FROM Reservation WHERE status = :status AND expiresAt < :now",
                    Reservation.class
            ).setParameter("status", ReservationStatus.PENDING)
             .setParameter("now", LocalDateTime.now())
             .list();

            for (Reservation reservation : expiredList) {
                // Hoàn kho nếu sản phẩm vẫn còn trong danh mục
                Product product = reservation.getProduct();
                if (product != null && product.getIsActive()) {
                    product.setStockQuantity(product.getStockQuantity() + reservation.getReservedQuantity());
                    session.merge(product);
                }
                // Bẫy dữ liệu: Nếu product đã bị xóa hoặc ngừng bán
                // -> chỉ chuyển trạng thái, không hoàn kho

                reservation.setStatus(ReservationStatus.EXPIRED);
                session.merge(reservation);
            }

            tx.commit();

            if (!expiredList.isEmpty()) {
                System.out.println("[Scheduler] Đã hoàn kho " + expiredList.size() + " đơn hết hạn.");
            }
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.err.println("[Scheduler] Lỗi khi hoàn kho: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
