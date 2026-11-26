package ru.skremer.paymentsystem.domain.service;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.skremer.paymentsystem.api.dto.CreateUserDto;
import ru.skremer.paymentsystem.api.dto.PaymentDto;
import ru.skremer.paymentsystem.api.dto.UserDto;
import ru.skremer.paymentsystem.api.mapper.UserMapper;
import ru.skremer.paymentsystem.domain.entity.UserEntity;
import ru.skremer.paymentsystem.domain.repository.UserRepository;

import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public List<UserDto> findAll() {
        log.info("Find all users");

        return userRepository.findAllWithUsers().stream()
                .map(userMapper::entityToDto)
                .toList();
    }

    @Transactional
    public UserDto create(@Valid CreateUserDto createUserDto) {
        if (userRepository.existsByEmailIgnoreCase(createUserDto.email())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User already exists: " + createUserDto.email()
            );
        }

        UserEntity user = new UserEntity(createUserDto.email());

        UserEntity savedUser = userRepository.save(user);

        log.info("Created user {}", savedUser.getEmail());

        return userMapper.entityToDto(savedUser);
    }

    @Transactional(readOnly = true)
    public UserDto findById(Long id) {
        UserEntity user = findUserByIdOrElseThrow(id);

        return userMapper.entityToDto(user);
    }

    private UserEntity findUserByIdOrElseThrow(long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User with id=" + id + " not found"));
    }
}
