package desafio.projeto.desafio.controller;

import desafio.projeto.desafio.dto.UsuarioDto;
import desafio.projeto.desafio.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping
    public ResponseEntity<UsuarioDto> cadastrarUsuario(@RequestBody UsuarioDto usuarioDto) {
        UsuarioDto usuarioCadastrado = usuarioService.cadastrarUsuario(usuarioDto);
        return ResponseEntity.ok(usuarioCadastrado);
    }
}
