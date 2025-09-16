package com.francofloresntt.userapi.mapper;

import com.francofloresntt.userapi.dto.PhoneDTO;
import com.francofloresntt.userapi.dto.UserRequestDTO;
import com.francofloresntt.userapi.dto.UserResponseDTO;
import com.francofloresntt.userapi.entity.Phone;
import com.francofloresntt.userapi.entity.User;

import java.util.stream.Collectors;

public class UserMapper {

    public static User toEntity(UserRequestDTO dto) {
        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());
        user.setPhones(dto.getPhones().stream().map(UserMapper::phoneDTOToEntity).collect(Collectors.toList()));
        return user;
    }

    public static UserResponseDTO toResponseDTO(User user) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(user.getId());
        dto.setCreated(user.getCreated());
        dto.setModified(user.getModified());
        dto.setLastLogin(user.getLastLogin());
        dto.setToken(user.getToken());
        dto.setActive(user.isActive());
        return dto;
    }

    private static Phone phoneDTOToEntity(PhoneDTO dto) {
        Phone phone = new Phone();
        phone.setNumber(dto.getNumber());
        phone.setCitycode(dto.getCitycode());
        phone.setCountryCode(dto.getCountrycode());
        return phone;
    }
}
