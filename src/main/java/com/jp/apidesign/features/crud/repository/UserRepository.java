package com.jp.apidesign.features.crud.repository;

import com.jp.apidesign.features.crud.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
