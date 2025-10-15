package desafio.projeto.desafio.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import desafio.projeto.desafio.entities.Usuario;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    List<Usuario> findAll();

    Optional<Usuario> findById(Long Long);

    Optional<Usuario> findByNome(String nome);

    Optional<Usuario>  findByCpf(String cpf);

}
