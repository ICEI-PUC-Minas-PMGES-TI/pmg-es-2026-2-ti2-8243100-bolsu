package com.bolsu.BolsuAPI.service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.bolsu.BolsuAPI.dto.NotificacaoResponse;
import com.bolsu.BolsuAPI.model.*;
import com.bolsu.BolsuAPI.repository.*;

@Service
public class NotificacaoService {
    private final GastoCompartilhadoRepository gastos;
    private final NotificacaoRepository notificacoes;
    private final UsuarioRepository usuarios;
    private final Clock clock;

    public NotificacaoService(GastoCompartilhadoRepository gastos, NotificacaoRepository notificacoes,
                              UsuarioRepository usuarios, Clock clock) {
        this.gastos = gastos;
        this.notificacoes = notificacoes;
        this.usuarios = usuarios;
        this.clock = clock;
    }

    public void notificar(String gastoId, String remetenteId, String destinatarioId) {
        var gasto = gastos.findById(gastoId).orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Gasto não encontrado."));
        if (!gasto.getCriadorId().equals(remetenteId)) {
            throw erro(HttpStatus.FORBIDDEN, "Apenas quem criou o gasto pode enviar lembretes.");
        }
        if (gasto.getStatus() != StatusGastoCompartilhado.ATIVO || remetenteId.equals(destinatarioId)
                || !pendente(gasto, destinatarioId)) {
            throw erro(HttpStatus.CONFLICT, "Este participante não possui pagamento pendente neste gasto.");
        }
        String nome = usuarios.findById(remetenteId).map(Usuario::getNome_completo).orElse("Usuário");
        // Uma notificação por divisão e destinatário: reenviar atualiza o lembrete existente.
        String id = gastoId + ":" + destinatarioId;
        notificacoes.save(new Notificacao(id, destinatarioId, gastoId, nome, Instant.now(clock), false));
    }

    public List<NotificacaoResponse> listar(String usuarioId) {
        Map<String, GastoCompartilhado> porId = gastos.findByParticipanteId(usuarioId).stream()
                .filter(g -> g.getStatus() == StatusGastoCompartilhado.ATIVO && pendente(g, usuarioId))
                .collect(Collectors.toMap(GastoCompartilhado::getId, Function.identity()));
        return notificacoes.findByDestinatarioIdOrderByCriadaEmDesc(usuarioId).stream()
                .filter(n -> porId.containsKey(n.gastoId()))
                .map(n -> new NotificacaoResponse(n.id(), n.gastoId(), porId.get(n.gastoId()).getNome(),
                        n.remetenteNome(), n.criadaEm(), n.lida(), porId.get(n.gastoId()).getParticipacoes().stream()
                        .anyMatch(p -> p.getUsuarioId().equals(usuarioId) && p.getStatus() == StatusParticipacaoGasto.PENDENTE)))
                .toList();
    }

    public void marcarLida(String id, String usuarioId) {
        var n = notificacoes.findById(id).filter(item -> item.destinatarioId().equals(usuarioId))
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Notificação não encontrada."));
        notificacoes.save(new Notificacao(n.id(), n.destinatarioId(), n.gastoId(), n.remetenteNome(), n.criadaEm(), true));
    }

    private boolean pendente(GastoCompartilhado gasto, String usuarioId) {
        return gasto.getParticipacoes().stream().anyMatch(p -> p.getUsuarioId().equals(usuarioId)
                && p.getStatus() != StatusParticipacaoGasto.RECUSADO && !p.isPago());
    }

    private ResponseStatusException erro(HttpStatus status, String mensagem) {
        return new ResponseStatusException(status, mensagem);
    }
}
