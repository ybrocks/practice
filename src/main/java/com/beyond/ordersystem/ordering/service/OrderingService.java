package com.beyond.ordersystem.ordering.service;

import com.beyond.ordersystem.member.domain.Member;
import com.beyond.ordersystem.member.repository.MemberRepository;
import com.beyond.ordersystem.ordering.domain.OrderItem;
import com.beyond.ordersystem.ordering.domain.Ordering;
import com.beyond.ordersystem.ordering.domain.OrderingStatus;
import com.beyond.ordersystem.ordering.dto.OrderItemCreateDto;
import com.beyond.ordersystem.ordering.dto.OrderingListDto;
import com.beyond.ordersystem.ordering.repository.OrderingRepository;
import com.beyond.ordersystem.product.domain.Product;
import com.beyond.ordersystem.product.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OrderingService {

    private final OrderingRepository orderingRepository;
    private final MemberRepository memberRepository;
    private final ProductRepository productRepository;

    public OrderingService(OrderingRepository orderingRepository, MemberRepository memberRepository, ProductRepository productRepository) {
        this.orderingRepository = orderingRepository;
        this.memberRepository = memberRepository;
        this.productRepository = productRepository;
    }

    // 1) 주문생성 (USER)
    public void createOrder(String email, List<OrderItemCreateDto> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("order items is required");
        }

        Member member = memberRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("member not found"));

        Ordering ordering = Ordering.builder()
                .member(member)
                .status(OrderingStatus.CREATED)
                .totalPrice(0L)
                .build();

        long total = 0L;

        for (OrderItemCreateDto dto : items) {
            Product product = productRepository.findById(dto.getProductId())
                    .orElseThrow(() -> new EntityNotFoundException("product not found"));

            int count = dto.getProductCount();
            product.decreaseStock(count);

            OrderItem item = OrderItem.builder()
                    .ordering(ordering)
                    .product(product)
                    .orderPrice(product.getPrice())
                    .productCount(count)
                    .build();

            ordering.addOrderItem(item);
            total += product.getPrice() * count;
        }

        ordering.setTotalPrice(total);
        orderingRepository.save(ordering);
    }

    // 2) 주문목록 (ADMIN)
    @Transactional(readOnly = true)
    public List<OrderingListDto> findAll() {
        return orderingRepository.findAll().stream()
                .map(OrderingListDto::fromEntity)
                .toList();
    }

    // 3) 내 주문목록 (USER)
    @Transactional(readOnly = true)
    public List<OrderingListDto> findMyOrders(String email) {
        return orderingRepository.findByMember_EmailOrderByIdDesc(email).stream()
                .map(OrderingListDto::fromEntity)
                .toList();
    }
}
