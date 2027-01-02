package com.mycompany.sistemaintegramind.Model.dao.impl;

import com.mycompany.sistemaintegramind.Model.dto.PainelDashboardDTO;
import com.mycompany.sistemaintegramind.Model.entidades.Enumeradores.StatusPacienteAgendamentoDocumento;
import com.mycompany.sistemaintegramind.Model.entidades.Enumeradores.StatusPagamento;
import com.mycompany.sistemaintegramind.util.Utilitarios.JPAUtil;
import com.mycompany.sistemaintegramind.util.Utilitarios.StatusAgendamento;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.persistence.EntityManager;

//2026-12-28 Guilherme: Consultas JPA otimizadas para alimentar os 4 gráficos do PainelView
public class PainelDashboardJPA {

    private static final String[] MESES_PT = {
        "Jan", "Fev", "Mar", "Abr", "Mai", "Jun",
        "Jul", "Ago", "Set", "Out", "Nov", "Dez"
    };

    //2026-12-28 Guilherme: Carrega os indicadores dos últimos 6 meses e o comparativo pago x pendente do mês atual
    public PainelDashboardDTO carregarDadosDashboard() {
        YearMonth mesAtual = YearMonth.now();
        int quantidadeMeses = 6;

        List<YearMonth> meses = new ArrayList<>(quantidadeMeses);
        List<String> rotulos = new ArrayList<>(quantidadeMeses);
        Map<YearMonth, Integer> indicePorMes = new HashMap<>();

        for (int i = quantidadeMeses - 1; i >= 0; i--) {
            YearMonth ym = mesAtual.minusMonths(i);
            int idx = meses.size();
            meses.add(ym);
            rotulos.add(MESES_PT[ym.getMonthValue() - 1]);
            indicePorMes.put(ym, idx);
        }

        BigDecimal[] faturamento = new BigDecimal[quantidadeMeses];
        Arrays.fill(faturamento, BigDecimal.ZERO);

        int[] novosPacientes = new int[quantidadeMeses];
        int[] totalAgendamentos = new int[quantidadeMeses];
        int[] totalFaltas = new int[quantidadeMeses];
        int[] totalCancelamentos = new int[quantidadeMeses];

        BigDecimal valorPagoMesAtual = BigDecimal.ZERO;
        BigDecimal valorPendenteMesAtual = BigDecimal.ZERO;

        LocalDate dataInicio = meses.get(0).atDay(1);
        LocalDate dataFim = mesAtual.atEndOfMonth();

        EntityManager em = JPAUtil.getEntityManager();
        try {
            //2026-12-28 Guilherme: Consulta única de agendamentos ativos nos últimos 6 meses (pagamentos, faturamento, faltas e cancelamentos)
            String jpqlAgendamentos = "SELECT a.dataAgendamento, a.valorDaConsulta, a.statuspagamento, a.statusagendamento "
                    + "FROM Agendamento a "
                    + "WHERE a.statuspacienteagendamento = :ativo "
                    + "AND a.dataAgendamento >= :dataInicio "
                    + "AND a.dataAgendamento <= :dataFim";

            List<Object[]> registrosAgendamentos = em.createQuery(jpqlAgendamentos, Object[].class)
                    .setParameter("ativo", StatusPacienteAgendamentoDocumento.ATIVO)
                    .setParameter("dataInicio", dataInicio)
                    .setParameter("dataFim", dataFim)
                    .getResultList();

            for (Object[] linha : registrosAgendamentos) {
                LocalDate data = (LocalDate) linha[0];
                if (data == null) {
                    continue;
                }
                YearMonth ym = YearMonth.from(data);
                Integer idx = indicePorMes.get(ym);
                if (idx == null) {
                    continue;
                }

                BigDecimal valor = linha[1] != null ? (BigDecimal) linha[1] : BigDecimal.ZERO;
                //2027-01-01 Guilherme: Evita que valores negativos corrompam o faturamento ou as proporções do donut
                if (valor.compareTo(BigDecimal.ZERO) < 0) {
                    valor = BigDecimal.ZERO;
                }
                StatusPagamento statusPagamento = (StatusPagamento) linha[2];
                StatusAgendamento statusAgendamento = (StatusAgendamento) linha[3];

                totalAgendamentos[idx]++;
                if (statusAgendamento == StatusAgendamento.FALTOU) {
                    totalFaltas[idx]++;
                } else if (statusAgendamento == StatusAgendamento.CANCELADO) {
                    totalCancelamentos[idx]++;
                }

                //2027-01-01 Guilherme: Regra simétrica entre Pago e Pendente (exclui apenas cancelados, alinhado ao card de Receita)
                boolean cobrancaValida = statusAgendamento != StatusAgendamento.CANCELADO;

                if (statusPagamento == StatusPagamento.PAGO && cobrancaValida) {
                    faturamento[idx] = faturamento[idx].add(valor);
                    if (ym.equals(mesAtual)) {
                        valorPagoMesAtual = valorPagoMesAtual.add(valor);
                    }
                } else if (statusPagamento == StatusPagamento.PENDENTE
                        && cobrancaValida
                        && ym.equals(mesAtual)) {
                    valorPendenteMesAtual = valorPendenteMesAtual.add(valor);
                }
            }

            //2026-12-28 Guilherme: Consulta de datas de criação de pacientes ativos nos últimos 6 meses
            //2027-01-01 Guilherme: Usa limite superior exclusivo (< 1º dia do próximo mês) para evitar arredondamento de LocalTime.MAX no MySQL
            LocalDateTime fimExclusivo = mesAtual.plusMonths(1).atDay(1).atStartOfDay();
            String jpqlPacientes = "SELECT p.dataCriacao "
                    + "FROM Paciente p "
                    + "WHERE p.statuspaciente = :ativo "
                    + "AND p.dataCriacao >= :inicioDateTime "
                    + "AND p.dataCriacao < :fimExclusivo";

            List<LocalDateTime> datasCriacaoPacientes = em.createQuery(jpqlPacientes, LocalDateTime.class)
                    .setParameter("ativo", StatusPacienteAgendamentoDocumento.ATIVO)
                    .setParameter("inicioDateTime", dataInicio.atStartOfDay())
                    .setParameter("fimExclusivo", fimExclusivo)
                    .getResultList();

            for (LocalDateTime dataCriacao : datasCriacaoPacientes) {
                if (dataCriacao == null) {
                    continue;
                }
                Integer idx = indicePorMes.get(YearMonth.from(dataCriacao));
                if (idx != null) {
                    novosPacientes[idx]++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }

        List<BigDecimal> listaFaturamento = new ArrayList<>(quantidadeMeses);
        List<Integer> listaNovosPacientes = new ArrayList<>(quantidadeMeses);
        List<Integer> listaTotalAgendamentos = new ArrayList<>(quantidadeMeses);
        List<Integer> listaTotalFaltas = new ArrayList<>(quantidadeMeses);
        List<Integer> listaTotalCancelamentos = new ArrayList<>(quantidadeMeses);
        List<Double> listaTaxaFaltas = new ArrayList<>(quantidadeMeses);
        List<Double> listaTaxaCancelamentos = new ArrayList<>(quantidadeMeses);

        for (int i = 0; i < quantidadeMeses; i++) {
            listaFaturamento.add(faturamento[i]);
            listaNovosPacientes.add(novosPacientes[i]);
            listaTotalAgendamentos.add(totalAgendamentos[i]);
            listaTotalFaltas.add(totalFaltas[i]);
            listaTotalCancelamentos.add(totalCancelamentos[i]);

            double taxaFalta = totalAgendamentos[i] > 0
                    ? (totalFaltas[i] * 100.0) / totalAgendamentos[i]
                    : 0.0;
            double taxaCancelamento = totalAgendamentos[i] > 0
                    ? (totalCancelamentos[i] * 100.0) / totalAgendamentos[i]
                    : 0.0;

            listaTaxaFaltas.add(taxaFalta);
            listaTaxaCancelamentos.add(taxaCancelamento);
        }

        return new PainelDashboardDTO(
                meses,
                rotulos,
                valorPagoMesAtual,
                valorPendenteMesAtual,
                listaFaturamento,
                listaNovosPacientes,
                listaTotalAgendamentos,
                listaTotalFaltas,
                listaTotalCancelamentos,
                listaTaxaFaltas,
                listaTaxaCancelamentos
        );
    }
}
