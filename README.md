# Análise de Vendas App

## Aplicativo Android

Aplicativo desenvolvido em Java no Android Studio com o objetivo de realizar cadastro e análise de produtos, permitindo visualizar informações importantes para tomada de decisão.

---

## Funcionalidades

- Cadastro de produtos com:
  - Nome
  - Categoria
  - Preço de compra
  - Preço de venda
  - Quantidade vendida
- Validação dos campos (preços e quantidade), sem fechar o app com valor inválido
- Cálculo automático de lucro por unidade e total (considerando a quantidade)
- Armazenamento local dos dados em JSON (SharedPreferences), com migração automática dos dados salvos no formato antigo
- Listagem de produtos organizados por categoria
- Edição de produto (toque no item da lista) e exclusão com confirmação (toque longo)
- Dashboard com análise de vendas, com filtro por categoria e três tipos de relatório:
  - Resumo Geral: lucro total, margem de lucro (sobre a venda), markup (sobre o custo), produto mais lucrativo, produto com menor lucro e Top 3
  - Por Categoria: lucro, margem, receita e custo de cada categoria
  - Por Produto: ranking completo de produtos pelo lucro

---

## Como testar

1. Abra o aplicativo
2. Cadastre um produto (nome, categoria, preços e quantidade vendida)
3. Acesse a tela "Ver produtos cadastrados" — toque num produto para editar, toque longo para excluir
4. Acesse a tela "Análise de Vendas", escolha o tipo de relatório e o filtro de categoria
5. Toque em "Gerar Análise" e visualize os dados calculados automaticamente

---

## Objetivo

O projeto foi desenvolvido como trabalho acadêmico com o objetivo de aplicar conceitos de:

- Programação mobile
- Manipulação de dados
- Estruturação de aplicações Android
- Análise de informações

---

## Melhorias futuras

- Importação de planilhas (CSV/Excel)
- Gráficos de análise
- Interface mais avançada
- Banco de dados (SQLite ou Firebase)

---

## Tecnologias utilizadas

- Java
- Android Studio
- SharedPreferences (dados salvos em JSON)

---

## Interface do App

![Tela do aplicativo](app-preview.png)

![Tela de análise do aplicativo](app-preview2.png)

---

## Estrutura do Projeto

app/
 └── src/
      └── main/
           ├── java/
           ├── res/
           └── AndroidManifest.xml

---

## Desenvolvido por

Samis Monteiro
