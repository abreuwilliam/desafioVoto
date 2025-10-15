package desafio.projeto.desafio.controller;

import desafio.projeto.desafio.dto.ResultadoVotacaoDto;
import desafio.projeto.desafio.dto.VotoDto;
import desafio.projeto.desafio.service.VotoService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/voto")
@RequiredArgsConstructor
public class VotoController {

    @Autowired
    private final VotoService votoService;

    @PostMapping("/votar")
    public ResponseEntity<?> votar(@RequestBody VotoDto Request)
            throws ChangeSetPersister.NotFoundException {
        votoService.votar(Request.getPautaId(), Request.getUsuarioCpf(), Request.getOpcao());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/{sessaoId}/resultado")
    public ResponseEntity<ResultadoVotacaoDto> resultadoPorSessao(@PathVariable Long sessaoId) {
        return ResponseEntity.ok(votoService.resultadoPorSessao(sessaoId));
    }

}
