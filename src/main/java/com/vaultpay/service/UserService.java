
package com.vaultpay.service;

import java.util.List;

import com.vaultpay.entity.User;

public interface UserService {

    User registerUser(User user);

    User getUserById(Long userId);

    User getUserByEmail(String email);

    List<User> getAllUsers();

    User updateUser(Long userId, User user);

    void deleteUser(Long userId);
}
