package com.usta.finanzas.models.services;

import com.usta.finanzas.entities.UsuarioEntity;

public interface RegistroService {
    UsuarioEntity registrar(String nombre, String email, String password, String avatar);
    boolean emailExiste(String email);
}