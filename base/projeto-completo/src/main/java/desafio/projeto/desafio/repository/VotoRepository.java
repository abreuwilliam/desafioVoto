package desafio.projeto.desafio.repository;

import desafio.projeto.desafio.entities.Pauta;
import desafio.projeto.desafio.entities.Voto;
import desafio.projeto.desafio.entities.VotoOpcao;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VotoRepository extends JpaRepository <Voto, Long > {

    boolean existsByPautaAndUsuarioId(Pauta pauta, Long usuarioId);

    long countByPautaAndOpcao(Pauta pauta, VotoOpcao opcao);

}
