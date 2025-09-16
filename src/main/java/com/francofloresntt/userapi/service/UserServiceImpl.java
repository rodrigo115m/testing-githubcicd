package com.francofloresntt.userapi.service;

import com.francofloresntt.userapi.dto.PhoneDTO;
import com.francofloresntt.userapi.dto.UserRequestDTO;
import com.francofloresntt.userapi.dto.UserResponseDTO;
import com.francofloresntt.userapi.entity.Phone;
import com.francofloresntt.userapi.entity.User;
import com.francofloresntt.userapi.exception.BusinessException;
import com.francofloresntt.userapi.mapper.UserMapper;
import com.francofloresntt.userapi.repository.UserRepository;
import com.francofloresntt.userapi.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserResponseDTO register(UserRequestDTO requestDTO) {

        User user = UserMapper.toEntity(requestDTO);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreated(LocalDateTime.now());
        user.setModified(LocalDateTime.now());
        user.setLastLogin(LocalDateTime.now());
        user.setToken(JwtUtil.generateToken(user.getEmail()));
        user.setActive(true);

        User savedUser = userRepository.save(user);
        return UserMapper.toResponseDTO(savedUser);
    }

    @Override
    public UserResponseDTO getById(UUID id) {
        User user = userRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new BusinessException("Usuario no encontrado", HttpStatus.NOT_FOUND));
        return UserMapper.toResponseDTO(user);
    }

    @Override
    public UserResponseDTO update(UUID id, UserRequestDTO dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Usuario no encontrado", HttpStatus.NOT_FOUND));

        if (!user.isActive()) {
            throw new BusinessException("Usuario inactivo", HttpStatus.CONFLICT);
        }

        if (!user.getEmail().equals(dto.getEmail())) {
            if (userRepository.existsByEmail(dto.getEmail())) {
                throw new BusinessException("El correo ya está registrado", HttpStatus.CONFLICT);
            }
            user.setEmail(dto.getEmail());
            user.setToken(JwtUtil.generateToken(user.getEmail())); // 🔑 Regenerar token
        }

        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        user.getPhones().clear();
        if (dto.getPhones() != null) {
            for (PhoneDTO p : dto.getPhones()) {
                Phone ph = new Phone();
                ph.setNumber(p.getNumber());
                ph.setCitycode(p.getCitycode());
                ph.setCountryCode(p.getCountrycode());
                ph.setUser(user);
                user.getPhones().add(ph);
            }
        }

        user.setModified(LocalDateTime.now());
        return UserMapper.toResponseDTO(userRepository.save(user));
    }


    @Override
    public UserResponseDTO patch(UUID id, Map<String, Object> fields) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Usuario no encontrado", HttpStatus.NOT_FOUND));

        if (!user.isActive()) {
            throw new BusinessException("Usuario inactivo", HttpStatus.CONFLICT);
        }

        if (fields.containsKey("name")) {
            user.setName((String) fields.get("name"));
        }

        if (fields.containsKey("email")) {
            String email = (String) fields.get("email");
            if (!user.getEmail().equals(email) && userRepository.existsByEmail(email)) {
                throw new BusinessException("El correo ya está registrado", HttpStatus.CONFLICT);
            }
            user.setEmail(email);
            user.setToken(JwtUtil.generateToken(user.getEmail()));
        }

        if (fields.containsKey("password")) {
            String pwd = (String) fields.get("password");
            user.setPassword(passwordEncoder.encode(pwd));
        }

        if (fields.containsKey("phones")) {
            user.getPhones().clear();
            @SuppressWarnings("unchecked")
            var list = (java.util.List<java.util.Map<String,Object>>) fields.get("phones");
            if (list != null) {
                for (var p : list) {
                    Phone ph = new Phone();
                    ph.setNumber((String) p.get("number"));
                    ph.setCitycode((String) p.get("citycode"));
                    ph.setCountryCode((String) p.get("countrycode"));
                    ph.setUser(user);
                    user.getPhones().add(ph);
                }
            }
        }

        user.setModified(java.time.LocalDateTime.now());
        return UserMapper.toResponseDTO(userRepository.save(user));
    }

    @Override
    public void deactivate(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Usuario no encontrado", HttpStatus.NOT_FOUND));

        if (!user.isActive()) {
            return;
        }

        user.setActive(false);
        user.setModified(LocalDateTime.now());
        userRepository.save(user);
    }

}
