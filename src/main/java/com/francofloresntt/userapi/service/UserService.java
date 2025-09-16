package com.francofloresntt.userapi.service;

import com.francofloresntt.userapi.dto.UserRequestDTO;
import com.francofloresntt.userapi.dto.UserResponseDTO;

import java.util.Map;
import java.util.UUID;

public interface UserService {
    UserResponseDTO register(UserRequestDTO requestDTO);
    UserResponseDTO getById(UUID id);
    UserResponseDTO update(UUID id, UserRequestDTO dto);
    UserResponseDTO patch(UUID id, Map<String, Object> fields);
    void deactivate(UUID id);


}