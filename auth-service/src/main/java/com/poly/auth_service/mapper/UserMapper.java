package com.poly.auth_service.mapper;

import com.poly.auth_service.dto.UserDTO;
import com.poly.auth_service.entities.AppRole;
import com.poly.auth_service.entities.AppUser;

public class UserMapper {

    // Entite -> DTO : le mot de passe n'est volontairement pas copie
    public static UserDTO toDTO(AppUser user) {
        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .roles(user.getRoles().stream().map(AppRole::getNom).toList())
                .build();
    }
}
