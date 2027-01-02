/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.sistemaintegramind.Model.dao.impl;

import com.mycompany.sistemaintegramind.Model.dao.PacienteFiltro;
import com.mycompany.sistemaintegramind.Model.entidades.Paciente;
import com.mycompany.sistemaintegramind.util.Utilitarios.JPAUtil;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import com.mycompany.sistemaintegramind.Model.dao.PacienteDAO;
import com.mycompany.sistemaintegramind.Model.entidades.Enumeradores.StatusPacienteAgendamentoDocumento;
import com.mycompany.sistemaintegramind.Model.entidades.Enumeradores.StatusPagamento;
import com.mycompany.sistemaintegramind.util.Utilitarios.StatusAgendamento;
import java.math.BigDecimal;

/**
 *
 * @author Juliano
 */
public class PacienteJPA implements PacienteDAO {

    // 2025-11-22
    // Juliano
    // inicia
    // todas
    // as
    // configurações
    // do
    // persistente.xml,senha,porta,driver
    // etc,
    // atributo
    // static
    // para
    // gerar
    // apenas
    // uma
    // instancia
    // sem
    // precisar
    // ficar
    // configurando
    // todo
    // esse
    // arquivo
    // novamente
    //2026-12-30 Guilherme: Cache de curta duração para evitar 5 consultas repetidas de listarPacientes ao abrir abas da Ficha
    private static final long CACHE_PACIENTES_TTL_MS = 20_000L;
    private static final Object LOCK_CACHE_PACIENTES = new Object();
    private static List<Paciente> cachePacientesAtivos;
    private static long cachePacientesExpiracaoMs = 0L;

    //2026-12-30 Guilherme: Invalida o cache em memória sempre que houver alteração na tabela de pacientes
    public static void invalidarCachePacientes() {
        synchronized (LOCK_CACHE_PACIENTES) {
            cachePacientesAtivos = null;
            cachePacientesExpiracaoMs = 0L;
        }
    }

    @Override
    public void CadastrarCliente(Paciente cliente) {
        EntityManager em = JPAUtil.getEntityManager(); // 2026-08-08 Guilherme: Utilitario para reduzir o tempo de entrada do login

        try {
            // 2025-11-20 juliano depois de criar a conexao com o banco de dados você
            // chama um metodo para permitir realizar operações no banco de dados
            em.getTransaction().begin();
            em.persist(cliente);
            em.getTransaction().commit();
            invalidarCachePacientes();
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
    }

    @Override
    public List<Paciente> listarPacientes() {
        //2026-12-30 Guilherme: Retorna cópia do cache se ainda estiver válido para evitar consultas repetidas nas 5 abas
        synchronized (LOCK_CACHE_PACIENTES) {
            if (cachePacientesAtivos != null && System.currentTimeMillis() < cachePacientesExpiracaoMs) {
                return new ArrayList<>(cachePacientesAtivos);
            }
        }

        EntityManager em = JPAUtil.getEntityManager();
        List<Paciente> listClientes = new ArrayList<>();

        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Paciente> cq = cb.createQuery(Paciente.class); // 2025-11-20 Juliano montou a query aqui vai
            // pegar os operadores do SQL(SELECT,INSERT
            // etc)
            Root<Paciente> RootCliente = cq.from(Paciente.class);

            //2026-02-26 Juliano: mostrando na listagem todos os clientes que são ativos
            Predicate somenteClienteAtivo = cb.equal(RootCliente.get("statuspaciente"), StatusPacienteAgendamentoDocumento.ATIVO);
            cq.select(RootCliente).where(somenteClienteAtivo);

            listClientes = em.createQuery(cq).getResultList();
            synchronized (LOCK_CACHE_PACIENTES) {
                cachePacientesAtivos = new ArrayList<>(listClientes);
                cachePacientesExpiracaoMs = System.currentTimeMillis() + CACHE_PACIENTES_TTL_MS;
            }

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
        return listClientes;

    }

    @Override
    public List<Paciente> filtrarPacientes(PacienteFiltro pacientefiltro) {
        List<Paciente> filtrarClientes = new ArrayList<>();
        EntityManager em = JPAUtil.getEntityManager();
        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Paciente> cq = cb.createQuery(Paciente.class);
            Root<Paciente> RootClientes = cq.from(Paciente.class);

            List<Predicate> predicates = new ArrayList<>(); // 2025-11-23 Juliano indica qual condicao/ filtro  tera

            //2026-08-04 Juliano: já definindo que está lista filtrada tera somente os clientes ATIVOS
            predicates.add(cb.equal(RootClientes.get("statuspaciente"),
                    StatusPacienteAgendamentoDocumento.ATIVO
            )
            );

            if (pacientefiltro.getId() != null) {
                predicates.add(cb.equal(RootClientes.get("id"), pacientefiltro.getId()));
            }

            if (pacientefiltro.getNome() != null && !pacientefiltro.getNome().isEmpty()) {
                predicates.add(cb.like(cb.lower(RootClientes.get("nome")), "%" + pacientefiltro.getNome().toLowerCase() + "%"));

            }

            cq.where(cb.and(predicates.toArray(new Predicate[0])));
            filtrarClientes = em.createQuery(cq).getResultList();

        } catch (Exception e) {
            e.printStackTrace();

        } finally {
            if (em != null) {
                em.close();
            }
        }

        return filtrarClientes;
    }

    @Override
    public void deletarCliente(Paciente cliente) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.remove(em.merge(cliente));
            em.getTransaction().commit();
            invalidarCachePacientes();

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

    @Override
    public void atualizarPaciente(Paciente paciente) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(paciente);
            em.getTransaction().commit();
            invalidarCachePacientes();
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

    public Paciente buscarPorId(Long id) {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            return em.find(Paciente.class, id);

        } catch (Exception e) {

            e.printStackTrace();
            return null;

        } finally {

            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    public Paciente buscarPorNome(String nome) {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            return em.createQuery(
                    "SELECT p FROM Paciente p WHERE p.nome = :nome",
                    Paciente.class)
                    .setParameter("nome", nome)
                    .getSingleResult();

        } catch (Exception e) {

            e.printStackTrace();
            return null;

        } finally {

            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    public EntityManager getEntityManager() {
        EntityManager em = JPAUtil.getEntityManager();
        return em;
    }

    public String buscarEnderecoPorCep(String cep) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from
        // nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public int totalPacientesAtivos() {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            Long totalPacientesAtivos = em.createQuery(
                    "SELECT COUNT(p) FROM Paciente p "
                    + "WHERE p.statuspaciente = :statuspaciente",
                    Long.class)
                    .setParameter("statuspaciente", StatusPacienteAgendamentoDocumento.ATIVO)
                    .getSingleResult();

            return totalPacientesAtivos.intValue();

        } finally {
            em.close();
        }

    }

   

}
