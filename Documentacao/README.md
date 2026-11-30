# Documentação do Projeto - Bolsu

O software foi criado como requisito para a disciplina de Trabalho Interdisciplinar: Desenvolvimento Centrado no Usuário, e partiu da premissa de priorização das experiências de interação do usuário como ponto principal do desenvolvimento. 

# Contexto 
A construção da plataforma foi dividida em duas principais fases: estratégia e implementação. Na primeira, foi utilizada a abordagem de Design Thinking, que orienta a identificação e o detalhamento de problemas potenciais a partir da perspectiva do usuário, bem como a elaboração de uma proposta de solução. Na segunda, foi utilizada a abordagem do Desenvolvimento Ágil, que divide o trabalho em sprints que resultam na entrega de software pronto e funcional. 

## Problema
Jovens universitários frequentemente apresentam dificuldades em controlar seus gastos mensais, além disso, muitos nunca tiveram educação financeira, e devido a isso não conseguem controlar e analisar os próprios gastos de modo eficiente. Grande parte dos bancos tradicionais oferecem, em sua grande maioria, funcionalidades relacionadas a extratos financeiros, mas não apresentam opções para o planejamento e visualização de gastos por categoria. Essa dificuldade se torna ainda maior diante da rotina universitária, na qual os jovens possuem diversos tipos de despesas, como alimentação, transporte, lazer, estudos e assinaturas, muitas vezes com valores e frequências diferentes.

## Objetivo
Desenvolver uma solução digital que auxilie jovens universitários no controle e planejamento de suas finanças pessoais, facilitando o registro, a organização e a visualização dos gastos e contribuindo para uma maior compreensão de seus hábitos financeiros.

Específicos
* Facilitar o registro das despesas, tornando o acompanhamento dos gastos mais simples e rápido para o usuário.
* Organizar os gastos por categorias, permitindo que o estudante identifique com maior facilidade onde sua renda está sendo utilizada.
* Auxiliar no planejamento financeiro mensal, permitindo que o usuário acompanhe sua renda, despesas e limites de gastos.
* Possibilitar o estabelecimento de metas financeiras, incentivando o usuário a definir objetivos e acompanhar seu progresso.

## Justificativa
Educação e controle financeiro podem ser tópicos novos para o cenário de jovens universitários. Muitos acabam endividados sem saber como utilizar um cartão de crédito. No entanto, esse problema vai além de apenas atrasar para pagar a fatura, ou a falta de organização dos gastos, o endividamento compromete também a saúde mental dos estudantes, e em muitos casos resultam no aumento da evasão escolar. Em pesquisa levantada pela Folha de S.Paulo os dados apresentam um cenário que requer atenção
> Segundo o recém-lançado IFEUP (Índice Fecap de Endividamento Universitário Paulista), realizado com 3.248 estudantes de instituições públicas e privadas do estado entre janeiro e março de 2026, 68,4% têm alguma dívida ativa e convivem com um cenário de vulnerabilidade financeira. Para o professor El Khatib, os primeiros anos de autonomia financeira são determinantes para o futuro do estudante. "Se essas questões não forem tratadas adequadamente desde cedo, o aluno pode carregar consequências financeiras por toda a vida." (Leite, 2026, Folha de S.Paulo).

## Público Alvo
O público-alvo do projeto é composto principalmente por jovens universitários, especialmente estudantes que estão iniciando ou consolidando sua independência financeira e que possuem dificuldades para organizar, acompanhar e planejar seus gastos mensais. O sistema é direcionado tanto para estudantes que já possuem alguma fonte de renda, como salário, estágio, bolsa ou auxílio, quanto para aqueles que dependem de recursos fornecidos pela família.

# Especificações técnicas

## Matriz CSD e MAPA DE STAKEHOLDERS
![Matriz CSD de Mapa de stakeholders](img/Matriz.jpg)

## Personas

![Persona 1](img/p1.png)

![Persona 2](img/p2.png)

![Persona 3](img/p3.png)

![Persona 4](img/p4.png)

## Roteiro de Entrevistas

![Roteiro de Entrevistas](img/RoteiroEntrevistas.jpg)

# Arquitetura e Modelo de Dados

## Arquitetura

O sistema utiliza uma arquitetura cliente-servidor, dividida em três partes:

