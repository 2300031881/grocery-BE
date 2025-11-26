package com.example.bigbasket.repository;

import com.example.bigbasket.model.Cart;
import com.example.bigbasket.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {
    Optional<Cart> findByUser(User user);
}
