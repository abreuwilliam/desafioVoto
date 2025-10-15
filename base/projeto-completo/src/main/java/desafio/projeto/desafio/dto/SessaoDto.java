package desafio.projeto.desafio.dto;

import desafio.projeto.desafio.entities.Pauta;
import desafio.projeto.desafio.entities.SessaoStatus;
import lombok.*;

import java.time.Instant;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessaoDto {

    private Pauta pauta;

    private Instant inicio;

    private Instant fim;

    private Long duracaoSegundos;

    private SessaoStatus status;
}
