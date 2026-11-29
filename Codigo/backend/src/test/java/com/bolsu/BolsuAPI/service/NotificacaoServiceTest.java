package com.bolsu.BolsuAPI.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import com.bolsu.BolsuAPI.model.*;
import com.bolsu.BolsuAPI.repository.*;

class NotificacaoServiceTest {
    private final GastoCompartilhadoRepository gastos = mock(GastoCompartilhadoRepository.class);
    private final NotificacaoRepository notificacoes = mock(NotificacaoRepository.class);
    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final NotificacaoService service = new NotificacaoService(gastos, notificacoes, usuarios, Clock.systemUTC());
    private GastoCompartilhado gasto;
    private ParticipacaoGasto convidado;

    @BeforeEach
    void preparar() {
        gasto = new GastoCompartilhado();
        gasto.setId("g1");
        gasto.setNome("Mercado");
        gasto.setCriadorId("u1");
        gasto.setStatus(StatusGastoCompartilhado.ATIVO);
        convidado = new ParticipacaoGasto("u2", StatusParticipacaoGasto.PENDENTE);
        gasto.setParticipacoes(List.of(new ParticipacaoGasto("u1", StatusParticipacaoGasto.ACEITO), convidado));
        when(gastos.findById("g1")).thenReturn(Optional.of(gasto));
    }

    @Test
    void enviaLembretePersistidoEReenviaSemDuplicar() {
        service.notificar("g1", "u1", "u2");
        convidado.setStatus(StatusParticipacaoGasto.ACEITO);
        service.notificar("g1", "u1", "u2");
        var captor = org.mockito.ArgumentCaptor.forClass(Notificacao.class);
        verify(notificacoes, times(2)).save(captor.capture());
        assertThat(captor.getAllValues()).allSatisfy(n -> {
            assertThat(n.id()).isEqualTo("g1:u2");
            assertThat(n.destinatarioId()).isEqualTo("u2");
            assertThat(n.lida()).isFalse();
        });
    }

    @Test
    void impedeEnvioPorOutroUsuario() {
        assertThatThrownBy(() -> service.notificar("g1", "u2", "u1"))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("403");
        verifyNoInteractions(notificacoes);
    }

    @Test
    void impedeEnvioParaSiMesmoOuNaoParticipante() {
        assertThatThrownBy(() -> service.notificar("g1", "u1", "u1")).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> service.notificar("g1", "u1", "u3")).isInstanceOf(ResponseStatusException.class);
        verifyNoInteractions(notificacoes);
    }

    @Test
    void impedeLembretesParaPagosRecusadosEEncerrados() {
        convidado.setPago(true);
        assertThatThrownBy(() -> service.notificar("g1", "u1", "u2")).isInstanceOf(ResponseStatusException.class);
        convidado.setPago(false);
        convidado.setStatus(StatusParticipacaoGasto.RECUSADO);
        assertThatThrownBy(() -> service.notificar("g1", "u1", "u2")).isInstanceOf(ResponseStatusException.class);
        convidado.setStatus(StatusParticipacaoGasto.ACEITO);
        gasto.setStatus(StatusGastoCompartilhado.ENCERRADO);
        assertThatThrownBy(() -> service.notificar("g1", "u1", "u2")).isInstanceOf(ResponseStatusException.class);
        verifyNoInteractions(notificacoes);
    }

    @Test
    void listaSomenteLembretesDePendenciasAtuaisDoDestinatario() {
        when(gastos.findByParticipanteId("u2")).thenReturn(List.of(gasto));
        when(notificacoes.findByDestinatarioIdOrderByCriadaEmDesc("u2")).thenReturn(List.of(notificacao()));
        assertThat(service.listar("u2")).singleElement().satisfies(n -> {
            assertThat(n.gastoNome()).isEqualTo("Mercado");
            assertThat(n.convitePendente()).isTrue();
        });
        convidado.setPago(true);
        assertThat(service.listar("u2")).isEmpty();
        convidado.setPago(false);
        convidado.setStatus(StatusParticipacaoGasto.RECUSADO);
        assertThat(service.listar("u2")).isEmpty();
        convidado.setStatus(StatusParticipacaoGasto.ACEITO);
        gasto.setStatus(StatusGastoCompartilhado.ENCERRADO);
        assertThat(service.listar("u2")).isEmpty();
    }

    @Test
    void somenteDestinatarioPodeMarcarComoLida() {
        when(notificacoes.findById("g1:u2")).thenReturn(Optional.of(notificacao()));
        assertThatThrownBy(() -> service.marcarLida("g1:u2", "u1")).isInstanceOf(ResponseStatusException.class);
        verify(notificacoes, never()).save(any());
        service.marcarLida("g1:u2", "u2");
        verify(notificacoes).save(new Notificacao("g1:u2", "u2", "g1", "Ana", Instant.EPOCH, true));
    }

    private Notificacao notificacao() {
        return new Notificacao("g1:u2", "u2", "g1", "Ana", Instant.EPOCH, false);
    }
}
