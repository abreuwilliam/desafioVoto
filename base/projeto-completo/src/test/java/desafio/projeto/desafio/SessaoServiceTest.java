package desafio.projeto.desafio;

import desafio.projeto.desafio.component.SessaoScheduler;
import desafio.projeto.desafio.dto.SessaoDto;
import desafio.projeto.desafio.entities.Pauta;
import desafio.projeto.desafio.entities.Sessao;
import desafio.projeto.desafio.entities.SessaoStatus;
import desafio.projeto.desafio.repository.PautaRepository;
import desafio.projeto.desafio.repository.SessaoRepository;
import desafio.projeto.desafio.service.SessaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class SessaoServiceTest {

    private SessaoRepository sessaoRepository;
    private PautaRepository pautaRepository;
    private SessaoScheduler sessaoScheduler;
    private SessaoService sessaoService;

    @BeforeEach
    void setUp() {
        sessaoRepository = mock(SessaoRepository.class);
        pautaRepository = mock(PautaRepository.class);
        sessaoScheduler = mock(SessaoScheduler.class);
        sessaoService = new SessaoService(sessaoRepository, pautaRepository, sessaoScheduler);
    }

    @Test
    void deveAbrirSessaoComSucesso() throws Exception {
        Long pautaId = 1L;
        Long duracao = 60L;

        Pauta pauta = Pauta.builder().id(pautaId).titulo("Pauta Teste").build();
        when(pautaRepository.findById(pautaId)).thenReturn(Optional.of(pauta));
        when(sessaoRepository.findByPautaIdAndStatus(pautaId, SessaoStatus.OPEN)).thenReturn(Optional.empty());

        Sessao sessaoSalva = Sessao.builder()
                .id(10L)
                .pauta(pauta)
                .status(SessaoStatus.OPEN)
                .duracaoSegundos(duracao)
                .build();
        when(sessaoRepository.save(any(Sessao.class))).thenReturn(sessaoSalva);

        SessaoDto resultado = sessaoService.abrirSessao(pautaId, duracao);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getPauta()).isEqualTo(pauta);
        assertThat(resultado.getStatus()).isEqualTo(SessaoStatus.OPEN);
        assertThat(resultado.getDuracaoSegundos()).isEqualTo(duracao);
        verify(sessaoScheduler, times(1)).agendarFechamento(any(Runnable.class), any(Instant.class));
    }

    @Test
    void naoDeveAbrirSessaoSeJaExistirAberta() {
        Long pautaId = 1L;
        Long duracao = 60L;

        when(pautaRepository.findById(pautaId)).thenReturn(Optional.of(new Pauta()));
        when(sessaoRepository.findByPautaIdAndStatus(pautaId, SessaoStatus.OPEN))
                .thenReturn(Optional.of(new Sessao()));

        assertThrows(IllegalStateException.class, () -> sessaoService.abrirSessao(pautaId, duracao));
    }

    @Test
    void deveFecharSessaoAberta() {
        Sessao sessao = Sessao.builder().id(1L).status(SessaoStatus.OPEN).build();
        when(sessaoRepository.findById(1L)).thenReturn(Optional.of(sessao));

        sessaoService.fecharSessao(1L);

        assertThat(sessao.getStatus()).isEqualTo(SessaoStatus.CLOSED);
        verify(sessaoRepository, times(1)).save(sessao);
    }

    @Test
    void naoDeveFecharSessaoJaFechada() {
        Sessao sessao = Sessao.builder().id(1L).status(SessaoStatus.CLOSED).build();
        when(sessaoRepository.findById(1L)).thenReturn(Optional.of(sessao));

        sessaoService.fecharSessao(1L);

        assertThat(sessao.getStatus()).isEqualTo(SessaoStatus.CLOSED);
        verify(sessaoRepository, never()).save(sessao);
    }
}
