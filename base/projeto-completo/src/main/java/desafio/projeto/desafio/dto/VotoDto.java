package desafio.projeto.desafio.dto;

import desafio.projeto.desafio.entities.VotoOpcao;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VotoDto {
        private Long pautaId;
        private String usuarioCpf;
        private VotoOpcao opcao;
    }


