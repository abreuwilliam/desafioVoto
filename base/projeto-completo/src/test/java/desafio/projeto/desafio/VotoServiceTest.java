package desafio.projeto.desafio;


import desafio.projeto.desafio.component.CpfValidatorClient;
import desafio.projeto.desafio.dto.ResultadoVotacaoDto;
import desafio.projeto.desafio.entities.*;
import desafio.projeto.desafio.exception.DuplicateVoteException;
import desafio.projeto.desafio.repository.SessaoRepository;
import desafio.projeto.desafio.repository.UsuarioRepository;
import desafio.projeto.desafio.repository.VotoRepository;
import desafio.projeto.desafio.service.VotoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VotoServiceTest {

    private SessaoRepository sessaoRepository;
    private VotoRepository votoRepository;
    private UsuarioRepository usuarioRepository;
    private CpfValidatorClient cpfValidatorClient;
    private VotoService votoService;

    @BeforeEach
    void setUp() {
        sessaoRepository = mock(SessaoRepository.class);
        votoRepository = mock(VotoRepository.class);
        usuarioRepository = mock(UsuarioRepository.class);
        cpfValidatorClient = mock(CpfValidatorClient.class);
        votoService = new VotoService(sessaoRepository, votoRepository, usuarioRepository, cpfValidatorClient);
    }

    @Test
    void devePermitirVotoQuandoTudoValido() throws Exception {
        Long sessaoId = 1L;
        String cpf = "12345678900";

        Pauta pauta = Pauta.builder().id(10L).titulo("Teste Pauta").build();
        Sessao sessao = Sessao.builder().id(sessaoId).status(SessaoStatus.OPEN).pauta(pauta).build();
        Usuario usuario = Usuario.builder().id(5L).cpf(cpf).nome("João").build();
        Voto voto = Voto.builder().id(1L).pauta(pauta).sessao(sessao).usuario(usuario).opcao(VotoOpcao.SIM).build();

        when(cpfValidatorClient.validarCpf(cpf))
                .thenReturn(new CpfValidatorClient.CpfValidationResponse(cpf, true, CpfValidatorClient.StatusVoto.ABLE_TO_VOTE));
        when(sessaoRepository.findById(sessaoId)).thenReturn(Optional.of(sessao));
        when(usuarioRepository.findByCpf(cpf)).thenReturn(Optional.of(usuario));
        when(votoRepository.existsByPautaAndUsuarioId(pauta, usuario.getId())).thenReturn(false);
        when(votoRepository.save(any(Voto.class))).thenReturn(voto);

        Voto resultado = votoService.votar(sessaoId, cpf, VotoOpcao.SIM);

        assertThat(resultado.getOpcao()).isEqualTo(VotoOpcao.SIM);
        assertThat(resultado.getUsuario().getCpf()).isEqualTo("12345678900");
        verify(votoRepository, times(1)).save(any(Voto.class));
    }

    @Test
    void deveLancarExcecaoQuandoCpfInvalido() {
        String cpf = "00000000000";
        when(cpfValidatorClient.validarCpf(cpf))
                .thenReturn(new CpfValidatorClient.CpfValidationResponse(cpf, false, null));

        when(sessaoRepository.findById(anyLong())).thenReturn(Optional.of(Sessao.builder()
                .id(1L)
                .pauta(Pauta.builder().id(1L).titulo("Pauta teste").build())
                .status(SessaoStatus.OPEN)
                .build()));

        when(usuarioRepository.findByCpf(cpf))
                .thenReturn(Optional.of(Usuario.builder().id(1L).cpf(cpf).nome("Teste").build()));

        assertThrows(RuntimeException.class, () -> votoService.votar(1L, cpf, VotoOpcao.SIM));
    }

    @Test
    void deveLancarExcecaoQuandoUsuarioNaoPodeVotar() {
        String cpf = "12345678900";
        when(cpfValidatorClient.validarCpf(cpf))
                .thenReturn(new CpfValidatorClient.CpfValidationResponse(cpf, true, CpfValidatorClient.StatusVoto.UNABLE_TO_VOTE));

        assertThrows(RuntimeException.class, () -> votoService.votar(1L, cpf, VotoOpcao.SIM));
    }

    @Test
    void deveLancarExcecaoQuandoSessaoFechada() {
        Long sessaoId = 1L;
        String cpf = "12345678900";
        Sessao sessao = Sessao.builder().id(sessaoId).status(SessaoStatus.CLOSED).build();

        when(cpfValidatorClient.validarCpf(cpf))
                .thenReturn(new CpfValidatorClient.CpfValidationResponse(cpf, true, CpfValidatorClient.StatusVoto.ABLE_TO_VOTE));
        when(sessaoRepository.findById(sessaoId)).thenReturn(Optional.of(sessao));

        assertThrows(IllegalStateException.class, () -> votoService.votar(sessaoId, cpf, VotoOpcao.SIM));
    }

    @Test
    void deveLancarExcecaoQuandoUsuarioJaVotou() {
        Long sessaoId = 1L;
        String cpf = "12345678900";

        Pauta pauta = Pauta.builder().id(10L).build();
        Sessao sessao = Sessao.builder().id(sessaoId).status(SessaoStatus.OPEN).pauta(pauta).build();
        Usuario usuario = Usuario.builder().id(5L).cpf(cpf).build();

        when(cpfValidatorClient.validarCpf(cpf))
                .thenReturn(new CpfValidatorClient.CpfValidationResponse(cpf, true, CpfValidatorClient.StatusVoto.ABLE_TO_VOTE));
        when(sessaoRepository.findById(sessaoId)).thenReturn(Optional.of(sessao));
        when(usuarioRepository.findByCpf(cpf)).thenReturn(Optional.of(usuario));
        when(votoRepository.existsByPautaAndUsuarioId(pauta, usuario.getId())).thenReturn(true);

        assertThrows(DuplicateVoteException.class, () -> votoService.votar(sessaoId, cpf, VotoOpcao.SIM));
    }

    @Test
    void deveLancarDuplicateVoteExceptionQuandoErroDeBanco() throws Exception {
        Long sessaoId = 1L;
        String cpf = "12345678900";

        Pauta pauta = Pauta.builder().id(10L).build();
        Sessao sessao = Sessao.builder().id(sessaoId).status(SessaoStatus.OPEN).pauta(pauta).build();
        Usuario usuario = Usuario.builder().id(5L).cpf(cpf).build();

        when(cpfValidatorClient.validarCpf(cpf))
                .thenReturn(new CpfValidatorClient.CpfValidationResponse(cpf, true, CpfValidatorClient.StatusVoto.ABLE_TO_VOTE));
        when(sessaoRepository.findById(sessaoId)).thenReturn(Optional.of(sessao));
        when(usuarioRepository.findByCpf(cpf)).thenReturn(Optional.of(usuario));
        when(votoRepository.existsByPautaAndUsuarioId(pauta, usuario.getId())).thenReturn(false);
        when(votoRepository.save(any(Voto.class))).thenThrow(new DataIntegrityViolationException("Duplicate"));

        assertThrows(DuplicateVoteException.class, () -> votoService.votar(sessaoId, cpf, VotoOpcao.SIM));
    }

    @Test
    void deveRetornarResultadoDaVotacao() {
        Long sessaoId = 1L;
        Pauta pauta = Pauta.builder().id(10L).titulo("Nova Lei").build();
        Sessao sessao = Sessao.builder().id(sessaoId).pauta(pauta).build();

        when(sessaoRepository.findById(sessaoId)).thenReturn(Optional.of(sessao));
        when(votoRepository.countByPautaAndOpcao(pauta, VotoOpcao.SIM)).thenReturn(3L);
        when(votoRepository.countByPautaAndOpcao(pauta, VotoOpcao.NAO)).thenReturn(2L);

        ResultadoVotacaoDto resultado = votoService.resultadoPorSessao(sessaoId);

        assertThat(resultado.getPautaId()).isEqualTo(10L);
        assertThat(resultado.getVotosSim()).isEqualTo(3L);
        assertThat(resultado.getVotosNao()).isEqualTo(2L);
        assertThat(resultado.getResultado()).isEqualTo("Aprovada");
    }
}