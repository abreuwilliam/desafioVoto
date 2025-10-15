package desafio.projeto.desafio.repository;

import desafio.projeto.desafio.entities.Sessao;
import desafio.projeto.desafio.entities.SessaoStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SessaoRepository extends JpaRepository<Sessao, Long> {
    Optional<Sessao> findByPautaId(Long pautaId);
    Optional<Sessao> findByPautaIdAndStatus(Long pautaId, SessaoStatus status);
}