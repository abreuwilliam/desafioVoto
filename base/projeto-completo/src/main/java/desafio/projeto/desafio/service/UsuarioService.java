package desafio.projeto.desafio.service;

import desafio.projeto.desafio.dto.UsuarioDto;
import desafio.projeto.desafio.entities.Usuario;
import desafio.projeto.desafio.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;

    public UsuarioDto cadastrarUsuario(UsuarioDto usuarioDto) {
        Usuario usuario = Usuario.builder()
                .cpf(usuarioDto.getCpf())
                .nome(usuarioDto.getNome())
                .build();
       Usuario UsuarioCadastrado = usuarioRepository.save(usuario);
       return UsuarioMapper.toDto(UsuarioCadastrado);
    }

    public UsuarioDto buscarPorCpf(String cpf) {
        Usuario usuario = usuarioRepository.findByCpf(cpf)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        return UsuarioMapper.toDto(usuario);
    }

    public static class UsuarioMapper {
        public static UsuarioDto toDto(Usuario usuario) {
            return UsuarioDto.builder()
                    .cpf(usuario.getCpf())
                    .nome(usuario.getNome())
                    .build();
        }
    }
}
