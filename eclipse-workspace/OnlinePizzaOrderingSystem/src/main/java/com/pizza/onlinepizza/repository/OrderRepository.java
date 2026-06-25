package com.pizza.onlinepizza.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.pizza.onlinepizza.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Integer> {

}