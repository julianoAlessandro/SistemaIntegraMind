package com.mycompany.sistemaintegramind.util.Utilitarios;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

public class JPAUtil {

    private static final EntityManagerFactory emf =
            Persistence.createEntityManagerFactory("IntegraMIND-JPA");

    static {
        garantirColunasAtualizadas();
    }

    public static EntityManagerFactory getEntityManagerFactory() {
        return emf;
    }

    public static EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    /**
     * Garante automaticamente no MariaDB/MySQL que colunas recém-adicionadas nas entidades
     * existam nas tabelas correspondentes caso o hibernate.hbm2ddl.auto não as tenha criado.
     */
    private static void garantirColunasAtualizadas() {
        EntityManager em = null;
        try {
            em = emf.createEntityManager();
            garantirColuna(em, "evolucao_clinica", "nome_profissional", "VARCHAR(150) NULL");
            garantirColuna(em, "evolucao_clinica", "crp_profissional", "VARCHAR(50) NULL");
            garantirColuna(em, "resposta_anamnese", "ativa", "TINYINT(1) NOT NULL DEFAULT 1");
            garantirColuna(em, "resposta_anamnese", "data_hora_desativacao", "DATETIME NULL");
            garantirColuna(em, "resposta_anamnese", "chave_paciente", "VARCHAR(120) NULL");
            garantirColuna(em, "resposta_anamnese", "dados_campos", "LONGTEXT NULL");
            garantirColuna(em, "resposta_anamnese", "data_abertura", "VARCHAR(30) NULL");
        } catch (Exception e) {
            System.err.println("Aviso ao verificar colunas no banco: " + e.getMessage());
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    private static void garantirColuna(EntityManager em, String tabela, String coluna, String definicaoSql) {
        try {
            Object tabelaExiste = em.createNativeQuery(
                    "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES "
                    + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = :tabela"
            ).setParameter("tabela", tabela).getSingleResult();
            if (((Number) tabelaExiste).intValue() == 0) {
                return;
            }

            Object colunaExiste = em.createNativeQuery(
                    "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS "
                    + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = :tabela AND COLUMN_NAME = :coluna"
            ).setParameter("tabela", tabela).setParameter("coluna", coluna).getSingleResult();

            if (((Number) colunaExiste).intValue() == 0) {
                em.getTransaction().begin();
                em.createNativeQuery("ALTER TABLE " + tabela + " ADD COLUMN " + coluna + " " + definicaoSql)
                        .executeUpdate();
                em.getTransaction().commit();
                System.out.println("Coluna adicionada automaticamente: " + tabela + "." + coluna);
            }
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.err.println("Não foi possível verificar/criar coluna " + tabela + "." + coluna + ": " + ex.getMessage());
        }
    }
}
