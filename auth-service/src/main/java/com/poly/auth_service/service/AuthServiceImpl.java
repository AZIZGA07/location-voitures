package com.poly.auth_service.service;

import com.poly.auth_service.dto.LoginRequest;
import com.poly.auth_service.dto.LoginResponse;
import com.poly.auth_service.dto.RegisterRequest;
import com.poly.auth_service.dto.UserDTO;
import com.poly.auth_service.entities.AppRole;
import com.poly.auth_service.entities.AppUser;
import com.poly.auth_service.exception.ConflictException;
import com.poly.auth_service.mapper.UserMapper;
import com.poly.auth_service.repository.RoleRepository;
import com.poly.auth_service.repository.UserRepository;
import com.poly.auth_service.security.JwtService;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class AuthServiceImpl implements IAuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Override
    public UserDTO register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ConflictException("Ce nom d'utilisateur est deja pris");
        }
        // Un nouveau compte recoit toujours le role USER
        AppRole roleUser = roleRepository.findById("USER").orElseThrow();
        AppUser user = AppUser.builder()
                .id(UUID.randomUUID().toString())
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword())) // hachage BCrypt
                .email(request.getEmail())
                .roles(List.of(roleUser))
                .build();
        return UserMapper.toDTO(userRepository.save(user));
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        // 1. Verifie username + mot de passe, lance BadCredentialsException si c'est faux
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        // 2. L'utilisateur verifie est deja dans le resultat : pas de 2e requete SQL
        UserDetails user = (UserDetails) authentication.getPrincipal();

        // 3. Fabrique le jeton signe
        return new LoginResponse(jwtService.generateToken(user));
    }
}
