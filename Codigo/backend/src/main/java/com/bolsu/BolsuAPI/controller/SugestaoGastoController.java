package com.bolsu.BolsuAPI.controller;

import com.bolsu.BolsuAPI.model.IconeGasto;
import com.bolsu.BolsuAPI.service.SugestaoGastoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SugestaoGastoController {
    private final SugestaoGastoService sugestaoService;

    public SugestaoGastoController(SugestaoGastoService sugestaoService) {
        this.sugestaoService = sugestaoService;
    }

    @PostMapping("/gastos/sugestao-icone")
    public ResponseEntity<SugestaoIcone> sugerirIcone(@Valid @RequestBody Pedido pedido) {
        return sugestaoService.sugerir(pedido.titulo())
                .map(SugestaoGastoService.Sugestao::icone)
                .map(icone -> ResponseEntity.ok(new SugestaoIcone(icone)))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping("/gastos/sugestao-categoria")
    public ResponseEntity<SugestaoGastoService.Sugestao> sugerirCategoria(@Valid @RequestBody Pedido pedido) {
        return sugestaoService.sugerir(pedido.titulo())
                .filter(sugestao -> sugestao.categoria() != null)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    public record Pedido(
            @NotBlank(message = "Informe o título do gasto")
            @Size(max = 200, message = "O título deve ter no máximo 200 caracteres")
            String titulo) {
    }

    public record SugestaoIcone(IconeGasto icone) {
    }
}
