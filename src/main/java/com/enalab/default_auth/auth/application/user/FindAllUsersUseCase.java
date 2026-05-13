package com.enalab.default_auth.auth.application.user;

import com.enalab.default_auth.auth.application.user.output.UserCompleteOutput;
import com.enalab.default_auth.auth.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class FindAllUsersUseCase {
    private final UserRepository userRepository;

    public List<UserCompleteOutput> execute() {
        return userRepository.findAll().stream().map(UserCompleteOutput::from).toList();
    }
}
