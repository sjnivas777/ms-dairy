package com.msdairy.repository;

import com.msdairy.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByPhone(String phone);
    Optional<User> findByEmailOrPhone(String email, String phone);
    Optional<User> findByResetToken(String token);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
    List<User> findByRole_Name(String roleName);
    @Query("SELECT COUNT(u) FROM User u WHERE u.role.name='ROLE_CUSTOMER'")
    long countCustomers();
}
