package com.Trackdev.control.Service;

import com.Trackdev.control.Entity.Enums.RolUsuario;
import com.Trackdev.control.Entity.PerfilDesarrollador;
import com.Trackdev.control.Entity.Usuario;
import com.Trackdev.control.Dto.UsuarioRequestDTO;
import com.Trackdev.control.Dto.UsuarioResponseDTO;
import com.Trackdev.control.Exception.BusinessRuleException;
import com.Trackdev.control.Exception.ResourceNotFoundException;
import com.Trackdev.control.Mapper.UsuarioMapper;
import com.Trackdev.control.Repository.PerfilDesarrolladorRepository;
import com.Trackdev.control.Repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PerfilDesarrolladorRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioResponseDTO crear(UsuarioRequestDTO dto) {
        if (usuarioRepository.existsByEmail(dto.email())) {
            throw new BusinessRuleException("Ya existe un usuario con ese email");
        }
        if (dto.password() == null || dto.password().isBlank()) {
            throw new BusinessRuleException("La contraseña es obligatoria al crear un usuario");
        }

        PerfilDesarrollador perfil = resolverPerfil(dto.rol(), dto.perfilId());
        String passwordHash = passwordEncoder.encode(dto.password());

        Usuario usuario = UsuarioMapper.toEntity(dto, perfil, passwordHash);
        usuario = usuarioRepository.save(usuario);
        return UsuarioMapper.toResponseDTO(usuario);
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listar() {
        return usuarioRepository.findAll().stream()
                .map(UsuarioMapper::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO obtenerPorId(Long id) {
        return UsuarioMapper.toResponseDTO(buscarOLanzar(id));
    }

    public UsuarioResponseDTO actualizar(Long id, UsuarioRequestDTO dto) {
        Usuario usuario = buscarOLanzar(id);

        if (!usuario.getEmail().equalsIgnoreCase(dto.email()) && usuarioRepository.existsByEmail(dto.email())) {
            throw new BusinessRuleException("Ya existe un usuario con ese email");
        }

        PerfilDesarrollador perfil = resolverPerfil(dto.rol(), dto.perfilId());
        UsuarioMapper.updateEntity(usuario, dto, perfil);

        if (dto.password() != null && !dto.password().isBlank()) {
            usuario.setPasswordHash(passwordEncoder.encode(dto.password()));
        }

        return UsuarioMapper.toResponseDTO(usuario);
    }

    public void desactivar(Long id) {
        Usuario usuario = buscarOLanzar(id);
        usuario.setActivo(false);
    }

    public void reactivar(Long id) {
        Usuario usuario = buscarOLanzar(id);
        if (usuario.isActivo()) {
            throw new BusinessRuleException("El usuario ya está activo");
        }
        usuario.setActivo(true);
    }

    private PerfilDesarrollador resolverPerfil(RolUsuario rol, Long perfilId) {
        if (rol == RolUsuario.OPERADOR && perfilId == null) {
            throw new BusinessRuleException("Un usuario OPERADOR debe tener un perfil asignado");
        }
        if (perfilId == null) {
            return null;
        }
        return perfilRepository.findById(perfilId)
                .orElseThrow(() -> new ResourceNotFoundException("PerfilDesarrollador no encontrado: id=" + perfilId));
    }

    private Usuario buscarOLanzar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: id=" + id));
    }
}