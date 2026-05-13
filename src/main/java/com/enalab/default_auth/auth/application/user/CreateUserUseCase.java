package com.enalab.default_auth.auth.application.user;

import com.enalab.default_auth.auth.application.user.input.CreateUserInput;
import com.enalab.default_auth.auth.application.user.output.UserOutput;
import com.enalab.default_auth.auth.domain.User;
import com.enalab.default_auth.auth.domain.UserId;
import com.enalab.default_auth.auth.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@RequiredArgsConstructor
@Service
public class CreateUserUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserOutput execute(CreateUserInput input) {
        var user = User.builder()
                .userId(UserId.generate())
                .username(input.username())
                .email(input.email())
                .password(passwordEncoder.encode(input.password()))
                .name(input.name())
                .createdAt(Instant.now())
                .build();
        var saved = userRepository.save(user);
        return UserOutput.from(saved);
    }
}
