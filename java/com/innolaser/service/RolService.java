package com.innolaser.service;

import com.innolaser.model.Rol;
import java.util.List;

public interface RolService {
    List<Rol> listarRoles();
    Rol buscarPorNombre(String nombre);
}