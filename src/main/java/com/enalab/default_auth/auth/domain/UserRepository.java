package com.enalab.default_auth.auth.domain;

import java.util.List;

public interface UserRepository {
    User save(User user);

    User findByUsername(String username);

    User findById(UserId userId);

    void addProfile(Profile profile);

    void removeProfile(Profile profile);

    List<User> findAll();
}
