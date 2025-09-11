package com.jp.apidesign.features.crud.service;


import com.jp.apidesign.features.crud.entity.User;
import com.jp.apidesign.features.crud.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(User user) {
        return userRepository.save(user);
    }
}
