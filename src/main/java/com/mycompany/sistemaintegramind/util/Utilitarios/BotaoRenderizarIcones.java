/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistemaintegramind.util.Utilitarios;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

public class BotaoRenderizarIcones extends JButton implements TableCellRenderer {

    //2026-12-28 Guilherme: Controle de hover para destacar visualmente o botão quando o mouse passa por cima
    private int linhaHover = -1;
    private boolean estaEmHover = false;
    private static final Color COR_HOVER = new Color(224, 242, 233);

    public BotaoRenderizarIcones(String imagem) {

        setIcon(new ImageIcon(
            BotaoRenderizarIcones.class
                .getResource(imagem)
        ));

        setBorderPainted(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setOpaque(false);
    }

    //2026-12-28 Guilherme: Atualiza a linha atualmente sob o cursor do mouse
    public void setLinhaHover(int linhaHover) {
        this.linhaHover = linhaHover;
    }

    public int getLinhaHover() {
        return linhaHover;
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (estaEmHover) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(COR_HOVER);
            int margemX = 6;
            int margemY = 2;
            g2.fillRoundRect(
                    margemX,
                    margemY,
                    Math.max(1, getWidth() - (margemX * 2)),
                    Math.max(1, getHeight() - (margemY * 2)),
                    10,
                    10
            );
            g2.dispose();
        }
        super.paintComponent(g);
    }

    @Override
    public Component getTableCellRendererComponent(
            JTable table,
            Object value,
            boolean isSelected,
            boolean hasFocus,
            int row,
            int column) {

        estaEmHover = (row == linhaHover);
        return this;
    }
}
