package com.bolsu.BolsuAPI.controller;

import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.bolsu.BolsuAPI.dto.NotificacaoResponse;
import com.bolsu.BolsuAPI.service.NotificacaoService;

@RestController
@RequestMapping("/api")
public class NotificacaoController {
    private final NotificacaoService service;
    public NotificacaoController(NotificacaoService service) { this.service = service; }

    @GetMapping("/notificacoes")
    public List<NotificacaoResponse> listar(Principal principal) {
        return service.listar(principal.getName());
    }

    @PatchMapping("/notificacoes/{id}/lida")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void marcarLida(@PathVariable String id, Principal principal) {
        service.marcarLida(id, principal.getName());
    }

    @PostMapping("/gastos-compartilhados/{gastoId}/participantes/{destinatarioId}/notificar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void notificar(@PathVariable String gastoId, @PathVariable String destinatarioId, Principal principal) {
        service.notificar(gastoId, principal.getName(), destinatarioId);
    }
}
