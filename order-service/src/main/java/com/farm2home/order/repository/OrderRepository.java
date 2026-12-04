package com.farm2home.order.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.farm2home.order.entity.CustomerOrder;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {

	List<CustomerOrder> findByPhoneOrderByCreatedAtDesc(String phone);

	List<CustomerOrder> findAllByOrderByCreatedAtDesc();
}
