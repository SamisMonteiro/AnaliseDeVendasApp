package com.example.analisedevendasapp;

import java.util.UUID;

/**
 * Modelo de um produto cadastrado.
 * Antes os produtos eram salvos como texto formatado; agora cada
 * produto é um objeto com campos próprios, o que evita erros de
 * leitura (parse) e permite duplicados e edição pelo id.
 */
public class Produto {

    private String id;
    private String nome;
    private String categoria;
    private double precoCompra;
    private double precoVenda;
    private int quantidade;

    public Produto(String nome, String categoria, double precoCompra,
                   double precoVenda, int quantidade) {
        this(UUID.randomUUID().toString(), nome, categoria,
                precoCompra, precoVenda, quantidade);
    }

    public Produto(String id, String nome, String categoria, double precoCompra,
                   double precoVenda, int quantidade) {
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        this.precoCompra = precoCompra;
        this.precoVenda = precoVenda;
        this.quantidade = quantidade;
    }

    /** Lucro de uma unidade. */
    public double getLucroUnitario() {
        return precoVenda - precoCompra;
    }

    /** Lucro considerando a quantidade vendida. */
    public double getLucroTotal() {
        return getLucroUnitario() * quantidade;
    }

    /** Total gasto na compra (custo). */
    public double getCustoTotal() {
        return precoCompra * quantidade;
    }

    /** Total recebido na venda (receita). */
    public double getReceitaTotal() {
        return precoVenda * quantidade;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public double getPrecoCompra() {
        return precoCompra;
    }

    public void setPrecoCompra(double precoCompra) {
        this.precoCompra = precoCompra;
    }

    public double getPrecoVenda() {
        return precoVenda;
    }

    public void setPrecoVenda(double precoVenda) {
        this.precoVenda = precoVenda;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }
}
