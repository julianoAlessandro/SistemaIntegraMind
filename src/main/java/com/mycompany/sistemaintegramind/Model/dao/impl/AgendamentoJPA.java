/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistemaintegramind.Model.dao.impl;

import com.mycompany.sistemaintegramind.Model.dao.AgendaFiltro;
import com.mycompany.sistemaintegramind.Model.dao.AgendamentoDAO;
import com.mycompany.sistemaintegramind.Model.entidades.Agendamento;
import com.mycompany.sistemaintegramind.Model.entidades.Enumeradores.StatusPacienteAgendamentoDocumento;
import com.mycompany.sistemaintegramind.Model.entidades.Enumeradores.StatusPagamento;
import com.mycompany.sistemaintegramind.Model.entidades.Paciente;
import com.mycompany.sistemaintegramind.util.Utilitarios.JPAUtil;
import com.mycompany.sistemaintegramind.util.Utilitarios.StatusAgendamento;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

public class AgendamentoJPA implements AgendamentoDAO {

    @Override
    public void cadastrarAgendamento(Agendamento agendamento) {
        EntityManager em = JPAUtil.getEntityManager();

        try {

            em.getTransaction().begin();
            em.persist(agendamento);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em != null && em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public List<Agendamento> listarAgendamentos() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Agendamento> listAgendamento = new ArrayList<>();

        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Agendamento> cq = cb.createQuery(Agendamento.class); // 2025-11-20 Juliano montou a query aqui vai
            // pegar os operadores do SQL(SELECT,INSERT
            // etc)
            Root<Agendamento> RootAgendamento = cq.from(Agendamento.class);

            //2026-02-26 Juliano: mostrando na listagem todos os pacientes que são ativos
            Predicate somenteClienteAtivo = cb.equal(RootAgendamento.get("statuspacienteagendamento"), StatusPacienteAgendamentoDocumento.ATIVO);
            cq.select(RootAgendamento).where(somenteClienteAtivo);

            listAgendamento = em.createQuery(cq).getResultList();

        } catch (Exception e) {
            if (em != null && em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            if (em != null) {
                em.close(); // 2025-11-20 Juliano fecha o EntityManager, para não travar o sistema e não
                // consumir memoria precisa fechar
            }
        }
        return listAgendamento;

    }

    public List<Agendamento> listarAgendamentosPorPacientes(Paciente paciente) {
        EntityManager em = JPAUtil.getEntityManager();
        List<Agendamento> listAgendamento = new ArrayList<>();

        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Agendamento> cq = cb.createQuery(Agendamento.class); // 2025-11-20 Juliano montou a query aqui vai
            // pegar os operadores do SQL(SELECT,INSERT
            // etc)
            Root<Agendamento> RootAgendamento = cq.from(Agendamento.class);

            //2026-02-26 Juliano: mostrando na listagem todos os pacientes que são ativos
            Predicate somenteClienteAtivo = cb.equal(RootAgendamento.get("statuspacienteagendamento"), StatusPacienteAgendamentoDocumento.ATIVO);
            Predicate PacienteFicha = cb.equal(RootAgendamento.get("paciente"), paciente);
            cq.select(RootAgendamento).where(somenteClienteAtivo, PacienteFicha);

            listAgendamento = em.createQuery(cq).getResultList();

        } catch (Exception e) {
            if (em != null && em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            if (em != null) {
                em.close(); // 2025-11-20 Juliano fecha o EntityManager, para não travar o sistema e não
                // consumir memoria precisa fechar
            }
        }
        return listAgendamento;

    }

    public List<Agendamento> listarAgendamentosDoDia() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Agendamento> listAgendamento = new ArrayList<>();

        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Agendamento> cq = cb.createQuery(Agendamento.class); // 2025-11-20 Juliano montou a query aqui vai
            // pegar os operadores do SQL(SELECT,INSERT
            // etc)
            Root<Agendamento> RootAgendamento = cq.from(Agendamento.class);

            //2026-02-26 Juliano: mostrando na listagem todos os pacientes que são ativos e que terão consulta na data de hoje
            Predicate somenteClienteAtivo = cb.equal(RootAgendamento.get("statuspacienteagendamento"), StatusPacienteAgendamentoDocumento.ATIVO);
            Predicate AgendamentosDeHoje = cb.equal(RootAgendamento.get("dataAgendamento"), LocalDate.now());
            cq.select(RootAgendamento).where(somenteClienteAtivo, AgendamentosDeHoje);

            listAgendamento = em.createQuery(cq).getResultList();

        } catch (Exception e) {
            if (em != null && em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            if (em != null) {
                em.close(); // 2025-11-20 Juliano fecha o EntityManager, para não travar o sistema e não
                // consumir memoria precisa fechar
            }
        }
        return listAgendamento;

    }

