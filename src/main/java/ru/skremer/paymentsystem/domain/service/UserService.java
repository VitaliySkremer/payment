package ru.skremer.paymentsystem.domain.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.skremer.paymentsystem.api.dto.UserDto;
import ru.skremer.paymentsystem.api.mapper.UserMapper;
import ru.skremer.paymentsystem.domain.repository.UserRepository;

import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public List<UserDto> findAll() {
        log.info("Find all users");

        return userRepository.findAllWithUsers().stream()
                .map(userMapper::entityToDto)
                .toList();
    }
}
