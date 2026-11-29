package com.bolsu.BolsuAPI.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum IconeGasto {
    REFEICAO("restaurante, almoço, jantar, RU ou bandejão"),
    LANCHE("pizza, hambúrguer ou lanche rápido"),
    CAFE("cafeteria, café ou padaria"),
    MERCADO("supermercado, feira ou compras de alimentos"),
    DELIVERY("entrega de comida ou taxa de entrega"),
    BEBIDA("bar, cerveja ou bebidas"),
    ONIBUS("ônibus ou passagem rodoviária local"),
    TREM("metrô ou trem"),
    CARRO("Uber, táxi, aluguel ou manutenção de carro"),
    COMBUSTIVEL("gasolina, etanol ou recarga de veículo"),
    ESTACIONAMENTO("estacionamento ou zona azul"),
    BICICLETA("bicicleta, aluguel ou conserto de bicicleta"),
    AVIAO("voo ou passagem aérea"),
    HOSPEDAGEM("hotel, hostel ou hospedagem de viagem"),
    MORADIA("aluguel, condomínio ou mudança"),
    ENERGIA("conta de luz ou eletricidade"),
    AGUA("conta de água ou gás doméstico"),
    INTERNET("internet, celular ou recarga de dados"),
    ASSINATURA("assinatura digital, streaming ou software"),
    IMPRESSAO("xerox, impressão ou encadernação"),
    LIVRO("livro, apostila ou e-book"),
    PAPELARIA("caderno, caneta ou material escolar"),
    EDUCACAO("mensalidade, matrícula, curso ou taxa de prova"),
    FARMACIA("farmácia, remédios ou vitaminas"),
    SAUDE("consulta, exame, dentista ou plano de saúde"),
    ESPORTE("academia, treino ou prática esportiva"),
    ROUPA("roupa, calçado ou acessórios"),
    CUIDADOS_PESSOAIS("cabeleireiro, barbearia ou cosméticos"),
    PET("ração, veterinário ou produtos para animais"),
    PRESENTE("presente, lembrança ou flores"),
    CINEMA("cinema, teatro ou ingresso de exibição"),
    EVENTO("festa, show, balada ou festival"),
    ELETRONICO("computador, eletrônico ou acessórios de tecnologia"),
    MANUTENCAO("ferramentas, reparos domésticos ou assistência técnica"),
    TAXA("tarifa bancária, multa ou imposto"),
    GENERICO("título ambíguo ou gasto fora do catálogo");

    private final String exemplos;

    IconeGasto(String exemplos) {
        this.exemplos = exemplos;
    }

    public String exemplos() {
        return exemplos;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static IconeGasto porCodigo(String codigo) {
        return valueOf(codigo);
    }
}
