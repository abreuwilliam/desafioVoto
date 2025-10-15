package desafio.projeto.desafio.service;

import desafio.projeto.desafio.dto.PautaDto;
import desafio.projeto.desafio.entities.Pauta;

import desafio.projeto.desafio.repository.PautaRepository;
import org.springframework.stereotype.Service;

@Service
public class PautaService {
    private final PautaRepository pautaRepository;

    public PautaService(PautaRepository pautaRepository) {
        this.pautaRepository = pautaRepository;
    }

    public PautaDto criarPauta(PautaDto pautaDto) {
        Pauta pauta = Pauta.builder()
                .titulo(pautaDto.getTitulo())
                .descricao(pautaDto.getDescricao())
                .build();

        Pauta pautaSalva = pautaRepository.save(pauta);

        return PautaMapper.toDto(pautaSalva);
    }

    public static class PautaMapper {
        public static PautaDto toDto(Pauta pauta) {
            return PautaDto.builder()
                    .titulo(pauta.getTitulo())
                    .descricao(pauta.getDescricao())
                    .createdAt(pauta.getCreatedAt())
                    .build();
        }
    }
}
