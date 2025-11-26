package com.example.bigbasket.repository;

import com.example.bigbasket.model.Address;
import com.example.bigbasket.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findByUser(User user);
}
