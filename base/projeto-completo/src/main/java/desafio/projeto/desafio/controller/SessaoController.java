package desafio.projeto.desafio.controller;

import desafio.projeto.desafio.dto.SessaoDto;
import desafio.projeto.desafio.service.SessaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/sessao")
@RequiredArgsConstructor
public class SessaoController {

    private final SessaoService sessaoService;

    @PostMapping("/{pautaId}/abrir")
    public ResponseEntity<SessaoDto> abrirSessao(@PathVariable("pautaId") Long pautaId,
                                                 @RequestParam(required = false) Long duracaoSegundos)
            throws ChangeSetPersister.NotFoundException {
        long duracao = (duracaoSegundos == null) ? 60L : duracaoSegundos;
        SessaoDto sessao = sessaoService.abrirSessao(pautaId, duracao);
        return ResponseEntity.ok(sessao);
    }

    @PostMapping("/{sessaoId}/fechar")
    public ResponseEntity<Void> fecharSessao(@PathVariable Long sessaoId) {
        sessaoService.fecharSessao(sessaoId);
        return ResponseEntity.noContent().build();
    }
}

