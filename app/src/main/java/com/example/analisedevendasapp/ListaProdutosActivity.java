package com.example.analisedevendasapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ListaProdutosActivity extends AppCompatActivity {

    // ==========================
    // COMPONENTES DA INTERFACE
    // ==========================
    ListView listaProdutos;
    Button botaoVoltar;

    // ==========================
    // DADOS
    // ==========================
    ProdutoRepository repository;
    /** Textos exibidos na lista (títulos de categoria + produtos). */
    final ArrayList<String> textos = new ArrayList<>();
    /** Produto de cada linha; null nas linhas de título de categoria. */
    final ArrayList<Produto> itens = new ArrayList<>();
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_produtos);

        repository = new ProdutoRepository(this);

        // ==========================
        // CONECTAR ELEMENTOS
        // ==========================
        listaProdutos = findViewById(R.id.listaProdutos);
        botaoVoltar = findViewById(R.id.botaoVoltar);

        // ==========================
        // CONFIGURAR LISTA
        // ==========================
        adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_list_item_1,
                textos
        ) {
            @Override
            public boolean areAllItemsEnabled() {
                return false;
            }

            @Override
            public boolean isEnabled(int position) {
                // Títulos de categoria não são clicáveis.
                return itens.get(position) != null;
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                // Título de categoria um pouco mais apagado que o produto.
                view.setAlpha(itens.get(position) == null ? 0.6f : 1f);
                return view;
            }
        };
        listaProdutos.setAdapter(adapter);

        // Toque: editar o produto
        listaProdutos.setOnItemClickListener((parent, view, position, id) -> {
            Produto produto = itens.get(position);
            if (produto == null) {
                return;
            }
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra(MainActivity.EXTRA_PRODUTO_ID, produto.getId());
            startActivity(intent);
        });

        // Toque longo: excluir o produto (com confirmação)
        listaProdutos.setOnItemLongClickListener((parent, view, position, id) -> {
            Produto produto = itens.get(position);
            if (produto == null) {
                return false;
            }
            confirmarExclusao(produto);
            return true;
        });

        // ==========================
        // BOTÃO VOLTAR
        // ==========================
        botaoVoltar.setOnClickListener(v -> finish());

        // Ativar seta na barra superior (se disponível)
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recarrega ao voltar da edição, para mostrar os dados novos.
        carregarProdutos();
    }

    private void carregarProdutos() {
        textos.clear();
        itens.clear();

        List<Produto> produtos = repository.listar();

        if (produtos.isEmpty()) {
            textos.add("Nenhum produto cadastrado ainda.");
            itens.add(null);
            adapter.notifyDataSetChanged();
            return;
        }

        // Agrupa por categoria, mantendo a ordem de cadastro dentro dela.
        Map<String, List<Produto>> porCategoria = new LinkedHashMap<>();
        for (Produto produto : produtos) {
            porCategoria
                    .computeIfAbsent(produto.getCategoria(), c -> new ArrayList<>())
                    .add(produto);
        }

        // Categorias em ordem alfabética
        List<String> categorias = new ArrayList<>(porCategoria.keySet());
        Collections.sort(categorias);

        for (String categoria : categorias) {
            textos.add("📦 " + categoria.toUpperCase());
            itens.add(null);

            for (Produto produto : porCategoria.get(categoria)) {
                textos.add(descrever(produto));
                itens.add(produto);
            }
        }

        adapter.notifyDataSetChanged();
    }

    private String descrever(Produto p) {
        return p.getNome() + " | " + p.getCategoria()
                + "\nCompra: " + Moeda.formatar(p.getPrecoCompra())
                + " | Venda: " + Moeda.formatar(p.getPrecoVenda())
                + " | Qtd: " + p.getQuantidade()
                + "\nLucro: " + Moeda.formatar(p.getLucroTotal())
                + " (" + Moeda.formatar(p.getLucroUnitario()) + " por unidade)";
    }

    private void confirmarExclusao(Produto produto) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir produto")
                .setMessage("Excluir \"" + produto.getNome() + "\"? "
                        + "Essa ação não pode ser desfeita.")
                .setPositiveButton("Excluir", (dialog, which) -> {
                    repository.excluir(produto.getId());
                    carregarProdutos();
                    Toast.makeText(this, "Produto excluído", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    // ==========================
    // AÇÃO DA SETA SUPERIOR
    // ==========================
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
