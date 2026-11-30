# Bolsu

Solução digital para auxiliar jovens universitários no controle e planejamento de suas finanças pessoais, facilitando o registro, a organização e a visualização dos gastos e contribuindo para uma maior compreensão de seus hábitos financeiros.

## Alunos integrantes da equipe

* [Diego Vitor Pinto Mariano Portella](https://github.com/diegovitorportella)
* [Emanuel Phillipe Ribeiro Ferreira Carvalho](https://github.com/emanuel-phillipe)
* [Gabriela Pinheiro Pierazolli](https://github.com/gpierazolli)
* [Giovanna Marques Freire Barbosa](https://github.com/giomfb07)
* [Maria Fernanda Melo e Reis](https://github.com/mafemelo)
* [Nubia Torres de Oliveira](https://github.com/nubyoli)

## Professores responsáveis

* Danilo de Quadros Maia Filho
* Diego Augusto de Faria Barros
* Laís Soares Caldeira

## Instruções de utilização

Para executar o Bolsu localmente, instale o **JDK 25**, o **Node.js 22.18 ou superior** e tenha uma instância do **MongoDB** disponível.

1. Configure a conexão com o MongoDB na propriedade `spring.mongodb.uri` do arquivo `Codigo/backend/src/main/resources/application.properties`.
2. Na pasta `Codigo/backend`, execute `.\mvnw.cmd spring-boot:run` no Windows ou `./mvnw spring-boot:run` no Linux/macOS. As dependências serão baixadas automaticamente.
3. Em outro terminal, acesse `Codigo/frontend`, copie `.env.example` para `.env` e execute `npm ci` seguido de `npm run dev`.
4. Acesse http://localhost:3000 no navegador, crie uma conta e faça login para começar a registrar e acompanhar seus gastos.

Mantenha os dois terminais em execução durante o uso da aplicação.
