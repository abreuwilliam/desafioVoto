package desafio.projeto.desafio.repository;

import desafio.projeto.desafio.entities.Pauta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PautaRepository extends JpaRepository<Pauta, Long> {

    Optional<Pauta> findById(Long Long);
}