    @Override
    public void atualizarAgendamento(Agendamento agendamento) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(agendamento);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em != null && em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            if (em != null) {
                em.close();
            }
        }

    }

    public Agendamento buscarPorId(Long id) {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            return em.find(Agendamento.class, id);

        } catch (Exception e) {

            e.printStackTrace();
            return null;

        } finally {

            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    public boolean horarioOcupado(LocalDate data, LocalTime horario) {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            Long quantidade = em.createQuery(
                    "SELECT COUNT(a) FROM Agendamento a "
                    + "WHERE a.dataAgendamento = :data "
                    + "AND a.horario = :horario "
                    + "AND a.statuspacienteagendamento = :status",
                    Long.class)
                    .setParameter("data", data)
                    .setParameter("horario", horario)
                    .setParameter("status", StatusPacienteAgendamentoDocumento.ATIVO)
                    .getSingleResult();

            return quantidade > 0;
        } finally {
            em.close();
        }
    }

    public List<Agendamento> filtrarPacientes(AgendaFiltro agendafiltrar) {
        List<Agendamento> filtrarAgendamentos = new ArrayList<>();
        EntityManager em = JPAUtil.getEntityManager();

        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Agendamento> cq = cb.createQuery(Agendamento.class);
            Root<Agendamento> RootAgendamento = cq.from(Agendamento.class);

            List<Predicate> predicates = new ArrayList<>();

            //2026-10-31 Juliano: Listando somente os agendamentos ATIVOS
            predicates.add(cb.equal(
                    RootAgendamento.get("statuspacienteagendamento"),
                    StatusPacienteAgendamentoDocumento.ATIVO
            ));

            //2026-10-31 Juliano: Filtrando pela data
            if (agendafiltrar.getDataAgendamento() != null) {
                predicates.add(cb.equal(
                        RootAgendamento.get("dataAgendamento"),
                        agendafiltrar.getDataAgendamento()
                ));
            }

            //2026-10-31 Juliano: Filtrando pelo paciente
            //2026-10-31 Juliano: Filtrando pelo ID do paciente
            if (agendafiltrar.getPaciente() != null) {
                predicates.add(cb.equal(
                        RootAgendamento.get("paciente").get("id"),
                        agendafiltrar.getPaciente().getId()
                ));
            }

            //2026-10-31 Juliano: Filtrando pelo status do pagamento
            if (agendafiltrar.getStatuspagamento() != null) {
                predicates.add(cb.equal(
                        RootAgendamento.get("statuspagamento"),
                        agendafiltrar.getStatuspagamento()
                ));
            }

            //2026-10-31 Juliano: Filtrando pelo tipo de atendimento
            if (agendafiltrar.getTipoatendimento() != null) {
                predicates.add(cb.equal(
                        RootAgendamento.get("tipoatendimento"),
                        agendafiltrar.getTipoatendimento()
                ));
            }

            //2026-10-31 Juliano: Filtrando pela frequência
            if (agendafiltrar.getFrequenciaAtendimento() != null) {
                predicates.add(cb.equal(
                        RootAgendamento.get("frequenciaatendimento"),
                        agendafiltrar.getFrequenciaAtendimento()
                ));
            }

            cq.select(RootAgendamento)
                    .where(cb.and(predicates.toArray(new Predicate[0])));

            filtrarAgendamentos = em.createQuery(cq).getResultList();

        } catch (Exception e) {
            e.printStackTrace();

        } finally {
            if (em != null) {
                em.close();
            }
        }

        return filtrarAgendamentos;
    }

    public BigDecimal faturamento() {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            //2027-01-01 Guilherme: Alinha o card "Receita - Total do mês" com os gráficos do Painel (mês atual e não cancelados)
            LocalDate hoje = LocalDate.now();
            LocalDate inicioMes = hoje.withDayOfMonth(1);
            LocalDate fimMes = hoje.withDayOfMonth(hoje.lengthOfMonth());

            BigDecimal faturamento = em.createQuery(
                    "SELECT COALESCE(SUM(a.valorDaConsulta), 0) "
                    + "FROM Agendamento a "
                    + "WHERE a.statuspacienteagendamento = :statusPaciente "
                    + "AND (a.statusagendamento IS NULL OR a.statusagendamento <> :statusCancelado) "
                    + "AND a.statuspagamento = :statusPagamento "
                    + "AND a.dataAgendamento >= :inicioMes "
                    + "AND a.dataAgendamento <= :fimMes",
                    BigDecimal.class)
                    .setParameter("statusPaciente", StatusPacienteAgendamentoDocumento.ATIVO)
                    .setParameter("statusCancelado", StatusAgendamento.CANCELADO)
                    .setParameter("statusPagamento", StatusPagamento.PAGO)
                    .setParameter("inicioMes", inicioMes)
                    .setParameter("fimMes", fimMes)
                    .getSingleResult();

            return faturamento != null ? faturamento : BigDecimal.ZERO;

        } finally {
            em.close();
        }
    }

    public int totalPagamentosPendentes() {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            //2027-01-01 Guilherme: Exclui agendamentos cancelados da contagem de pagamentos pendentes
            Long totalPacientesAtivos = em.createQuery(
                    "SELECT COUNT(a) FROM Agendamento a "
                    + "WHERE a.statuspacienteagendamento = :statuspaciente "
                    + "AND a.statuspagamento = :statuspagamento "
                    + "AND (a.statusagendamento IS NULL OR a.statusagendamento <> :statusCancelado)",
                    Long.class)
                    .setParameter("statuspaciente", StatusPacienteAgendamentoDocumento.ATIVO)
                    .setParameter("statuspagamento", StatusPagamento.PENDENTE)
                    .setParameter("statusCancelado", StatusAgendamento.CANCELADO)
                    .getSingleResult();

            return totalPacientesAtivos != null ? totalPacientesAtivos.intValue() : 0;

        } finally {
            em.close();
        }
    }

    public int totalAgendamentosDoDia() {
        EntityManager em = JPAUtil.getEntityManager();

        try {

            Long totalPacientesAtivos = em.createQuery(
                    "SELECT COUNT(a) FROM Agendamento a "
                    + "WHERE a.statuspacienteagendamento = :statuspaciente "
                    + "AND a.dataAgendamento = :dataagendamento ",
                    Long.class)
                    .setParameter("statuspaciente", StatusPacienteAgendamentoDocumento.ATIVO)
                    .setParameter("dataagendamento", LocalDate.now())
                    .getSingleResult();

            return totalPacientesAtivos.intValue();

        } finally {
            em.close();
        }
    }

    public Agendamento buscarAgendamentoDoDia(Paciente paciente) {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            return em.createQuery(
                    "SELECT a FROM Agendamento a "
                    + "WHERE a.paciente = :paciente "
                    + "AND a.dataAgendamento = :data",
                    Agendamento.class)
                    .setParameter("paciente", paciente)
                    .setParameter("data", LocalDate.now())
                    .getResultStream()
                    .findFirst()
                    .orElse(null);

        } finally {
            em.close();
        }
    }

    // 2026-11-03 Juliano: Listando agendamentos do dia para envio de mensagens
    public List<Agendamento> listarAgendamentosDoDiaParaEnvio() {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            return em.createQuery(
                    "SELECT a FROM Agendamento a "
                    + "WHERE a.dataAgendamento = :dataAtual "
                    + "AND a.statusagendamento = :statusAgendamento "
                    + "AND a.statuspacienteagendamento = :statusPaciente "
                    + "ORDER BY a.horario",
                    Agendamento.class
            )
                    .setParameter("dataAtual", LocalDate.now())
                    .setParameter("statusAgendamento", StatusAgendamento.AGENDADO)
                    .setParameter("statusPaciente", StatusPacienteAgendamentoDocumento.ATIVO)
                    .getResultList();

        } finally {

            em.close();
        }
    }
}
