package org.pileka.user_service.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.pileka.birdwatching_exception_commons.exception.EntityDoesntExistException;
import org.pileka.user_service.dto.user.CreateUpdateUserDTO;
import org.pileka.user_service.dto.user.ResponseUserDTO;
import org.pileka.user_service.mapper.UserMapper;
import org.pileka.user_service.model.Role;
import org.pileka.user_service.repository.UserRepository;
import org.pileka.user_service.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final UserMapper userMapper;

    @Override
    public ResponseUserDTO getById(long id) {
        log.debug("Fetching user: id={}", id);
        return userMapper.toDto(userRepository.findById(id)
                .orElseThrow(() -> new EntityDoesntExistException("User with id %d doesn't exist and can't be fetched.".formatted(id))));
    }

    @Override
    public Page<ResponseUserDTO> get(Pageable pageable) {
        log.debug("Listing users: page={}", pageable);
        Page<ResponseUserDTO> page = userRepository.findAll(pageable).map(userMapper::toDto);
        log.debug("Listed users: total={}", page.getTotalElements());
        return page;
    }

    @Override
    public ResponseUserDTO update(long id, CreateUpdateUserDTO updateDto) {
        log.info("Updating user: id={}", id);
        var user = userRepository.findById(id)
                .orElseThrow(() -> new EntityDoesntExistException("User with id %d doesn't exist and can't be updated.".formatted(id)));

        userMapper.update(user, updateDto);
        userRepository.save(user);

        ResponseUserDTO updated = userMapper.toDto(user);
        log.info("User updated: id={}", id);
        return updated;
    }

    @Override
    public ResponseUserDTO delete(long id) {
        log.info("Deleting user: id={}", id);
        var user = userRepository.findById(id)
                .orElseThrow(() -> new EntityDoesntExistException("User with id %d doesn't exist and can't be deleted.".formatted(id)));

        userRepository.delete(user);
        ResponseUserDTO deleted = userMapper.toDto(user);
        log.info("User deleted: id={}", id);
        return deleted;
    }

    @Override
    public ResponseUserDTO updateRoles(long id, Set<Role> roles) {
        log.info("Updating roles for user: id={} roles={}", id, roles);
        var user = userRepository.findById(id)
                .orElseThrow(() -> new EntityDoesntExistException("User with id %d doesn't exist and can't be updated.".formatted(id)));

        user.setRoles(roles);
        userRepository.save(user);

        ResponseUserDTO updated = userMapper.toDto(user);
        log.info("Roles updated for user: id={} roles={}", id, roles);
        return updated;
    }
}
