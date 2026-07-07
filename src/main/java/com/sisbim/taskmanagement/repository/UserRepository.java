package com.sisbim.taskmanagement.repository;

import com.sisbim.taskmanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}