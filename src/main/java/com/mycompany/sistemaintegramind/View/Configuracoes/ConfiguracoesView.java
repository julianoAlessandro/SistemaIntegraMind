/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.sistemaintegramind.View.Configuracoes;

public class ConfiguracoesView extends javax.swing.JPanel {

    public ConfiguracoesView() {
        initComponents();
        containerConteudo.setCardStyle();
        containerConteudo.setBorderRadius(18);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlCabecalho = new javax.swing.JPanel();
        circularIconHeader = new com.mycompany.sistemaintegramind.util.Utilitarios.CircularIconLabel();
        lblTituloPagina = new javax.swing.JLabel();
        lblSubtituloPagina = new javax.swing.JLabel();
        containerConteudo = new com.mycompany.sistemaintegramind.View.Componentes.Container();

        setBackground(new java.awt.Color(244, 249, 247));

        pnlCabecalho.setBackground(new java.awt.Color(249, 252, 251));

        circularIconHeader.setBackground(new java.awt.Color(214, 237, 226));
        circularIconHeader.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/MenuIcones/Configuracao_Icon_48x48.png"))); // NOI18N
        circularIconHeader.setCustomCircleSize(64);
        circularIconHeader.setIconColor(new java.awt.Color(13, 82, 65));
        circularIconHeader.setIconHeight(34);
        circularIconHeader.setIconWidth(34);
        circularIconHeader.setShadowBlur(0);

        lblTituloPagina.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        lblTituloPagina.setForeground(new java.awt.Color(13, 82, 65));
        lblTituloPagina.setText("Configurações");

        lblSubtituloPagina.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblSubtituloPagina.setForeground(new java.awt.Color(82, 107, 97));
        lblSubtituloPagina.setText("Preferências e ajustes gerais do sistema");

        javax.swing.GroupLayout pnlCabecalhoLayout = new javax.swing.GroupLayout(pnlCabecalho);
        pnlCabecalho.setLayout(pnlCabecalhoLayout);
        pnlCabecalhoLayout.setHorizontalGroup(
            pnlCabecalhoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCabecalhoLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(circularIconHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addGroup(pnlCabecalhoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTituloPagina)
                    .addComponent(lblSubtituloPagina))
                .addContainerGap(420, Short.MAX_VALUE))
        );
        pnlCabecalhoLayout.setVerticalGroup(
            pnlCabecalhoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCabecalhoLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlCabecalhoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(circularIconHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlCabecalhoLayout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(lblTituloPagina)
                        .addGap(2, 2, 2)
                        .addComponent(lblSubtituloPagina)))
                .addContainerGap(16, Short.MAX_VALUE))
        );

        containerConteudo.setBackground(new java.awt.Color(255, 255, 255));
        containerConteudo.setBorderRadius(18);

        javax.swing.GroupLayout containerConteudoLayout = new javax.swing.GroupLayout(containerConteudo);
        containerConteudo.setLayout(containerConteudoLayout);
        containerConteudoLayout.setHorizontalGroup(
            containerConteudoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        containerConteudoLayout.setVerticalGroup(
            containerConteudoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 440, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlCabecalho, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(containerConteudo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(24, 24, 24))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlCabecalho, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(containerConteudo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(24, 24, 24))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.mycompany.sistemaintegramind.util.Utilitarios.CircularIconLabel circularIconHeader;
    private com.mycompany.sistemaintegramind.View.Componentes.Container containerConteudo;
    private javax.swing.JLabel lblSubtituloPagina;
    private javax.swing.JLabel lblTituloPagina;
    private javax.swing.JPanel pnlCabecalho;
    // End of variables declaration//GEN-END:variables
}
