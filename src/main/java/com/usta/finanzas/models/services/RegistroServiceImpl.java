package com.usta.finanzas.models.services;

import com.usta.finanzas.entities.UsuarioEntity;
import com.usta.finanzas.models.daos.UsuarioDao;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegistroServiceImpl implements RegistroService {

    private final UsuarioDao usuarioDao;
    private final PasswordEncoder passwordEncoder;

    public RegistroServiceImpl(UsuarioDao usuarioDao, PasswordEncoder passwordEncoder) {
        this.usuarioDao      = usuarioDao;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UsuarioEntity registrar(String nombre, String email, String password, String avatar) {
        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(password)); // BCrypt automático
        usuario.setAvatar(avatar);
        return usuarioDao.save(usuario);
    }

    @Override
    public boolean emailExiste(String email) {
        return usuarioDao.existsByEmail(email);
    }
}