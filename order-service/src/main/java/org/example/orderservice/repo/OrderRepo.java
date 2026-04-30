package org.example.orderservice.repo;

import org.aspectj.weaver.ast.Or;
import org.example.orderservice.models.Item;
import org.example.orderservice.models.Order;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepo  extends JpaRepository<Order, Long> {

    List<Order> getOrdersByUserId(UUID userId);

    @Query("""
                SELECT Order FROM Order WHERE id IN :ids
            """)
    List<Order> getOrdersById(List<Long> ids);

    Optional<Order> getOrderById(Long id);
}
