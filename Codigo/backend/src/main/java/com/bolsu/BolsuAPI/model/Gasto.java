package com.bolsu.BolsuAPI.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Document(collection = "gastos")
public class Gasto {

    @Id
    private String id;
    private String usuarioId;
    private String categoria;
    private double valor;
    private LocalDate data;
    private String descricao;
    private IconeGasto icone;

    public Gasto(String categoria, double valor, LocalDate data, String descricao) {
        this.categoria = categoria;
        this.valor = valor;
        this.data = data;
        this.descricao = descricao;
    }

    public String getUsuarioId() { return usuarioId; }
    public void setUsuarioId(String usuarioId) { this.usuarioId = usuarioId; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }
    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public IconeGasto getIcone() { return icone; }
    public void setIcone(IconeGasto icone) { this.icone = icone; }
}
