package com.bolsu.BolsuAPI.model;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "notificacoes")
public record Notificacao(@Id String id, @Indexed String destinatarioId, String gastoId,
                          String remetenteNome, Instant criadaEm, boolean lida) {}
