package cz.muni.fi.pa165.icehockeymanager.user.facade;

import cz.muni.fi.pa165.icehockeymanager.user.domain.User;
import cz.muni.fi.pa165.icehockeymanager.user.dto.RegisterUserRequest;
import cz.muni.fi.pa165.icehockeymanager.user.dto.UpdateUserRequest;
import cz.muni.fi.pa165.icehockeymanager.user.dto.UserDto;
import cz.muni.fi.pa165.icehockeymanager.user.mappers.UserMapper;
import cz.muni.fi.pa165.icehockeymanager.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
public class UserFacade {

    private final UserService userService;
    private final UserMapper userMapper;

    @Autowired
    public UserFacade(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @Transactional
    public UserDto register(RegisterUserRequest dto) {
        return userMapper.mapToDto(userService.register(userMapper.mapToUserEntity(dto)));
    }

    @Transactional
    public UserDto update(UUID id, UpdateUserRequest dto) {
        return userMapper.mapToDto(userService.update(id, userMapper.mapToUserEntity(dto)));
    }

    @Transactional(readOnly = true)
    public UserDto findById(UUID id) {
        return userMapper.mapToDto(userService.findById(id));
    }

    @Transactional(readOnly = true)
    public List<UserDto> findAll() {
        return userMapper.mapToDtoList(userService.findAll());
    }

    @Transactional
    public void delete(UUID id) {
        userService.delete(id);
    }
}
