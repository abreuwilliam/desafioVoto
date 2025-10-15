package desafio.projeto.desafio.service;

import desafio.projeto.desafio.component.CpfValidatorClient;
import desafio.projeto.desafio.dto.ResultadoVotacaoDto;
import desafio.projeto.desafio.entities.*;
import desafio.projeto.desafio.exception.DuplicateVoteException;
import desafio.projeto.desafio.repository.SessaoRepository;
import desafio.projeto.desafio.repository.UsuarioRepository;
import desafio.projeto.desafio.repository.VotoRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.stereotype.Service;
@RequiredArgsConstructor
@Service
public class VotoService {

    private final SessaoRepository sessaoRepository;
    private final VotoRepository votoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CpfValidatorClient cpfValidatorClient;

    @Transactional
    public Voto votar(Long pautaId, String cpf, VotoOpcao opcao) throws ChangeSetPersister.NotFoundException {

        var validacao = cpfValidatorClient.validarCpf(cpf);
        if (validacao.status() == CpfValidatorClient.StatusVoto.UNABLE_TO_VOTE) {
            throw new RuntimeException("Usuário não pode votar (simulação externa)");
        }

        if (!validacao.valido()) {
            throw new RuntimeException("CPF inválido");
        }
        Sessao sessao = sessaoRepository.findByPautaIdAndStatus(pautaId, SessaoStatus.OPEN)
                .orElseThrow(() -> new IllegalStateException("Nenhuma sessão aberta para esta pauta."));


        if (sessao.getStatus() == SessaoStatus.CLOSED) {
            throw new IllegalStateException("Sessão fechada");
        }

        Usuario usuario = usuarioRepository.findByCpf(cpf)
                .orElseThrow(ChangeSetPersister.NotFoundException::new);

        if (votoRepository.existsByPautaAndUsuarioId(sessao.getPauta(), usuario.getId())) {
            throw new DuplicateVoteException("Usuário já votou nesta pauta");
        }

        Voto voto = Voto.builder()
                .sessao(sessao)
                .pauta(sessao.getPauta())
                .usuario(usuario)
                .opcao(opcao)
                .build();

        try {
            return votoRepository.save(voto);
        } catch (DataIntegrityViolationException ex) {
            ex.printStackTrace();
            throw new DuplicateVoteException("Erro ao salvar voto: " + ex.getMostSpecificCause().getMessage());
        }
    }

    public ResultadoVotacaoDto resultadoPorSessao(Long sessaoId) {
        Sessao sessao = sessaoRepository.findById(sessaoId)
                .orElseThrow(() -> new RuntimeException("Sessão não encontrada"));

        Pauta pauta = sessao.getPauta();

        long votosSim = votoRepository.countByPautaAndOpcao(pauta, VotoOpcao.SIM);
        long votosNao = votoRepository.countByPautaAndOpcao(pauta, VotoOpcao.NAO);

        String resultado = votosSim > votosNao ? "Aprovada"
                : votosSim < votosNao ? "Rejeitada"
                : "Empate";

        return ResultadoVotacaoDto.builder()
                .pautaId(pauta.getId())
                .titulo(pauta.getTitulo())
                .votosSim(votosSim)
                .votosNao(votosNao)
                .resultado(resultado)
                .build();
    }
}
