package desafio.projeto.desafio.dto;
import lombok.*;

import java.time.Instant;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PautaDto {

    private String titulo;
    private String descricao;
    private Instant createdAt;

}
