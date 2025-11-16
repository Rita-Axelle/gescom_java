package ism.mae.service;

import ism.mae.entity.User;
import java.util.Optional;

public interface UserService {
    Optional<User> authenticate(String login, String password);
}