package desafio.projeto.desafio.service;

import desafio.projeto.desafio.component.SessaoScheduler;
import desafio.projeto.desafio.dto.SessaoDto;
import desafio.projeto.desafio.entities.Pauta;
import desafio.projeto.desafio.entities.Sessao;
import desafio.projeto.desafio.entities.SessaoStatus;
import desafio.projeto.desafio.repository.PautaRepository;
import desafio.projeto.desafio.repository.SessaoRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class SessaoService {

    private final SessaoRepository sessaoRepository;
    private final PautaRepository pautaRepository;
    private final SessaoScheduler sessaoScheduler;

    public SessaoDto abrirSessao(Long pautaId, Long duracaoSegundos) throws ChangeSetPersister.NotFoundException {
        Pauta pauta = pautaRepository.findById(pautaId)
                .orElseThrow(ChangeSetPersister.NotFoundException::new);

        if (sessaoRepository.findByPautaIdAndStatus(pautaId, SessaoStatus.OPEN).isPresent()) {
            throw new IllegalStateException("Sessão já aberta para esta pauta.");
        }

        Sessao sessao = new Sessao();
        sessao.setPauta(pauta);
        sessao.setDuracaoSegundos(duracaoSegundos);
        sessao.setStatus(SessaoStatus.OPEN);

        Sessao sessaoSalva = sessaoRepository.save(sessao);

        Instant inicio = Instant.now();
        Instant fim = inicio.plusSeconds(duracaoSegundos);

        sessaoSalva.setInicio(inicio);
        sessaoSalva.setFim(fim);
        sessaoRepository.save(sessaoSalva);

        agendarFechamentoAutomatico(sessaoSalva.getId(), duracaoSegundos);

        return SessaoMapper.toDto(sessaoSalva);
    }

    public void agendarFechamentoAutomatico(Long sessaoId, Long duracaoSegundos) {
        Instant fechamento = Instant.now().plusSeconds(duracaoSegundos);
        sessaoScheduler.agendarFechamento(() -> fecharSessao(sessaoId), fechamento);
    }

    @Transactional
    public void fecharSessao(Long sessaoId) {
        sessaoRepository.findById(sessaoId).ifPresent(sessao -> {
            if (sessao.getStatus() == SessaoStatus.OPEN) {
                sessao.setStatus(SessaoStatus.CLOSED);
                sessaoRepository.save(sessao);
            }
        });
    }

    public static class SessaoMapper {
        public static SessaoDto toDto(Sessao sessao) {
            return SessaoDto.builder()
                    .pauta(sessao.getPauta())
                    .inicio(sessao.getInicio())
                    .fim(sessao.getFim())
                    .status(sessao.getStatus())
                    .duracaoSegundos(sessao.getDuracaoSegundos())
                    .build();
        }
    }
}
