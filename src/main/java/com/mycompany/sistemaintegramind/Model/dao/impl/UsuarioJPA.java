package com.mycompany.sistemaintegramind.Model.dao.impl;

import com.mycompany.sistemaintegramind.Model.dao.UsuarioDAO;
import com.mycompany.sistemaintegramind.Model.entidades.Usuarios;
import com.mycompany.sistemaintegramind.util.Utilitarios.JPAUtil;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import org.mindrot.jbcrypt.BCrypt;

/**
 *
 * @author Guilherme
 */
public class UsuarioJPA implements UsuarioDAO {

    @Override
    public void cadastrarUsuario(Usuarios usuario) {
        EntityManager em = null;

        try {
            em = JPAUtil.getEntityManager();
            em.getTransaction().begin();

            // HASH DA SENHA
            String senhaHash = BCrypt.hashpw(usuario.getSenha(), BCrypt.gensalt());
            usuario.setSenha(senhaHash);

            em.persist(usuario);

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

    @Override
    public List<Usuarios> listarUsuarios() {
        List<Usuarios> listUsuarios = new ArrayList<>();
        EntityManager em = JPAUtil.getEntityManager();

        try {
            String jpql = "SELECT u FROM Usuarios u";
            listUsuarios = em.createQuery(jpql, Usuarios.class).getResultList();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (em != null) {
                em.close();
            }
        }

        return listUsuarios;
    }

    @Override
    public long contarUsuarios() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long total = em.createQuery("SELECT COUNT(u) FROM Usuarios u", Long.class)
                    .getSingleResult();
            return total != null ? total : 0L;
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    @Override
    public Usuarios login(String usuario, String senha) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            String jpql = "SELECT u FROM Usuarios u WHERE u.usuario = :usuario";

            Usuarios user = em.createQuery(jpql, Usuarios.class)
                    .setParameter("usuario", usuario)
                    .getSingleResult();

            // VALIDA SENHA COM HASH
            if (BCrypt.checkpw(senha, user.getSenha())) {
                System.out.println("Usuário e senha corretos! Login realizado com sucesso.");
                return user;
            }

        } catch (NoResultException e) {
            return null; // Usuário não encontrado
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (em != null) {
                em.close();
            }
        }

        return null; // Senha incorreta ou erro interno
    }

    @Override
    public void deletarUsuario(Usuarios usuario) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            em.getTransaction().begin();
            em.remove(em.merge(usuario));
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

    @Override
    public void atualizarUsuario(Usuarios usuario) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            // IMPORTANTE: só re-hash se a senha foi alterada
            if (usuario.getSenha() != null && !usuario.getSenha().startsWith("$2a$")) {
                String senhaHash = BCrypt.hashpw(usuario.getSenha(), BCrypt.gensalt());
                usuario.setSenha(senhaHash);
            }

            em.merge(usuario);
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

    public EntityManager getEntityManager() {
        return JPAUtil.getEntityManager();
    }
}
