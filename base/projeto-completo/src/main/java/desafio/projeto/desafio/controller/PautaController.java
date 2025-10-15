package desafio.projeto.desafio.controller;

import desafio.projeto.desafio.dto.PautaDto;
import desafio.projeto.desafio.service.PautaService;
import desafio.projeto.desafio.service.VotoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/pautas")
@RequiredArgsConstructor
public class PautaController {
    private final VotoService votoService;
    private final PautaService pautaService;

    @PostMapping
    public ResponseEntity<PautaDto> create(@RequestBody PautaDto dto) {
        PautaDto pauta = pautaService.criarPauta(dto);
        return ResponseEntity.ok(pauta);
    }

}