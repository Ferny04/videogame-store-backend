package com.merida.tecnm.videogame_store_backend.persistence.crud;

import com.merida.tecnm.videogame_store_backend.persistence.entity.Usuario;
import org.springframework.data.repository.Repository;

import java.util.Optional;

public interface UsuarioCrudRepository extends Repository<Usuario, String> {

    Optional<Usuario> findById(String username);
}
