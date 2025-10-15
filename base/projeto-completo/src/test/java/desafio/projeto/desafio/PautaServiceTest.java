package desafio.projeto.desafio;

import desafio.projeto.desafio.dto.PautaDto;
import desafio.projeto.desafio.entities.Pauta;
import desafio.projeto.desafio.repository.PautaRepository;
import desafio.projeto.desafio.service.PautaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class PautaServiceTest {

    private PautaRepository pautaRepository;
    private PautaService pautaService;

    @BeforeEach
    void setUp() {
        pautaRepository = mock(PautaRepository.class);
        pautaService = new PautaService(pautaRepository);
    }

    @Test
    void deveCriarPautaComSucesso() {
        PautaDto pautaDto = PautaDto.builder()
                .titulo("Reforma Estatutária")
                .descricao("Votação sobre a reforma dos estatutos internos")
                .build();

        Pauta pautaSalva = Pauta.builder()
                .id(1L)
                .titulo(pautaDto.getTitulo())
                .descricao(pautaDto.getDescricao())
                .createdAt(Instant.now())
                .build();

        when(pautaRepository.save(any(Pauta.class))).thenReturn(pautaSalva);

        PautaDto resultado = pautaService.criarPauta(pautaDto);

        ArgumentCaptor<Pauta> pautaCaptor = ArgumentCaptor.forClass(Pauta.class);
        verify(pautaRepository, times(1)).save(pautaCaptor.capture());

        Pauta pautaEnviada = pautaCaptor.getValue();

        assertThat(pautaEnviada.getTitulo()).isEqualTo("Reforma Estatutária");
        assertThat(pautaEnviada.getDescricao()).isEqualTo("Votação sobre a reforma dos estatutos internos");
        assertThat(resultado.getTitulo()).isEqualTo("Reforma Estatutária");
        assertThat(resultado.getDescricao()).isEqualTo("Votação sobre a reforma dos estatutos internos");
        assertThat(resultado.getCreatedAt()).isNotNull();
    }
}
