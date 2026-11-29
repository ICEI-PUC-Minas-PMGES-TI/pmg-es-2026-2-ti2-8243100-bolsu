package com.bolsu.BolsuAPI.repository;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import com.bolsu.BolsuAPI.model.Notificacao;

public interface NotificacaoRepository extends MongoRepository<Notificacao, String> {
    List<Notificacao> findByDestinatarioIdOrderByCriadaEmDesc(String destinatarioId);
}