| Camada | Tecnologias | Responsabilidade |
|---|---|---|
| Frontend | React, TypeScript, TanStack Start, TanStack Router, React Query e Tailwind CSS | Exibir as telas, receber as ações do usuário e consumir a API. |
| Backend | Java 25, Spring Boot, Spring Security e Spring Data MongoDB | Autenticar usuários, aplicar regras de negócio e acessar os dados. |
| Banco de dados | MongoDB | Persistir usuários, registros financeiros, gastos compartilhados e notificações. |

O frontend se comunica com o backend por requisições HTTP com dados em JSON. Nas operações protegidas, envia o token JWT no cabeçalho `Authorization`.

```mermaid
flowchart LR
    U[Usuário] --> F[Frontend React]
    F -->|HTTP e JSON| C[Controllers da API]
    C --> S[Services: regras de negócio]
    S --> R[Repositories]
    R --> M[(MongoDB)]
```

No backend, o código está organizado nos seguintes pacotes:

| Pacote | Finalidade |
|---|---|
| `controller` | Receber requisições e retornar respostas HTTP. |
| `service` | Executar validações e regras de negócio. |
| `repository` | Consultar e persistir documentos no MongoDB. |
| `model` | Representar os documentos e objetos de domínio. |
| `dto` | Definir os dados recebidos e retornados pela API. |
| `security` | Gerar e validar tokens de autenticação. |
| `configuration` | Configurar segurança, CORS e outros recursos. |
| `exception` | Tratar erros e padronizar respostas. |

## Modelo de dados

O Bolsu utiliza um modelo não relacional, orientado a documentos. Os dados são organizados em coleções do MongoDB.

| Coleção | Campos principais | Finalidade |
|---|---|---|
| `usuarios` | `id`, `nome_completo`, `slug`, `email`, `senha`, `celular`, `dadosAcademicos`, `dadosFinanceiros` | Armazenar a conta e as referências aos dados complementares. |
| `dados_academicos` | `id`, `instituicao`, `campus`, `curso`, `semestre` | Armazenar o perfil acadêmico. |
| `dados_financeiros` | `id`, `faixaRendaMensal`, `fontesRenda`, `objetivos` | Armazenar as informações financeiras do cadastro. |
| `gastos` | `id`, `usuarioId`, `categoria`, `valor`, `data`, `descricao` | Registrar despesas pessoais. |
| `entradas` | `id`, `usuarioId`, `descricao`, `valor`, `data` | Registrar receitas. |
| `orcamentos` | `id`, `usuarioId`, `mes`, `limiteMensal` | Definir o orçamento mensal do usuário. |
| `limitesCategoria` | `id`, `usuarioId`, `categoria`, `limite` | Definir limites de despesas por categoria. |
| `metas` | `id`, `usuarioId`, `nome`, `valorDesejado`, `valorGuardado`, `prazo` | Acompanhar objetivos de economia. |
| `missoes` | `id`, `tipo`, `titulo`, `descricao`, `objetivo`, `unidade`, `periodicidade`, `recompensaMoedas`, `ordem`, `ativa`, `nivelMinimo` | Definir os desafios disponíveis. |
| `conclusoes_missoes` | `id`, `usuarioId`, `moedas` | Registrar conclusões de missões e recompensas. |
| `gastos_compartilhados` | `id`, `criadorId`, `nome`, `descricao`, `valorTotal`, `status`, `participacoes`, `criadoEm`, `encerradoEm` | Armazenar as divisões entre usuários. |
| `notificacoes` | `id`, `destinatarioId`, `gastoId`, `remetenteNome`, `criadaEm`, `lida` | Armazenar lembretes de pagamentos pendentes. |


## Exemplos de documentos


### Gasto pessoal

```json
{
  "_id": "gasto-001",
  "usuarioId": "usuario-001",
  "categoria": "Alimentação",
  "valor": 25.5,
  "data": "2026-11-29",
  "descricao": "Almoço na faculdade"
}
```

### Meta financeira

```json
{
  "_id": "meta-001",
  "usuarioId": "usuario-001",
  "nome": "Comprar um notebook",
  "valorDesejado": 300000,
  "valorGuardado": 75000,
  "prazo": "2027-06-30"
}
```

### Gasto compartilhado

```json
{
  "_id": "compartilhado-001",
  "criadorId": "usuario-001",
  "nome": "Compras da república",
  "descricao": "Produtos de limpeza",
  "valorTotal": 120.0,
  "status": "ATIVO",
  "participacoes": [
    {
      "usuarioId": "usuario-001",
      "status": "ACEITO",
      "pago": true
    },
    {
      "usuarioId": "usuario-002",
      "status": "ACEITO",
      "pago": false
    }
  ],
  "criadoEm": "2026-11-29T14:00:00",
  "encerradoEm": null
}
```

