package desafio.projeto.desafio;

import desafio.projeto.desafio.dto.UsuarioDto;
import desafio.projeto.desafio.entities.Usuario;
import desafio.projeto.desafio.repository.UsuarioRepository;
import desafio.projeto.desafio.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class UsuarioServiceTest {

    private UsuarioRepository usuarioRepository;
    private UsuarioService usuarioService;

    @BeforeEach
    void setUp() {
        usuarioRepository = mock(UsuarioRepository.class);
        usuarioService = new UsuarioService(usuarioRepository);
    }

    @Test
    void deveCadastrarUsuarioComSucesso() {
        UsuarioDto dto = UsuarioDto.builder()
                .cpf("12345678900")
                .nome("João Silva")
                .build();

        Usuario usuarioSalvo = Usuario.builder()
                .cpf(dto.getCpf())
                .nome(dto.getNome())
                .id(1L)
                .build();

        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuarioSalvo);

        UsuarioDto resultado = usuarioService.cadastrarUsuario(dto);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository, times(1)).save(captor.capture());

        Usuario usuarioEnviado = captor.getValue();
        assertThat(usuarioEnviado.getCpf()).isEqualTo("12345678900");
        assertThat(usuarioEnviado.getNome()).isEqualTo("João Silva");

        assertThat(resultado.getCpf()).isEqualTo("12345678900");
        assertThat(resultado.getNome()).isEqualTo("João Silva");
    }

    @Test
    void deveBuscarUsuarioPorCpfComSucesso() {
        Usuario usuario = Usuario.builder()
                .cpf("12345678900")
                .nome("Maria Souza")
                .id(1L)
                .build();

        when(usuarioRepository.findByCpf("12345678900")).thenReturn(Optional.of(usuario));

        UsuarioDto resultado = usuarioService.buscarPorCpf("12345678900");

        assertThat(resultado.getCpf()).isEqualTo("12345678900");
        assertThat(resultado.getNome()).isEqualTo("Maria Souza");
    }

    @Test
    void deveLancarExcecaoQuandoUsuarioNaoExiste() {
        when(usuarioRepository.findByCpf("00000000000")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> usuarioService.buscarPorCpf("00000000000"));
    }
}
