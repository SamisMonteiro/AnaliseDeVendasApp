package com.example.analisedevendasapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    /** Extra com o id do produto quando a tela abre em modo de edição. */
    public static final String EXTRA_PRODUTO_ID = "produto_id";

    // ==========================
    // COMPONENTES DA INTERFACE
    // ==========================
    TextView textTitulo;
    EditText editNome, editPrecoCompra, editPrecoVenda, editQuantidade;
    Button botaoSalvar, botaoVerProdutos, botaoAnalise;
    Spinner spinnerCategoria;

    // ==========================
    // DADOS
    // ==========================
    ProdutoRepository repository;
    /** Produto sendo editado; null quando é um cadastro novo. */
    Produto produtoEmEdicao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        repository = new ProdutoRepository(this);

        // ==========================
        // CONECTAR ELEMENTOS DA TELA
        // ==========================
        textTitulo = findViewById(R.id.textTitulo);
        editNome = findViewById(R.id.editNome);
        editPrecoCompra = findViewById(R.id.editPrecoCompra);
        editPrecoVenda = findViewById(R.id.editPrecoVenda);
        editQuantidade = findViewById(R.id.editQuantidade);

        botaoSalvar = findViewById(R.id.botaoSalvar);
        botaoVerProdutos = findViewById(R.id.botaoVerProdutos);
        botaoAnalise = findViewById(R.id.botaoAnalise);

        spinnerCategoria = findViewById(R.id.spinnerCategoria);

        // ==========================
        // CONFIGURAR SPINNER DE CATEGORIAS
        // ==========================
        ArrayAdapter<CharSequence> adapterCategoria = ArrayAdapter.createFromResource(
                this,
                R.array.categorias,
                android.R.layout.simple_spinner_item
        );

        adapterCategoria.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoria.setAdapter(adapterCategoria);

        // Quantidade padrão: 1
        editQuantidade.setText("1");

        // ==========================
        // MODO EDIÇÃO (veio da lista)
        // ==========================
        String produtoId = getIntent().getStringExtra(EXTRA_PRODUTO_ID);
        if (produtoId != null) {
            produtoEmEdicao = repository.buscarPorId(produtoId);
            if (produtoEmEdicao != null) {
                preencherFormulario(produtoEmEdicao);
            }
        }

        // ==========================
        // BOTÃO SALVAR PRODUTO
        // ==========================
        botaoSalvar.setOnClickListener(v -> salvarProduto());

        // ==========================
        // NAVEGAÇÃO ENTRE TELAS
        // ==========================

        // Tela de lista completa
        botaoVerProdutos.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ListaProdutosActivity.class);
            startActivity(intent);
        });

        // Tela de análise
        botaoAnalise.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AnaliseActivity.class);
            startActivity(intent);
        });
    }

    private void preencherFormulario(Produto produto) {
        textTitulo.setText("Editar Produto");
        botaoSalvar.setText("Salvar Alterações");
        // Na edição, os botões de navegação não fazem sentido.
        botaoVerProdutos.setVisibility(View.GONE);
        botaoAnalise.setVisibility(View.GONE);

        editNome.setText(produto.getNome());
        editPrecoCompra.setText(formatarParaEdicao(produto.getPrecoCompra()));
        editPrecoVenda.setText(formatarParaEdicao(produto.getPrecoVenda()));
        editQuantidade.setText(String.valueOf(produto.getQuantidade()));

        String[] categorias = getResources().getStringArray(R.array.categorias);
        for (int i = 0; i < categorias.length; i++) {
            if (categorias[i].equals(produto.getCategoria())) {
                spinnerCategoria.setSelection(i);
                break;
            }
        }
    }

    /** Mostra o preço com vírgula, do jeito que o usuário digita. */
    private String formatarParaEdicao(double valor) {
        return String.format(Locale.US, "%.2f", valor).replace(".", ",");
    }

    // ==========================
    // SALVAR (NOVO OU EDIÇÃO)
    // ==========================
    private void salvarProduto() {
        String nome = editNome.getText().toString().trim();
        String categoria = spinnerCategoria.getSelectedItem().toString();

        if (nome.isEmpty()) {
            Toast.makeText(this, "Informe o nome do produto", Toast.LENGTH_SHORT).show();
            editNome.requestFocus();
            return;
        }

        double compra;
        double venda;
        int quantidade;
        try {
            compra = lerPreco(editPrecoCompra.getText().toString());
            venda = lerPreco(editPrecoVenda.getText().toString());
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Preço inválido. Use só números, ex.: 10,50",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (compra < 0 || venda < 0) {
            Toast.makeText(this, "Os preços não podem ser negativos",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            quantidade = Integer.parseInt(editQuantidade.getText().toString().trim());
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Informe a quantidade vendida, ex.: 1",
                    Toast.LENGTH_SHORT).show();
            editQuantidade.requestFocus();
            return;
        }

        if (quantidade <= 0) {
            Toast.makeText(this, "A quantidade precisa ser maior que zero",
                    Toast.LENGTH_SHORT).show();
            editQuantidade.requestFocus();
            return;
        }

        if (produtoEmEdicao != null) {
            produtoEmEdicao.setNome(nome);
            produtoEmEdicao.setCategoria(categoria);
            produtoEmEdicao.setPrecoCompra(compra);
            produtoEmEdicao.setPrecoVenda(venda);
            produtoEmEdicao.setQuantidade(quantidade);
            repository.salvar(produtoEmEdicao);
            Toast.makeText(this, "Produto atualizado com sucesso!",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        repository.salvar(new Produto(nome, categoria, compra, venda, quantidade));
        Toast.makeText(this, "Produto salvo com sucesso!", Toast.LENGTH_SHORT).show();

        // Limpar campos para o próximo cadastro
        editNome.setText("");
        editPrecoCompra.setText("");
        editPrecoVenda.setText("");
        editQuantidade.setText("1");
        editNome.requestFocus();
    }

    /** Aceita "10", "10,50", "10.50" e "1.234,56". */
    private double lerPreco(String texto) {
        String valor = texto.trim().replace("R$", "").trim();
        if (valor.isEmpty()) {
            throw new NumberFormatException("vazio");
        }
        if (valor.contains(",")) {
            // Vírgula é o separador decimal; pontos são de milhar.
            valor = valor.replace(".", "").replace(",", ".");
        }
        return Double.parseDouble(valor);
    }
}