### Notificação

```json
{
  "_id": "compartilhado-001:usuario-002",
  "destinatarioId": "usuario-002",
  "gastoId": "compartilhado-001",
  "remetenteNome": "Ana",
  "criadaEm": "2026-11-29T17:05:00Z",
  "lida": false
}
```

## Principais endpoints

| Método | Endpoint | Finalidade |
|---|---|---|
| `POST` | `/users` | Cadastrar usuário. |
| `POST` | `/auth/login` | Autenticar usuário. |
| `GET` | `/users/current` | Consultar o usuário autenticado. |
| `PUT` | `/users/current/registration-configs` | Salvar informações financeiras do cadastro. |
| `GET`, `POST` | `/gastos` | Consultar e cadastrar gastos. |
| `DELETE` | `/gastos/{id}` | Excluir gasto. |
| `GET` | `/resumo` | Consultar resumo financeiro mensal. |
| `GET`, `POST` | `/entradas` | Consultar e cadastrar receitas. |
| `PUT`, `DELETE` | `/entradas/{id}` | Atualizar e excluir receitas. |
| `GET`, `PUT` | `/orcamento` | Consultar e definir orçamento. |
| `GET`, `PUT` | `/limites-categoria` | Consultar e definir limites por categoria. |
| `GET`, `POST` | `/api/metas` | Consultar e cadastrar metas. |
| `PUT` | `/api/metas/{id}` | Atualizar uma meta. |
| `GET` | `/api/missoes/painel` | Consultar o painel de missões. |
| `PUT` | `/api/missoes/{id}/conclusao` | Registrar conclusão de missão. |
| `GET`, `POST` | `/api/gastos-compartilhados` | Consultar o painel e criar uma divisão. |
| `POST` | `/api/gastos-compartilhados/{gastoId}/convite/aceitar` | Aceitar convite. |
| `POST` | `/api/gastos-compartilhados/{gastoId}/convite/recusar` | Recusar convite. |
| `PATCH` | `/api/gastos-compartilhados/{gastoId}/meu-pagamento` | Atualizar a confirmação da própria cota. |
| `POST` | `/api/gastos-compartilhados/{gastoId}/encerrar` | Encerrar gasto. |
| `POST` | `/api/gastos-compartilhados/{gastoId}/participantes/{destinatarioId}/notificar` | Enviar lembrete. |
| `GET` | `/api/notificacoes` | Consultar notificações do usuário. |
| `PATCH` | `/api/notificacoes/{id}/lida` | Marcar notificação como lida. |


# Deploy

O deploy da aplicação foi dividido entre duas plataformas: o Render para hospedar o backend e a Vercel para disponibilizar o frontend. Dessa forma, a interface acessada pelos usuários e a API responsável pelas regras de negócio são executadas em ambientes separados, comunicando-se por meio de requisições HTTP.

No Render, o backend foi publicado utilizando Docker para padronizar o ambiente de compilação e execução da aplicação Java. O Dockerfile possui duas etapas: a primeira utiliza Maven e Java 25 para baixar as dependências e gerar o arquivo JAR; a segunda utiliza uma imagem com o ambiente de execução Java, recebe o JAR gerado e inicia a aplicação. Essa organização mantém as ferramentas de compilação fora da imagem final utilizada para executar o backend.

O frontend foi publicado na Vercel, que disponibiliza a interface web para acesso pelo navegador. As variáveis de ambiente foram aplicadas separadamente em cada uma das plataformas, conforme as necessidades das aplicações, permitindo configurar os serviços para o ambiente de produção.

Para permitir a comunicação entre as aplicações hospedadas em endereços diferentes, o CORS do backend foi configurado apontando para o endereço do frontend na Vercel. Essa configuração permite que o navegador realize as requisições da interface para a API. Além disso, o IP do backend foi incluído na lista de acesso permitida do MongoDB, autorizando a conexão do serviço hospedado no Render com o banco de dados.

O arquivo `Codigo/backend/Dockerfile` utilizado no deploy contém:

```dockerfile
FROM maven:3.9-eclipse-temurin-25 AS build

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline

COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:25-jre

WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
```

# Vídeo de Apresentação

[Assistir ao vídeo de demonstração](video/video-apresentacao-bolsu.mp4)

