package com.gameshelf.repository;

import com.gameshelf.model.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio de User (capa de persistencia).
 * Responsabilidad: Acceso a la tabla users: búsqueda por nombre de usuario y comprobación de duplicados.
 * Spring Data JPA genera la implementación a partir del nombre de los métodos.
 */
public interface UserRepository extends JpaRepository<User, Long> {

Optional<User> findByUsername(String username);

boolean existsByUsername(String username);

boolean existsByEmail(String email);
}
