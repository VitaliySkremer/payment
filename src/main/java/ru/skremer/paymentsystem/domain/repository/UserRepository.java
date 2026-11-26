package ru.skremer.paymentsystem.domain.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.skremer.paymentsystem.domain.entity.UserEntity;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    @EntityGraph(value = "payments")
    @Query("SELECT u FROM UserEntity u")
    List<UserEntity> findAllWithUsers();

    boolean existsByEmailIgnoreCase(String email);
}
