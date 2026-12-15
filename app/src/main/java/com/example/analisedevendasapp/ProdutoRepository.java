package com.example.analisedevendasapp;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Guarda os produtos em JSON no SharedPreferences.
 *
 * Formato novo: chave "lista_json" com um array de objetos.
 * Isso preserva a ordem de cadastro e permite produtos repetidos,
 * diferente do StringSet antigo.
 *
 * Migração: se ainda existir a chave antiga "lista" (StringSet com
 * textos no formato "nome | categoria\nCompra: R$x | Venda: R$y |
 * Lucro: R$z"), os produtos são convertidos uma única vez para o
 * formato novo e a chave antiga é apagada.
 */
public class ProdutoRepository {

    private static final String ARQUIVO = "produtos";
    private static final String CHAVE_JSON = "lista_json";
    private static final String CHAVE_LEGADA = "lista";

    private final SharedPreferences preferences;

    public ProdutoRepository(Context context) {
        preferences = context.getSharedPreferences(ARQUIVO, Context.MODE_PRIVATE);
    }

    /** Todos os produtos, na ordem em que foram cadastrados. */
    public List<Produto> listar() {
        String json = preferences.getString(CHAVE_JSON, null);
        if (json == null) {
            return migrarDadosAntigos();
        }
        return lerJson(json);
    }

    public Produto buscarPorId(String id) {
        if (id == null) {
            return null;
        }
        for (Produto produto : listar()) {
            if (id.equals(produto.getId())) {
                return produto;
            }
        }
        return null;
    }

    /** Insere um produto novo ou atualiza o existente com o mesmo id. */
    public void salvar(Produto produto) {
        List<Produto> produtos = listar();
        boolean atualizado = false;
        for (int i = 0; i < produtos.size(); i++) {
            if (produtos.get(i).getId().equals(produto.getId())) {
                produtos.set(i, produto);
                atualizado = true;
                break;
            }
        }
        if (!atualizado) {
            produtos.add(produto);
        }
        gravar(produtos);
    }

    public void excluir(String id) {
        List<Produto> produtos = listar();
        produtos.removeIf(p -> p.getId().equals(id));
        gravar(produtos);
    }

    // ==========================
    // LEITURA / GRAVAÇÃO EM JSON
    // ==========================

    private List<Produto> lerJson(String json) {
        List<Produto> produtos = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                produtos.add(new Produto(
                        obj.optString("id"),
                        obj.optString("nome"),
                        obj.optString("categoria"),
                        obj.optDouble("precoCompra", 0),
                        obj.optDouble("precoVenda", 0),
                        obj.optInt("quantidade", 1)
                ));
            }
        } catch (JSONException e) {
            // JSON corrompido: devolve lista vazia em vez de fechar o app.
            return new ArrayList<>();
        }
        return produtos;
    }

    private void gravar(List<Produto> produtos) {
        JSONArray array = new JSONArray();
        try {
            for (Produto p : produtos) {
                JSONObject obj = new JSONObject();
                obj.put("id", p.getId());
                obj.put("nome", p.getNome());
                obj.put("categoria", p.getCategoria());
                obj.put("precoCompra", p.getPrecoCompra());
                obj.put("precoVenda", p.getPrecoVenda());
                obj.put("quantidade", p.getQuantidade());
                array.put(obj);
            }
        } catch (JSONException e) {
            return;
        }
        preferences.edit().putString(CHAVE_JSON, array.toString()).apply();
    }

    // ==========================
    // MIGRAÇÃO DO FORMATO ANTIGO
    // ==========================

    private List<Produto> migrarDadosAntigos() {
        List<Produto> produtos = new ArrayList<>();
        Set<String> antigos = preferences.getStringSet(CHAVE_LEGADA, null);
        if (antigos != null) {
            for (String item : antigos) {
                Produto produto = converterTextoAntigo(item);
                if (produto != null) {
                    produtos.add(produto);
                }
            }
        }
        // Grava já no formato novo (mesmo vazia) e apaga a chave antiga,
        // para a migração acontecer uma única vez.
        gravar(produtos);
        preferences.edit().remove(CHAVE_LEGADA).apply();
        return produtos;
    }

    /**
     * Converte um item do formato antigo:
     * "nome | categoria\nCompra: R$10,00 | Venda: R$15,00 | Lucro: R$5,00"
     * A quantidade não existia, então entra como 1.
     */
    private Produto converterTextoAntigo(String item) {
        try {
            String[] linhas = item.split("\n");
            if (linhas.length < 2) {
                return null;
            }

            // Último " | " da primeira linha separa nome e categoria
            // (assim um "|" no nome do produto não quebra a leitura).
            int separador = linhas[0].lastIndexOf(" | ");
            if (separador < 0) {
                return null;
            }
            String nome = linhas[0].substring(0, separador).trim();
            String categoria = linhas[0].substring(separador + 3).trim();

            double compra = 0;
            double venda = 0;
            for (String parte : linhas[1].split("\\|")) {
                String texto = parte.trim();
                if (texto.startsWith("Compra:")) {
                    compra = lerValor(texto.substring("Compra:".length()));
                } else if (texto.startsWith("Venda:")) {
                    venda = lerValor(texto.substring("Venda:".length()));
                }
                // O lucro antigo é ignorado: ele é recalculado dos preços.
            }

            if (nome.isEmpty()) {
                return null;
            }
            return new Produto(nome, categoria, compra, venda, 1);
        } catch (Exception e) {
            return null;
        }
    }

    /** Lê valores como " R$1.234,56" ou " R$10,00". */
    private double lerValor(String texto) {
        String valor = texto.replace("R$", "").trim();
        if (valor.contains(",")) {
            // Vírgula é o separador decimal; pontos são de milhar.
            valor = valor.replace(".", "").replace(",", ".");
        }
        return Double.parseDouble(valor);
    }
}
