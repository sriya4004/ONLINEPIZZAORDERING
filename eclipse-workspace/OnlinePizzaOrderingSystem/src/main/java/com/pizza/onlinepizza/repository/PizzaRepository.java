package com.pizza.onlinepizza.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.pizza.onlinepizza.entity.Pizza;

public interface PizzaRepository extends JpaRepository<Pizza, Integer> {

}