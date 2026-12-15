package com.example.analisedevendasapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AnaliseActivity extends AppCompatActivity {

    // ==========================
    // COMPONENTES DA INTERFACE
    // ==========================
    Spinner spinnerRelatorio, spinnerCategoriaFiltro;
    Button botaoGerar, botaoVoltar;
    TextView textTotal, textCategoria, textRanking;

    // ==========================
    // DADOS
    // ==========================
    ProdutoRepository repository;

    private static final String TODAS_CATEGORIAS = "Todas as categorias";
    private static final String RELATORIO_RESUMO = "Resumo Geral";
    private static final String RELATORIO_CATEGORIA = "Por Categoria";
    private static final String RELATORIO_PRODUTO = "Por Produto";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analise);

        repository = new ProdutoRepository(this);

        // ==========================
        // CONEXÃO COM ELEMENTOS
        // ==========================
        spinnerRelatorio = findViewById(R.id.spinnerRelatorio);
        spinnerCategoriaFiltro = findViewById(R.id.spinnerCategoriaFiltro);
        botaoGerar = findViewById(R.id.botaoGerar);
        botaoVoltar = findViewById(R.id.botaoVoltar);

        textTotal = findViewById(R.id.textTotal);
        textCategoria = findViewById(R.id.textCategoria);
        textRanking = findViewById(R.id.textRanking);

        // ==========================
        // CONFIGURAÇÃO DOS SPINNERS
        // ==========================

        // Spinner de categorias (inclui opção geral)
        ArrayList<String> categorias = new ArrayList<>();
        categorias.add(TODAS_CATEGORIAS);
        categorias.addAll(Arrays.asList(
                getResources().getStringArray(R.array.categorias)));

        ArrayAdapter<String> adapterCategoria = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categorias
        );
        adapterCategoria.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoriaFiltro.setAdapter(adapterCategoria);

        // Tipos de relatório
        String[] tipos = {
                RELATORIO_RESUMO,
                RELATORIO_CATEGORIA,
                RELATORIO_PRODUTO
        };

        ArrayAdapter<String> adapterTipo = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                tipos
        );
        adapterTipo.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerRelatorio.setAdapter(adapterTipo);

        botaoVoltar.setOnClickListener(v -> finish());
        botaoGerar.setOnClickListener(v -> gerarRelatorio());
    }

    // ==========================
    // GERAÇÃO DO RELATÓRIO
    // ==========================
    private void gerarRelatorio() {
        String tipo = spinnerRelatorio.getSelectedItem().toString();
        String categoriaFiltro = spinnerCategoriaFiltro.getSelectedItem().toString();

        // Filtro exato por categoria (equals, não "contains").
        List<Produto> produtos = new ArrayList<>();
        for (Produto produto : repository.listar()) {
            if (TODAS_CATEGORIAS.equals(categoriaFiltro)
                    || categoriaFiltro.equals(produto.getCategoria())) {
                produtos.add(produto);
            }
        }

        if (produtos.isEmpty()) {
            textTotal.setText("Nenhum produto para analisar.");
            textCategoria.setText(TODAS_CATEGORIAS.equals(categoriaFiltro)
                    ? "Cadastre um produto na tela inicial para ver a análise."
                    : "Nenhum produto na categoria \"" + categoriaFiltro + "\".");
            textRanking.setText("");
            return;
        }

        // ==========================
        // TOTAIS (com quantidade)
        // ==========================
        double totalCusto = 0;
        double totalReceita = 0;
        double totalLucro = 0;
        int totalUnidades = 0;

        Produto maisLucrativo = null;
        Produto menorLucro = null;
        Map<String, Integer> unidadesPorCategoria = new LinkedHashMap<>();

        for (Produto p : produtos) {
            totalCusto += p.getCustoTotal();
            totalReceita += p.getReceitaTotal();
            totalLucro += p.getLucroTotal();
            totalUnidades += p.getQuantidade();

            // Comparação com null: funciona mesmo se todos derem prejuízo.
            if (maisLucrativo == null
                    || p.getLucroTotal() > maisLucrativo.getLucroTotal()) {
                maisLucrativo = p;
            }
            if (menorLucro == null
                    || p.getLucroTotal() < menorLucro.getLucroTotal()) {
                menorLucro = p;
            }

            unidadesPorCategoria.merge(p.getCategoria(), p.getQuantidade(),
                    Integer::sum);
        }

        // Margem de lucro = lucro / receita (preço de venda).
        // Markup = lucro / custo (preço de compra). São coisas diferentes.
        double margem = totalReceita > 0 ? (totalLucro / totalReceita) * 100 : 0;
        double markup = totalCusto > 0 ? (totalLucro / totalCusto) * 100 : 0;

        // Categoria com mais unidades vendidas
        String categoriaMaisUsada = "-";
        int maiorQtd = 0;
        for (Map.Entry<String, Integer> entry : unidadesPorCategoria.entrySet()) {
            if (entry.getValue() > maiorQtd) {
                maiorQtd = entry.getValue();
                categoriaMaisUsada = entry.getKey();
            }
        }

        // Cor do resultado conforme o lucro
        int cor;
        if (totalLucro > 200) {
            cor = android.R.color.holo_green_dark;
        } else if (totalLucro > 50) {
            cor = android.R.color.holo_orange_dark;
        } else {
            cor = android.R.color.holo_red_dark;
        }
        textTotal.setTextColor(getResources().getColor(cor, getTheme()));

        textTotal.setText(
                "💰 Lucro: " + Moeda.formatar(totalLucro)
                        + "\n📈 Margem de lucro: " + Moeda.formatarPercentual(margem)
                        + " (sobre a venda)"
                        + "\n🏷️ Markup: " + Moeda.formatarPercentual(markup)
                        + " (sobre o custo)"
                        + "\n🧾 Receita: " + Moeda.formatar(totalReceita)
                        + " | Custo: " + Moeda.formatar(totalCusto)
        );

        textCategoria.setText("📦 Categoria mais vendida: " + categoriaMaisUsada
                + " (" + maiorQtd + " un.)");

        // ==========================
        // DETALHE CONFORME O TIPO
        // ==========================
        switch (tipo) {
            case RELATORIO_CATEGORIA:
                textRanking.setText(relatorioPorCategoria(produtos));
                break;
            case RELATORIO_PRODUTO:
                textRanking.setText(relatorioPorProduto(produtos));
                break;
            case RELATORIO_RESUMO:
            default:
                textRanking.setText(relatorioResumo(
                        produtos, totalUnidades, maisLucrativo, menorLucro));
                break;
        }
    }

    private String relatorioResumo(List<Produto> produtos, int totalUnidades,
                                   Produto maisLucrativo, Produto menorLucro) {
        List<Produto> ordenados = ordenarPorLucro(produtos);

        StringBuilder top3 = new StringBuilder();
        for (int i = 0; i < Math.min(3, ordenados.size()); i++) {
            Produto p = ordenados.get(i);
            top3.append(i + 1).append("º ").append(p.getNome())
                    .append(" (").append(Moeda.formatar(p.getLucroTotal()))
                    .append(")\n");
        }

        return "📊 Produtos cadastrados: " + produtos.size()
                + " (" + totalUnidades + " unidades vendidas)"
                + "\n\n🏆 Produto destaque:\n" + maisLucrativo.getNome()
                + " (" + Moeda.formatar(maisLucrativo.getLucroTotal()) + ")"
                + "\n\n⚠️ Menor lucro:\n" + menorLucro.getNome()
                + " (" + Moeda.formatar(menorLucro.getLucroTotal()) + ")"
                + "\n\n📈 Top 3 produtos:\n" + top3;
    }

    private String relatorioPorCategoria(List<Produto> produtos) {
        // categoria -> [lucro, receita, custo, unidades, itens]
        Map<String, double[]> porCategoria = new LinkedHashMap<>();
        for (Produto p : produtos) {
            double[] valores = porCategoria.computeIfAbsent(
                    p.getCategoria(), c -> new double[5]);
            valores[0] += p.getLucroTotal();
            valores[1] += p.getReceitaTotal();
            valores[2] += p.getCustoTotal();
            valores[3] += p.getQuantidade();
            valores[4] += 1;
        }

        List<Map.Entry<String, double[]>> ordenadas =
                new ArrayList<>(porCategoria.entrySet());
        ordenadas.sort((a, b) -> Double.compare(b.getValue()[0], a.getValue()[0]));

        StringBuilder texto = new StringBuilder("📦 Lucro por categoria:\n");
        for (Map.Entry<String, double[]> entry : ordenadas) {
            double[] v = entry.getValue();
            double margem = v[1] > 0 ? (v[0] / v[1]) * 100 : 0;
            texto.append("\n• ").append(entry.getKey())
                    .append("\n   Lucro: ").append(Moeda.formatar(v[0]))
                    .append(" | Margem: ").append(Moeda.formatarPercentual(margem))
                    .append("\n   ").append((int) v[4]).append(" produto(s), ")
                    .append((int) v[3]).append(" unidade(s)")
                    .append(" | Receita: ").append(Moeda.formatar(v[1]))
                    .append(" | Custo: ").append(Moeda.formatar(v[2]))
                    .append("\n");
        }
        return texto.toString();
    }

    private String relatorioPorProduto(List<Produto> produtos) {
        List<Produto> ordenados = ordenarPorLucro(produtos);

        StringBuilder texto = new StringBuilder("🏆 Ranking de produtos (maior lucro primeiro):\n");
        for (int i = 0; i < ordenados.size(); i++) {
            Produto p = ordenados.get(i);
            texto.append("\n").append(i + 1).append("º ").append(p.getNome())
                    .append(" (").append(p.getCategoria()).append(")")
                    .append("\n   Lucro: ").append(Moeda.formatar(p.getLucroTotal()))
                    .append(" = ").append(Moeda.formatar(p.getLucroUnitario()))
                    .append(" x ").append(p.getQuantidade()).append(" un.")
                    .append("\n   Compra: ").append(Moeda.formatar(p.getPrecoCompra()))
                    .append(" | Venda: ").append(Moeda.formatar(p.getPrecoVenda()))
                    .append("\n");
        }
        return texto.toString();
    }

    private List<Produto> ordenarPorLucro(List<Produto> produtos) {
        List<Produto> ordenados = new ArrayList<>(produtos);
        ordenados.sort(Comparator.comparingDouble(Produto::getLucroTotal).reversed());
        return ordenados;
    }
}
