package ism.mae.service.impl;

import ism.mae.entity.User;
import ism.mae.repository.UserRepository;
import ism.mae.service.UserService;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    
    private final UserRepository userRepository;

    @Override
    public Optional<User> authenticate(String login, String password) {
        return userRepository.findByLoginAndPassword(login, password);
    }
}