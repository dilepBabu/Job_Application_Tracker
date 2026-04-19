package com.example.Job.Application.Tracker.repository;

import com.example.Job.Application.Tracker.entity.User;
import jdk.jfr.Registered;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {

    Optional<User> findByEmail(String email);


    boolean existsByEmail(String email);
}
