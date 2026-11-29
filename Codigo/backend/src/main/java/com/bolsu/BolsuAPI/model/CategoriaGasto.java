package com.bolsu.BolsuAPI.model;

public enum CategoriaGasto {
    BANDEJAO("RU / Bandejão", "restaurante universitário, RU, bandejão"),
    LANCHES("Lanches", "lanchonete, café, padaria, fast food, delivery de lanche"),
    TRANSPORTE("Transporte", "deslocamentos do dia a dia: ônibus, metrô, Uber, táxi, combustível e estacionamento"),
    ROLES("Rolês", "bar, festa, show, cinema e lazer"),
    IMPRESSOES("Xerox / Impressões", "cópias, impressão e encadernação"),
    MATERIAIS("Materiais", "livros, papelaria e materiais de estudo"),
    ASSINATURAS("Assinaturas", "serviços digitais, streaming ou software por assinatura"),
    MORADIA("Moradia", "aluguel, condomínio, contas de água, luz e gás"),
    MERCADO("Mercado", "supermercado, feira, hortifruti e compras de alimentos para casa"),
    SAUDE("Saúde", "farmácia, medicamentos, consultas, exames, dentista e plano de saúde"),
    EDUCACAO("Educação", "mensalidade escolar, matrícula, cursos e taxas de prova; materiais de estudo ficam em Materiais"),
    CUIDADOS_PESSOAIS("Cuidados pessoais", "cabeleireiro, barbearia, cosméticos e higiene pessoal"),
    VESTUARIO("Roupas e calçados", "roupas, sapatos, acessórios e ajustes de roupa"),
    PETS("Pets", "ração, acessórios para animais, banho e tosa e veterinário"),
    VIAGENS("Viagens", "hotel, hostel, voo e passagem intermunicipal ou interestadual de viagem"),
    OUTROS("Outros", "gasto identificável que não se encaixa em nenhuma das outras categorias"),
    SEM_CATEGORIA(null, "título ambíguo ou sem informação suficiente para identificar o gasto");

    private final String nome;
    private final String exemplos;

    CategoriaGasto(String nome, String exemplos) {
        this.nome = nome;
        this.exemplos = exemplos;
    }

    public String nome() {
        return nome;
    }

    public String exemplos() {
        return exemplos;
    }
}
