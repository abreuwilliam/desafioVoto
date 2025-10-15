package desafio.projeto.desafio.dto;

import lombok.*;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResultadoVotacaoDto {
    private Long pautaId;
    private String titulo;
    private long votosSim;
    private long votosNao;
    private String resultado;
}