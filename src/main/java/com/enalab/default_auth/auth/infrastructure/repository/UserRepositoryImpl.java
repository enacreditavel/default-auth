package com.enalab.default_auth.auth.infrastructure.repository;

import com.enalab.default_auth.auth.domain.Profile;
import com.enalab.default_auth.auth.domain.User;
import com.enalab.default_auth.auth.domain.UserId;
import com.enalab.default_auth.auth.domain.UserRepository;
import com.enalab.default_auth.auth.infrastructure.exception.UserByIdNotFoundException;
import com.enalab.default_auth.auth.infrastructure.exception.UserByUsernameNotFoundException;
import com.enalab.default_auth.auth.infrastructure.persistence.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@RequiredArgsConstructor
@Repository
public class UserRepositoryImpl implements UserRepository {

    private final UserCrudRepository userCrudRepository;

    @Override
    public User save(User user) {
        var userEntity = UserEntity.from(user);
        var saved = userCrudRepository.save(userEntity);
        return saved.toDomain();
    }

    @Override
    public User findByUsername(String username) {
        return userCrudRepository.findByUsername(username).map(UserEntity::toDomain)
                .orElseThrow(() -> new UserByUsernameNotFoundException(username));
    }

    @Override
    public User findById(UserId userId) {
        return userCrudRepository.findById(userId.id()).map(UserEntity::toDomain)
                .orElseThrow(() -> new UserByIdNotFoundException(userId.id().toString()));
    }

    @Override
    public void addProfile(Profile profile) {

    }

    @Override
    public void removeProfile(Profile profile) {

    }

    @Override
    public List<User> findAll() {
        return userCrudRepository.findAll().stream().map(UserEntity::toDomain).toList();
    }
}
