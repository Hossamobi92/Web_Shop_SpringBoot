package com.projekt.repository;


import com.projekt.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// JbaRebository geben uns = save , findAll, delete, findById

public interface UserRepository extends JpaRepository<User,Long> {
    Optional<User> findByUsername(String username);

}
