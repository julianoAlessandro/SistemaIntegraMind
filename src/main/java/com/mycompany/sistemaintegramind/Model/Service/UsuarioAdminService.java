/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistemaintegramind.Model.Service;

import com.mycompany.sistemaintegramind.Model.dao.UsuarioDAO;
import com.mycompany.sistemaintegramind.Model.dao.impl.UsuarioJPA;
import com.mycompany.sistemaintegramind.Model.entidades.Usuarios;

/**
 * Serviço responsável por garantir a criação do usuário padrão (admin/admin)
 * somente quando não existir nenhum usuário cadastrado no banco de dados.
 *
 * @author guilh
 */
public class UsuarioAdminService {

    private final UsuarioDAO usuarioDAO = new UsuarioJPA();

    public synchronized void garantirUsuarioPadrao() {
        try {
            if (usuarioDAO.contarUsuarios() == 0) {
                Usuarios adminPadrao = new Usuarios("admin", "admin");
                usuarioDAO.cadastrarUsuario(adminPadrao);
                System.out.println("Usuário padrão 'admin' criado automaticamente (banco sem usuários).");
            }
        } catch (Exception e) {
            System.err.println("Aviso ao verificar/criar usuário padrão: " + e.getMessage());
        }
    }

    public void CadastrarUsuarioAdmin() {
        garantirUsuarioPadrao();
    }
}
