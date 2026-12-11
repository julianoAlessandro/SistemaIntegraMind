package com.mycompany.sistemaintegramind.util.Utilitarios;

import com.mycompany.sistemaintegramind.Model.entidades.Usuarios;

public class SessaoUsuario {

    private static Usuarios usuarioLogado;

    public static void setUsuarioLogado(Usuarios usuario) {
        usuarioLogado = usuario;
    }

    public static Usuarios getUsuarioLogado() {
        return usuarioLogado;
    }
}
