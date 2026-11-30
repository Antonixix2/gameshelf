package com.gameshelf.service;

import com.gameshelf.dto.RegisterForm;
import com.gameshelf.model.User;

/**
 * Lógica de negocio de los usuarios.
 * Responsabilidad: registrar usuarios aplicando las reglas (usuario y correo únicos,
 * contraseña cifrada, rol USER por defecto) y buscarlos por nombre.
 */
public interface UserService {

    User register(RegisterForm form);

    User findByUsername(String username);
}
