package com.bolsu.BolsuAPI.dto;

import java.time.Instant;

public record NotificacaoResponse(String id, String gastoId, String gastoNome,
                                  String remetenteNome, Instant criadaEm, boolean lida,
                                  boolean convitePendente) {}
