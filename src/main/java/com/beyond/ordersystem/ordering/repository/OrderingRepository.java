package com.beyond.ordersystem.ordering.repository;

import com.beyond.ordersystem.ordering.domain.Ordering;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderingRepository extends JpaRepository<Ordering, Long> {
    List<Ordering> findByMember_EmailOrderByIdDesc(String email);
}
