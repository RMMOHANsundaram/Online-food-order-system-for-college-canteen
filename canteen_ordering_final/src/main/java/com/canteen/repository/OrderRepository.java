package com.canteen.repository;

import com.canteen.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {
    List<Order> findByCanteenId(int canteenId);
    List<Order> findByCanteenIdAndOrderDate(int canteenId, String orderDate);
    Optional<Order> findByPickupCodeIgnoreCase(String pickupCode);
    List<Order> findByRollNoIgnoreCaseOrderByOrderDateDescOrderTimeDesc(String rollNo);
    List<Order> findByCanteenIdAndOrderDateBetweenOrderByOrderDateAscOrderTimeAsc(int canteenId, String fromDate, String toDate);
    List<Order> findAllByOrderByOrderDateDescOrderTimeDesc();
    List<Order> findByOrderDateBetweenOrderByOrderDateAscOrderTimeAsc(String fromDate, String toDate);
}
