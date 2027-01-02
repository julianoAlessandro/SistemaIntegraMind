package com.mycompany.sistemaintegramind.Model.dto;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

//2026-12-28 Guilherme: DTO consolidado com os dados dos 4 gráficos do Painel principal
public class PainelDashboardDTO {

    private final List<YearMonth> meses;
    private final List<String> rotulosMeses;

    private final BigDecimal valorPagoMesAtual;
    private final BigDecimal valorPendenteMesAtual;

    private final List<BigDecimal> faturamentoMensal;
    private final List<Integer> novosPacientesMensal;

    private final List<Integer> totalAgendamentosMensal;
    private final List<Integer> totalFaltasMensal;
    private final List<Integer> totalCancelamentosMensal;
    private final List<Double> taxaFaltasMensal;
    private final List<Double> taxaCancelamentosMensal;

    public PainelDashboardDTO(
            List<YearMonth> meses,
            List<String> rotulosMeses,
            BigDecimal valorPagoMesAtual,
            BigDecimal valorPendenteMesAtual,
            List<BigDecimal> faturamentoMensal,
            List<Integer> novosPacientesMensal,
            List<Integer> totalAgendamentosMensal,
            List<Integer> totalFaltasMensal,
            List<Integer> totalCancelamentosMensal,
            List<Double> taxaFaltasMensal,
            List<Double> taxaCancelamentosMensal) {
        this.meses = meses != null ? new ArrayList<>(meses) : Collections.emptyList();
        this.rotulosMeses = rotulosMeses != null ? new ArrayList<>(rotulosMeses) : Collections.emptyList();
        this.valorPagoMesAtual = valorPagoMesAtual != null ? valorPagoMesAtual : BigDecimal.ZERO;
        this.valorPendenteMesAtual = valorPendenteMesAtual != null ? valorPendenteMesAtual : BigDecimal.ZERO;
        this.faturamentoMensal = faturamentoMensal != null ? new ArrayList<>(faturamentoMensal) : Collections.emptyList();
        this.novosPacientesMensal = novosPacientesMensal != null ? new ArrayList<>(novosPacientesMensal) : Collections.emptyList();
        this.totalAgendamentosMensal = totalAgendamentosMensal != null ? new ArrayList<>(totalAgendamentosMensal) : Collections.emptyList();
        this.totalFaltasMensal = totalFaltasMensal != null ? new ArrayList<>(totalFaltasMensal) : Collections.emptyList();
        this.totalCancelamentosMensal = totalCancelamentosMensal != null ? new ArrayList<>(totalCancelamentosMensal) : Collections.emptyList();
        this.taxaFaltasMensal = taxaFaltasMensal != null ? new ArrayList<>(taxaFaltasMensal) : Collections.emptyList();
        this.taxaCancelamentosMensal = taxaCancelamentosMensal != null ? new ArrayList<>(taxaCancelamentosMensal) : Collections.emptyList();
    }

    public List<YearMonth> getMeses() {
        return Collections.unmodifiableList(meses);
    }

    public List<String> getRotulosMeses() {
        return Collections.unmodifiableList(rotulosMeses);
    }

    public BigDecimal getValorPagoMesAtual() {
        return valorPagoMesAtual;
    }

    public BigDecimal getValorPendenteMesAtual() {
        return valorPendenteMesAtual;
    }

    public BigDecimal getTotalPagamentosMesAtual() {
        return valorPagoMesAtual.add(valorPendenteMesAtual);
    }

    public List<BigDecimal> getFaturamentoMensal() {
        return Collections.unmodifiableList(faturamentoMensal);
    }

    public List<Integer> getNovosPacientesMensal() {
        return Collections.unmodifiableList(novosPacientesMensal);
    }

    public List<Integer> getTotalAgendamentosMensal() {
        return Collections.unmodifiableList(totalAgendamentosMensal);
    }

    public List<Integer> getTotalFaltasMensal() {
        return Collections.unmodifiableList(totalFaltasMensal);
    }

    public List<Integer> getTotalCancelamentosMensal() {
        return Collections.unmodifiableList(totalCancelamentosMensal);
    }

    public List<Double> getTaxaFaltasMensal() {
        return Collections.unmodifiableList(taxaFaltasMensal);
    }

    public List<Double> getTaxaCancelamentosMensal() {
        return Collections.unmodifiableList(taxaCancelamentosMensal);
    }
}
