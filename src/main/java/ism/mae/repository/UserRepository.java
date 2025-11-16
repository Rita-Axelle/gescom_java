package ism.mae.repository;

import ism.mae.entity.User;
import java.util.Optional;

public interface UserRepository {
    Optional<User> findByLoginAndPassword(String login, String password);
}