package com.mycompany.sistemaintegramind.util.Utilitarios.TelasUtil;

import com.mycompany.sistemaintegramind.Model.entidades.Enumeradores.TipoNotaClinica;
import com.mycompany.sistemaintegramind.Model.entidades.EvolucaoClinica;
import com.mycompany.sistemaintegramind.Model.entidades.InativarNotaClinica;
import com.mycompany.sistemaintegramind.Model.entidades.RetificarNotaClinica;
import com.mycompany.sistemaintegramind.View.Componentes.BotaoEstilo;
import com.mycompany.sistemaintegramind.View.Componentes.ComponenteUtil;
import com.mycompany.sistemaintegramind.View.Componentes.Container;
import com.mycompany.sistemaintegramind.util.Utilitarios.CircularIconLabel;
import com.mycompany.sistemaintegramind.util.Utilitarios.ImagemUtil;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.HeadlessException;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.font.TextAttribute;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPopupMenu;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/**
 * Utilitário responsável por isolar toda a estilização visual e construção de
 * layout dos cards e componentes da tela {@code FichaProntuarioPacienteView}.
 */
public final class FichaProntuarioDesignUtil {

    private FichaProntuarioDesignUtil() {
    }

    /**
     * Aplica o design visual aos componentes da tela
     * FichaProntuarioPacienteView.
     */
    public static void aplicarDesignTela(
            Container containerNovaEvolucao,
            Container containerHistoricoNotas,
            Container containerDataAgendamento,
            JTextField txtDataAgendamento,
            CircularIconLabel iconeCalendarioData,
            Container containerHorario,
            JTextField txtHorario,
            CircularIconLabel iconeRelogioHorario,
            Container containerBarraPesquisa,
            JTextField txtPesquisarNotaClinicaPelaEvolucao,
            CircularIconLabel iconeHeaderHistorico,
            final JScrollPane scrListaEvolucoes,
            final JPanel pnlListaEvolucoes,
            JScrollPane scrollEvolucaoSessao,
            JTextArea txtEvolucaoSessao,
            JScrollPane scrollObservacao,
            JTextArea txtObservacao,
            JComboBox<TipoNotaClinica> cmbListarNotaClinica,
            final JButton btnBuscarNotaClinica,
            JButton btnLimparPesquisa,
            JButton btnGravarAudioEvolucaoClinicaPaciente,
            JButton btnLimparEvolucao,
            JButton btnSalvarEvolucao,
            JTextField txtNomeProfissional,
            JTextField txtCrpProfissional,
            final JButton btnImprimirHistoricoNotas
    ) {
        containerNovaEvolucao.setCardStyle();
        containerNovaEvolucao.setBorderRadius(18);

        containerHistoricoNotas.setCardStyle();
        containerHistoricoNotas.setBorderRadius(18);

        containerDataAgendamento.removeShadow();
        containerDataAgendamento.setBackground(Color.WHITE);
        containerDataAgendamento.setBorderRadius(10);
        containerDataAgendamento.setBorder(new Color(203, 213, 225), 1);
        containerDataAgendamento.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        txtDataAgendamento.setOpaque(false);
        iconeCalendarioData.setBackground(new Color(0, 0, 0, 0));

        containerHorario.removeShadow();
        containerHorario.setBackground(Color.WHITE);
        containerHorario.setBorderRadius(10);
        containerHorario.setBorder(new Color(203, 213, 225), 1);
        containerHorario.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        txtHorario.setOpaque(false);
        iconeRelogioHorario.setBackground(new Color(0, 0, 0, 0));
        iconeRelogioHorario.setIconColor(null);
        iconeRelogioHorario.setIcon(criarIconeRelogioTransparente(new Color(71, 85, 105), 15, 15));

        containerBarraPesquisa.removeShadow();
        containerBarraPesquisa.setBackground(Color.WHITE);
        containerBarraPesquisa.setBorderRadius(10);
        containerBarraPesquisa.setBorder(new Color(203, 213, 225), 1);
        containerBarraPesquisa.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        txtPesquisarNotaClinicaPelaEvolucao.setOpaque(false);
        iconeHeaderHistorico.setBackground(new Color(0, 0, 0, 0));

        ComponenteUtil.formatarScrollInvisivel(scrListaEvolucoes);
        scrListaEvolucoes.getVerticalScrollBar().setUnitIncrement(16);
        scrListaEvolucoes.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                pnlListaEvolucoes.revalidate();
                pnlListaEvolucoes.repaint();
            }
        });

        scrollEvolucaoSessao.setBorder(BorderFactory.createLineBorder(new Color(214, 222, 230), 1, true));
        scrollObservacao.setBorder(BorderFactory.createLineBorder(new Color(214, 222, 230), 1, true));
        instalarPlaceholderTextArea(txtEvolucaoSessao, "Digite aqui a evolução da sessão...");
        instalarPlaceholderTextArea(txtObservacao, "Digite aqui observações adicionais...");

        cmbListarNotaClinica.setBackground(Color.WHITE);
        cmbListarNotaClinica.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof TipoNotaClinica) {
                    lbl.setText(formatarTipoNotaMaiusculo((TipoNotaClinica) value));
                }
                lbl.setBorder(new EmptyBorder(4, 8, 4, 8));
                return lbl;
            }
        });

        Icon icoLupa = carregarIconeRedimensionado("/imagens/lupa.png", new Color(100, 116, 139), 14, 14);
        if (icoLupa != null) {
            btnBuscarNotaClinica.setIcon(icoLupa);
        }
        btnBuscarNotaClinica.setBorderPainted(false);
        btnBuscarNotaClinica.setContentAreaFilled(false);
        btnBuscarNotaClinica.setFocusPainted(false);
        btnBuscarNotaClinica.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBuscarNotaClinica.setToolTipText("Pesquisar notas clínicas");

        Icon icoLimparPesq = carregarIconeRedimensionado("/imagens/limpar.png", new Color(148, 163, 184), 13, 13);
        if (icoLimparPesq != null) {
            btnLimparPesquisa.setIcon(icoLimparPesq);
        }
        btnLimparPesquisa.setBorderPainted(false);
        btnLimparPesquisa.setContentAreaFilled(false);
        btnLimparPesquisa.setFocusPainted(false);
        btnLimparPesquisa.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLimparPesquisa.setToolTipText("Limpar pesquisa");

        txtPesquisarNotaClinicaPelaEvolucao.addActionListener(e -> btnBuscarNotaClinica.doClick());

        Icon icoAudio = carregarIconeRedimensionado("/imagens/ferramenta-de-audio-com-alto-falante.png", new Color(13, 82, 65), 15, 15);
        if (icoAudio != null) {
            btnGravarAudioEvolucaoClinicaPaciente.setIcon(icoAudio);
        }
        btnGravarAudioEvolucaoClinicaPaciente.setIconTextGap(6);
        btnGravarAudioEvolucaoClinicaPaciente.setBackground(new Color(240, 250, 244));
        btnGravarAudioEvolucaoClinicaPaciente.setForeground(new Color(13, 82, 65));
        btnGravarAudioEvolucaoClinicaPaciente.setFocusPainted(false);
        btnGravarAudioEvolucaoClinicaPaciente.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGravarAudioEvolucaoClinicaPaciente.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(167, 215, 186), 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));

        btnLimparEvolucao.setIcon(criarIconeLixeira(new Color(71, 85, 105), 14, 14));
        btnLimparEvolucao.setIconTextGap(6);
        btnLimparEvolucao.setBackground(Color.WHITE);
        btnLimparEvolucao.setForeground(new Color(71, 85, 105));
        btnLimparEvolucao.setFocusPainted(false);
        btnLimparEvolucao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLimparEvolucao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1, true),
                new EmptyBorder(6, 14, 6, 14)
        ));

        btnSalvarEvolucao.setIcon(criarIconeDisqueteSalvar(Color.WHITE, 14, 14));
        btnSalvarEvolucao.setIconTextGap(8);
        BotaoEstilo.aplicarEfeito(
                btnSalvarEvolucao,
                new Color(21, 128, 61),
                new Color(17, 105, 50),
                new Color(13, 82, 39)
        );

        // Estilização dos campos Nome e CRP abaixo de Observações
        if (txtNomeProfissional != null) {
            txtNomeProfissional.setBackground(Color.WHITE);
            txtNomeProfissional.setForeground(new Color(30, 41, 59));
            txtNomeProfissional.putClientProperty("JTextField.placeholderText", "Digite o nome do profissional...");
            txtNomeProfissional.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(214, 222, 230), 1, true),
                    new EmptyBorder(4, 10, 4, 10)
            ));
        }
        if (txtCrpProfissional != null) {
            txtCrpProfissional.setBackground(Color.WHITE);
            txtCrpProfissional.setForeground(new Color(30, 41, 59));
            txtCrpProfissional.putClientProperty("JTextField.placeholderText", "Ex.: 06/123456");
            txtCrpProfissional.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(214, 222, 230), 1, true),
                    new EmptyBorder(4, 10, 4, 10)
            ));
        }

        // Estilização do botão de impressora ao lado da barra de pesquisa (sem funcionalidade atribuída)
        if (btnImprimirHistoricoNotas != null) {
            Icon icoPrint = carregarIconeRedimensionado("/imagens/print.png", new Color(51, 65, 85), 16, 16);
            if (icoPrint != null) {
                btnImprimirHistoricoNotas.setIcon(icoPrint);
            }
            btnImprimirHistoricoNotas.setText("");
            btnImprimirHistoricoNotas.setBackground(Color.WHITE);
            btnImprimirHistoricoNotas.setFocusPainted(false);
            btnImprimirHistoricoNotas.setContentAreaFilled(false);
            btnImprimirHistoricoNotas.setBorderPainted(false);
            btnImprimirHistoricoNotas.setOpaque(false);
            btnImprimirHistoricoNotas.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnImprimirHistoricoNotas.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
                @Override
                public void paint(Graphics g, JComponent c) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(btnImprimirHistoricoNotas.getModel().isRollover() ? new Color(241, 245, 249) : Color.WHITE);
                    g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 10, 10);
                    g2.setColor(new Color(203, 213, 225));
                    g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
                    g2.dispose();
                    super.paint(g, c);
                }
            });
        }
    }

    public static JMenuItem criarItemMenuDuplicar() {
        Icon icoDup = carregarIconeRedimensionado("/imagens/ProntuarioPacienteIcons/copy.png", new Color(51, 65, 85), 16, 16);
        JMenuItem item = new JMenuItem("Duplicar", icoDup);
        estilizarItemMenuCard(item, new Color(30, 41, 59));
        return item;
    }

    public static JMenuItem criarItemMenuImprimirNota() {
        Icon icoPrint = carregarIconeRedimensionado("/imagens/print.png", new Color(51, 65, 85), 16, 16);
        JMenuItem item = new JMenuItem("Imprimir nota", icoPrint);
        estilizarItemMenuCard(item, new Color(30, 41, 59));
        return item;
    }

    private static void estilizarItemMenuCard(JMenuItem item, Color corTexto) {
        item.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        item.setForeground(corTexto);
        item.setBackground(Color.WHITE);
        item.setOpaque(true);
        item.setBorder(new EmptyBorder(9, 16, 9, 28));
        item.setIconTextGap(10);
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static JButton criarBotaoReproduzirAudio() {
        Icon icoAudioBtn = carregarIconeRedimensionado("/imagens/ferramenta-de-audio-com-alto-falante.png", new Color(13, 82, 65), 12, 12);
        return criarBotaoAcaoCard(
                "Reproduzir áudio",
                icoAudioBtn,
                Color.WHITE,
                new Color(13, 82, 65),
                new Color(167, 215, 186),
                true
        );
    }

    public static JButton criarBotaoVisualizar() {
        Icon icoEye = carregarIconeRedimensionado("/imagens/ProntuarioPacienteIcons/eye.png", new Color(51, 65, 85), 13, 13);
        return criarBotaoAcaoCard(
                "Visualizar",
                icoEye,
                Color.WHITE,
                new Color(51, 65, 85),
                new Color(203, 213, 225),
                true
        );
    }

    public static JButton criarBotaoRetificar(boolean notaInativa) {
        Icon icoCopy = carregarIconeRedimensionado("/imagens/ProntuarioPacienteIcons/copy.png", Color.WHITE, 12, 12);
        JButton btn = criarBotaoAcaoCard(
                "Retificar",
                icoCopy,
                new Color(37, 99, 235),
                Color.WHITE,
                null,
                !notaInativa
        );
        btn.setDisabledIcon(icoCopy);
        return btn;
    }

    public static JButton criarBotaoInativar(boolean notaInativa) {
        Icon icoMinusWhite = carregarIconeRedimensionado("/imagens/ProntuarioPacienteIcons/minus_white.png", null, 12, 12);
        Icon icoMinusGray = carregarIconeRedimensionado("/imagens/ProntuarioPacienteIcons/minus_gray.png", null, 12, 12);
        JButton btn = criarBotaoAcaoCard(
                "Inativar",
                notaInativa ? icoMinusGray : icoMinusWhite,
                notaInativa ? new Color(241, 245, 249) : new Color(220, 38, 38),
                notaInativa ? new Color(148, 163, 184) : Color.WHITE,
                notaInativa ? new Color(203, 213, 225) : null,
                !notaInativa
        );
        btn.setDisabledIcon(icoMinusGray);
        return btn;
    }

    /**
     * Monta o card visual compacto de uma nota clínica no histórico.
     */
    public static JPanel montarCardNotaClinica(
            EvolucaoClinica evolucao,
            final JScrollPane scrListaEvolucoes,
            boolean notaInativa,
            boolean notaRetificada,
            InativarNotaClinica inativacao,
            RetificarNotaClinica retificacao,
            boolean possuiAudio,
            JButton btnReproduzirAudio,
            JButton btnVisualizar,
            JButton btnRetificar,
            JButton btnInativar,
            JMenuItem itemDuplicar,
            JMenuItem itemImprimirNota
    ) {
        final Color corFundoCard;
        final Color corBordaCard;
        final Color corFaixaLateral;
        final Color corBadgeStatus;
        final String textoBadgeStatus;

        if (notaInativa) {
            corFundoCard = new Color(248, 249, 250);
            corBordaCard = new Color(226, 232, 240);
            corFaixaLateral = new Color(148, 163, 184);
            corBadgeStatus = new Color(220, 38, 38);
            textoBadgeStatus = "INATIVADA";
        } else if (notaRetificada) {
            corFundoCard = new Color(242, 247, 255);
            corBordaCard = new Color(191, 219, 254);
            corFaixaLateral = new Color(37, 99, 235);
            corBadgeStatus = new Color(37, 99, 235);
            textoBadgeStatus = "RETIFICADA";
        } else {
            corFundoCard = new Color(243, 250, 246);
            corBordaCard = new Color(198, 233, 212);
            corFaixaLateral = new Color(31, 157, 85);
            corBadgeStatus = new Color(34, 153, 84);
            textoBadgeStatus = "ATIVA";
        }

        JPanel painelContainer = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                int vw = (scrListaEvolucoes != null && scrListaEvolucoes.getViewport() != null)
                        ? scrListaEvolucoes.getViewport().getWidth()
                        : 0;
                if (vw > 120) {
                    return new Dimension(vw, d.height);
                }
                return d;
            }

            @Override
            public Dimension getMaximumSize() {
                Dimension d = getPreferredSize();
                int vw = (scrListaEvolucoes != null && scrListaEvolucoes.getViewport() != null)
                        ? scrListaEvolucoes.getViewport().getWidth()
                        : 0;
                return new Dimension(vw > 120 ? vw : Integer.MAX_VALUE, d.height);
            }
        };
        painelContainer.setOpaque(false);
        painelContainer.setAlignmentX(Component.LEFT_ALIGNMENT);
        painelContainer.setBorder(new EmptyBorder(0, 0, 12, 4));

        Container card = new Container() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.clip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.setColor(corFaixaLateral);
                g2.fillRect(0, 0, 5, getHeight());
                g2.dispose();
            }
        };
        card.removeShadow();
        card.setBackground(corFundoCard);
        card.setBorderRadius(12);
        card.setBorder(corBordaCard, 1);
        card.setLayout(new BorderLayout(8, 12));
        card.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 12));

        String dataFmt = evolucao.getDataEvolucao() != null
                ? evolucao.getDataEvolucao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                : "";
        String horaFmt = evolucao.getHorario() != null
                ? evolucao.getHorario().format(DateTimeFormatter.ofPattern("HH:mm"))
                : "";
        JLabel lblData = new JLabel((dataFmt + " " + horaFmt).trim());
        lblData.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblData.setForeground(new Color(30, 41, 59));

        String textoIdNota = evolucao.getId() != null ? ("ID: #" + evolucao.getId() + "  |  ") : "";
        JLabel lblTipo = new JLabel(textoIdNota + formatarTipoNotaSubtitulo(evolucao.getTiponotaclinica()));
        lblTipo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTipo.setForeground(new Color(100, 116, 139));

        JPanel painelTopoEsquerda = new JPanel();
        painelTopoEsquerda.setLayout(new BoxLayout(painelTopoEsquerda, BoxLayout.X_AXIS));
        painelTopoEsquerda.setOpaque(false);
        painelTopoEsquerda.add(lblData);
        painelTopoEsquerda.add(Box.createHorizontalStrut(8));
        painelTopoEsquerda.add(lblTipo);

        JLabel lblStatusNotaClinica = criarBadgeStatusNota(textoBadgeStatus, corBadgeStatus);

        // Menu dropdown ampliado acessado pelo ícone circular de três pontos (•••)
        final JPopupMenu menuOpcoes = new JPopupMenu();
        menuOpcoes.setBackground(Color.WHITE);
        menuOpcoes.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1, true),
                new EmptyBorder(6, 0, 6, 0)
        ));

        if (possuiAudio && btnReproduzirAudio != null) {
            Icon icoAudioMenu = carregarIconeRedimensionado("/imagens/ferramenta-de-audio-com-alto-falante.png", new Color(13, 82, 65), 16, 16);
            JMenuItem itemAudio = new JMenuItem("Reproduzir áudio", icoAudioMenu);
            estilizarItemMenuCard(itemAudio, new Color(13, 82, 65));
            itemAudio.setEnabled(btnReproduzirAudio.isEnabled());
            itemAudio.setToolTipText(btnReproduzirAudio.getToolTipText());
            itemAudio.addActionListener(e -> btnReproduzirAudio.doClick());
            menuOpcoes.add(itemAudio);
        }

        Icon icoEyeMenu = carregarIconeRedimensionado("/imagens/ProntuarioPacienteIcons/eye.png", new Color(51, 65, 85), 16, 16);
        JMenuItem itemVisualizar = new JMenuItem("Visualizar", icoEyeMenu);
        estilizarItemMenuCard(itemVisualizar, new Color(30, 41, 59));
        itemVisualizar.addActionListener(e -> btnVisualizar.doClick());
        menuOpcoes.add(itemVisualizar);

        JMenuItem itemDuplicarMenu = itemDuplicar != null ? itemDuplicar : criarItemMenuDuplicar();
        menuOpcoes.add(itemDuplicarMenu);

        JMenuItem itemImprimirMenu = itemImprimirNota != null ? itemImprimirNota : criarItemMenuImprimirNota();
        menuOpcoes.add(itemImprimirMenu);

        Icon icoRetMenu = carregarIconeRedimensionado("/imagens/ProntuarioPacienteIcons/copy.png", new Color(37, 99, 235), 16, 16);
        JMenuItem itemRetificar = new JMenuItem("Retificar", icoRetMenu);
        estilizarItemMenuCard(itemRetificar, new Color(37, 99, 235));
        itemRetificar.setEnabled(!notaInativa && btnRetificar.isEnabled());
        itemRetificar.addActionListener(e -> btnRetificar.doClick());
        menuOpcoes.add(itemRetificar);

        Icon icoInatMenu = carregarIconeRedimensionado(
                notaInativa ? "/imagens/ProntuarioPacienteIcons/minus_gray.png" : "/imagens/ProntuarioPacienteIcons/minus_white.png",
                notaInativa ? new Color(148, 163, 184) : new Color(220, 38, 38),
                16,
                16
        );
        JMenuItem itemInativar = new JMenuItem("Inativar", icoInatMenu);
        estilizarItemMenuCard(itemInativar, notaInativa ? new Color(148, 163, 184) : new Color(220, 38, 38));
        itemInativar.setEnabled(!notaInativa && btnInativar.isEnabled());
        itemInativar.addActionListener(e -> btnInativar.doClick());
        menuOpcoes.add(itemInativar);

        final JButton btnMenuTresPontos = criarBotaoTresPontosCard();
        btnMenuTresPontos.addActionListener(e -> {
            Dimension menuPref = menuOpcoes.getPreferredSize();
            menuOpcoes.show(btnMenuTresPontos, btnMenuTresPontos.getWidth() - menuPref.width, btnMenuTresPontos.getHeight() + 4);
        });

        JPanel painelTopoDireita = new JPanel();
        painelTopoDireita.setLayout(new BoxLayout(painelTopoDireita, BoxLayout.X_AXIS));
        painelTopoDireita.setOpaque(false);
        painelTopoDireita.add(lblStatusNotaClinica);
        painelTopoDireita.add(Box.createHorizontalStrut(6));
        painelTopoDireita.add(btnMenuTresPontos);

        // Linha 1 (Cabeçalho): Data + ID + Tipo à esquerda, e Badge + Botão 3 pontos à direita
        JPanel painelCabecalho = new JPanel(new BorderLayout(8, 0));
        painelCabecalho.setOpaque(false);
        painelCabecalho.setBorder(new EmptyBorder(0, 0, 6, 0));
        painelCabecalho.add(painelTopoEsquerda, BorderLayout.WEST);
        painelCabecalho.add(painelTopoDireita, BorderLayout.EAST);

        // Linha 2: Texto da evolução com prévia limitada a 4 linhas e expansão inline ("Ler mais / Mostrar menos")
        //2027-01-02 Guilherme: Mantém o histórico escaneável evitando que notas longas ocupem toda a tela
        final String textoCompletoEvolucao = evolucao.getEvolucaoSessao() != null ? evolucao.getEvolucaoSessao() : "";
        final boolean[] expandido = new boolean[]{false};
        final int[] ultimaLarguraCalculada = new int[]{-1};

        JTextArea txtEvolucao = new JTextArea(textoCompletoEvolucao) {
            @Override
            public Dimension getPreferredSize() {
                int vw = (scrListaEvolucoes != null && scrListaEvolucoes.getViewport() != null)
                        ? scrListaEvolucoes.getViewport().getWidth()
                        : 0;
                int larguraAlvo = vw > 160 ? Math.max(180, vw - 52) : (getWidth() > 120 ? getWidth() : 500);
                setSize(new Dimension(larguraAlvo, Short.MAX_VALUE));
                Dimension pref = super.getPreferredSize();
                return new Dimension(larguraAlvo, Math.max(22, pref.height));
            }
        };
        txtEvolucao.setRows(0);
        txtEvolucao.setColumns(0);
        txtEvolucao.setLineWrap(true);
        txtEvolucao.setWrapStyleWord(true);
        txtEvolucao.setEditable(false);
        txtEvolucao.setOpaque(false);
        txtEvolucao.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtEvolucao.setForeground(notaInativa ? new Color(100, 116, 139) : new Color(51, 65, 85));
        txtEvolucao.setBorder(new EmptyBorder(4, 0, 2, 0));

        //2027-01-02 Guilherme: Botão discreto "Ler mais / Mostrar menos" harmonizado com o status do card
        final Color corLinkExpandir = notaInativa
                ? new Color(71, 85, 105)
                : (notaRetificada ? new Color(29, 78, 216) : new Color(21, 128, 61));
        final Color corHoverExpandir = notaInativa
                ? new Color(226, 232, 240)
                : (notaRetificada ? new Color(219, 234, 254) : new Color(220, 252, 231));
        final Icon iconeChevronBaixo = criarIconeChevron(corLinkExpandir, true, 12, 12);
        final Icon iconeChevronCima = criarIconeChevron(corLinkExpandir, false, 12, 12);

        final JButton btnAlternarExpansao = new JButton("Ler mais") {
            @Override
            protected void paintComponent(Graphics g) {
                if (getModel().isRollover() || getModel().isPressed()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(corHoverExpandir);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    g2.dispose();
                }
                super.paintComponent(g);
            }
        };
        btnAlternarExpansao.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnAlternarExpansao.setForeground(corLinkExpandir);
        btnAlternarExpansao.setIcon(iconeChevronBaixo);
        btnAlternarExpansao.setHorizontalTextPosition(javax.swing.SwingConstants.LEADING);
        btnAlternarExpansao.setIconTextGap(5);
        btnAlternarExpansao.setOpaque(false);
        btnAlternarExpansao.setContentAreaFilled(false);
        btnAlternarExpansao.setBorderPainted(false);
        btnAlternarExpansao.setFocusPainted(false);
        btnAlternarExpansao.setRolloverEnabled(true);
        btnAlternarExpansao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAlternarExpansao.setBorder(new EmptyBorder(3, 8, 3, 8));

        final JPanel painelRodapeExpansao = new JPanel(new BorderLayout());
        painelRodapeExpansao.setOpaque(false);
        painelRodapeExpansao.setBorder(new EmptyBorder(2, 0, 0, 0));
        painelRodapeExpansao.add(btnAlternarExpansao, BorderLayout.WEST);
        painelRodapeExpansao.setVisible(false);

        final Runnable atualizarTextoCard = () -> {
            int vw = (scrListaEvolucoes != null && scrListaEvolucoes.getViewport() != null)
                    ? scrListaEvolucoes.getViewport().getWidth()
                    : 0;
            int larguraUtil = vw > 160 ? Math.max(180, vw - 56) : (painelContainer.getWidth() > 140 ? painelContainer.getWidth() - 48 : 500);
            ultimaLarguraCalculada[0] = larguraUtil;
            FontMetrics fm = txtEvolucao.getFontMetrics(txtEvolucao.getFont());
            ResultadoPreviaCard previa = computarPreviaPorLinhas(textoCompletoEvolucao, fm, larguraUtil, 4);

            if (!previa.truncado) {
                expandido[0] = false;
                if (!textoCompletoEvolucao.equals(txtEvolucao.getText())) {
                    txtEvolucao.setText(textoCompletoEvolucao);
                }
                painelRodapeExpansao.setVisible(false);
            } else {
                painelRodapeExpansao.setVisible(true);
                if (expandido[0]) {
                    if (!textoCompletoEvolucao.equals(txtEvolucao.getText())) {
                        txtEvolucao.setText(textoCompletoEvolucao);
                    }
                    btnAlternarExpansao.setText("Mostrar menos");
                    btnAlternarExpansao.setIcon(iconeChevronCima);
                } else {
                    if (!previa.textoPrevia.equals(txtEvolucao.getText())) {
                        txtEvolucao.setText(previa.textoPrevia);
                    }
                    btnAlternarExpansao.setText("Ler mais");
                    btnAlternarExpansao.setIcon(iconeChevronBaixo);
                }
            }
            txtEvolucao.setCaretPosition(0);
        };

        btnAlternarExpansao.addActionListener(e -> {
            expandido[0] = !expandido[0];
            atualizarTextoCard.run();
            painelContainer.revalidate();
            if (painelContainer.getParent() != null) {
                painelContainer.getParent().revalidate();
                painelContainer.getParent().repaint();
            }
            painelContainer.repaint();
        });

        painelContainer.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                int vw = (scrListaEvolucoes != null && scrListaEvolucoes.getViewport() != null)
                        ? scrListaEvolucoes.getViewport().getWidth()
                        : painelContainer.getWidth();
                int larguraUtil = vw > 160 ? Math.max(180, vw - 56) : 500;
                if (Math.abs(larguraUtil - ultimaLarguraCalculada[0]) > 6) {
                    atualizarTextoCard.run();
                    painelContainer.revalidate();
                    if (painelContainer.getParent() != null) {
                        painelContainer.getParent().revalidate();
                    }
                }
            }
        });

        atualizarTextoCard.run();

        JPanel painelCorpoEBotoes = new JPanel(new BorderLayout(0, 2));
        painelCorpoEBotoes.setOpaque(false);
        painelCorpoEBotoes.add(txtEvolucao, BorderLayout.CENTER);
        painelCorpoEBotoes.add(painelRodapeExpansao, BorderLayout.SOUTH);

        JPanel painelJustificativa = new JPanel(new BorderLayout(6, 0));
        painelJustificativa.setOpaque(false);
        painelJustificativa.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(6, 0, 2, 0)
        ));

        JPanel painelJustificativaRetificacao = new JPanel(new BorderLayout(6, 0));
        painelJustificativaRetificacao.setOpaque(false);
        painelJustificativaRetificacao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(191, 219, 254)),
                BorderFactory.createEmptyBorder(6, 0, 2, 0)
        ));

        if (notaInativa) {
            Map<TextAttribute, Object> atributos = new HashMap<>();
            atributos.put(TextAttribute.STRIKETHROUGH, TextAttribute.STRIKETHROUGH_ON);
            lblData.setFont(lblData.getFont().deriveFont(atributos));
            lblTipo.setFont(lblTipo.getFont().deriveFont(atributos));
            txtEvolucao.setFont(txtEvolucao.getFont().deriveFont(atributos));
            atualizarTextoCard.run();

            //2026-12-17 Juliano: Exibe a justificativa da inativação ou da retificação
            if (inativacao != null || retificacao != null) {
                CircularIconLabel iconeAlertaInativacao = new CircularIconLabel();
                iconeAlertaInativacao.setShadowBlur(0);
                iconeAlertaInativacao.setBackground(new Color(0, 0, 0, 0));
                iconeAlertaInativacao.setIcon(new ImageIcon(FichaProntuarioDesignUtil.class.getResource("/imagens/ProntuarioPacienteIcons/warning-sign.png")));
                iconeAlertaInativacao.setIconWidth(13);
                iconeAlertaInativacao.setIconHeight(13);
                iconeAlertaInativacao.setPreferredSize(new Dimension(15, 15));

                //2026-12-17 Juliano: Recupera os dados da inativação ou da retificação
                final String motivoCompletoInat;
                final String dtInat;
                final String hrInat;

                if (inativacao != null) {

                    motivoCompletoInat = inativacao.getMotivoInativarNota() != null
                            ? inativacao.getMotivoInativarNota() : "";

                    dtInat = inativacao.getDataInativarNota() != null
                            ? inativacao.getDataInativarNota().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "";

                    hrInat = inativacao.getHorario() != null
                            ? inativacao.getHorario().format(DateTimeFormatter.ofPattern("HH:mm")) : "";

                } else {

                    motivoCompletoInat = retificacao.getMotivoRetificacao() != null
                            ? retificacao.getMotivoRetificacao() : "";

                    dtInat = retificacao.getDataRetificacao() != null
                            ? retificacao.getDataRetificacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "";

                    hrInat = retificacao.getHorarioRetificacao() != null
                            ? retificacao.getHorarioRetificacao().format(DateTimeFormatter.ofPattern("HH:mm")) : "";
                }

                JPanel painelPrefixoInat = new JPanel();
                painelPrefixoInat.setLayout(new BoxLayout(painelPrefixoInat, BoxLayout.X_AXIS));
                painelPrefixoInat.setOpaque(false);
                painelPrefixoInat.add(iconeAlertaInativacao);
                painelPrefixoInat.add(Box.createHorizontalStrut(4));
                JLabel lblPrefixoInat = new JLabel("Motivo da inativação: ");
                lblPrefixoInat.setFont(new Font("Segoe UI", Font.BOLD, 11));
                lblPrefixoInat.setForeground(new Color(71, 85, 105));
                painelPrefixoInat.add(lblPrefixoInat);

                JLabel lblJustificativaInativacao = new JLabel(motivoCompletoInat.replaceAll("\\s+", " ").trim());
                lblJustificativaInativacao.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                lblJustificativaInativacao.setForeground(new Color(71, 85, 105));
                lblJustificativaInativacao.setMinimumSize(new Dimension(20, 16));

                JPanel painelEsquerdaInat = new JPanel(new BorderLayout(0, 0));
                painelEsquerdaInat.setOpaque(false);
                painelEsquerdaInat.add(painelPrefixoInat, BorderLayout.WEST);
                painelEsquerdaInat.add(lblJustificativaInativacao, BorderLayout.CENTER);

                JLabel lblDataHorarioInativacao = new JLabel(
                        "<html><div style='text-align:right;'>"
                        + "<b>Inativada em:</b> " + dtInat + " " + hrInat
                        + "</div></html>"
                );
                lblDataHorarioInativacao.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                lblDataHorarioInativacao.setForeground(new Color(100, 116, 139));

                painelJustificativa.add(painelEsquerdaInat, BorderLayout.CENTER);
                painelJustificativa.add(lblDataHorarioInativacao, BorderLayout.EAST);

                final String subtituloInat = "Nota #" + evolucao.getId()
                        + (dtInat.isEmpty() ? "" : ("  |  Inativada em: " + dtInat + " " + hrInat));
                instalarCliqueTextoCompleto(
                        new Component[]{painelJustificativa, painelEsquerdaInat, painelPrefixoInat, iconeAlertaInativacao, lblPrefixoInat, lblJustificativaInativacao, lblDataHorarioInativacao},
                        "Motivo da Inativação",
                        subtituloInat,
                        motivoCompletoInat
                );
            }
        }

        if (notaRetificada && retificacao != null) {
            CircularIconLabel iconeLinkRetificacao = new CircularIconLabel();
            iconeLinkRetificacao.setShadowBlur(0);
            iconeLinkRetificacao.setBackground(new Color(0, 0, 0, 0));
            iconeLinkRetificacao.setIcon(new ImageIcon(FichaProntuarioDesignUtil.class.getResource("/imagens/ProntuarioPacienteIcons/link.png")));
            iconeLinkRetificacao.setIconWidth(13);
            iconeLinkRetificacao.setIconHeight(13);
            iconeLinkRetificacao.setPreferredSize(new Dimension(15, 15));

            final String dtRet = retificacao.getDataRetificacao() != null
                    ? retificacao.getDataRetificacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    : dataFmt;
            final String hrRet = retificacao.getHorarioRetificacao() != null
                    ? retificacao.getHorarioRetificacao().format(DateTimeFormatter.ofPattern("HH:mm"))
                    : horaFmt;
            final String motivoCompletoRet = retificacao.getMotivoRetificacao() != null
                    ? retificacao.getMotivoRetificacao()
                    : "";

            JPanel painelPrefixoRet = new JPanel();
            painelPrefixoRet.setLayout(new BoxLayout(painelPrefixoRet, BoxLayout.X_AXIS));
            painelPrefixoRet.setOpaque(false);
            painelPrefixoRet.add(iconeLinkRetificacao);
            painelPrefixoRet.add(Box.createHorizontalStrut(4));
            JLabel lblPrefixoRet = new JLabel("Retifica a nota #" + evolucao.getId() + " (" + dtRet + " " + hrRet + ")  |  Justificativa: ");
            lblPrefixoRet.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lblPrefixoRet.setForeground(new Color(29, 78, 216));
            painelPrefixoRet.add(lblPrefixoRet);

            JLabel lblMotivoRetificacao = new JLabel(motivoCompletoRet.replaceAll("\\s+", " ").trim());
            lblMotivoRetificacao.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            lblMotivoRetificacao.setForeground(new Color(29, 78, 216));
            lblMotivoRetificacao.setMinimumSize(new Dimension(20, 16));

            JPanel painelEsquerdaRet = new JPanel(new BorderLayout(0, 0));
            painelEsquerdaRet.setOpaque(false);
            painelEsquerdaRet.add(painelPrefixoRet, BorderLayout.WEST);
            painelEsquerdaRet.add(lblMotivoRetificacao, BorderLayout.CENTER);

            final String idNovaNota = (retificacao.getNotaRetificadora() != null && retificacao.getNotaRetificadora().getId() != null)
                    ? String.valueOf(retificacao.getNotaRetificadora().getId())
                    : "";
            JLabel lblDadosRetificacao = new JLabel(
                    idNovaNota.isEmpty() ? "" : ("<html><b>Nova nota #" + idNovaNota + "</b></html>")
            );
            lblDadosRetificacao.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            lblDadosRetificacao.setForeground(new Color(59, 130, 246));

            painelJustificativaRetificacao.add(painelEsquerdaRet, BorderLayout.CENTER);
            painelJustificativaRetificacao.add(lblDadosRetificacao, BorderLayout.EAST);

            final String subtituloRet = "Retifica a nota #" + evolucao.getId()
                    + " (" + dtRet + " " + hrRet + ")"
                    + (idNovaNota.isEmpty() ? "" : ("  |  Nova nota #" + idNovaNota));
            instalarCliqueTextoCompleto(
                    new Component[]{painelJustificativaRetificacao, painelEsquerdaRet, painelPrefixoRet, iconeLinkRetificacao, lblPrefixoRet, lblMotivoRetificacao, lblDadosRetificacao},
                    "Justificativa da Retificação",
                    subtituloRet,
                    motivoCompletoRet
            );
        }

        card.add(painelCabecalho, BorderLayout.NORTH);

        JPanel painelConteudo = new JPanel();
        painelConteudo.setLayout(new BoxLayout(painelConteudo, BoxLayout.Y_AXIS));
        painelConteudo.setOpaque(false);
        painelCorpoEBotoes.setAlignmentX(Component.LEFT_ALIGNMENT);
        painelConteudo.add(painelCorpoEBotoes);

        //2026-12-17 Juliano: Exibe a justificativa para qualquer tipo de inativação
        if (notaInativa && (inativacao != null || retificacao != null)) {
            painelJustificativa.setAlignmentX(Component.LEFT_ALIGNMENT);
            painelConteudo.add(Box.createVerticalStrut(6));
            painelConteudo.add(painelJustificativa);
        }
        if (notaRetificada && !notaInativa && retificacao != null) {
            painelJustificativaRetificacao.setAlignmentX(Component.LEFT_ALIGNMENT);
            painelConteudo.add(Box.createVerticalStrut(6));
            painelConteudo.add(painelJustificativaRetificacao);
        }

        card.add(painelConteudo, BorderLayout.CENTER);
        painelContainer.add(card, BorderLayout.CENTER);

        // Expõe referência ao item "Duplicar" no card para facilitar futuras extensões
        painelContainer.putClientProperty("menuItemDuplicar", itemDuplicarMenu);
        painelContainer.putClientProperty("menuItemImprimirNota", itemImprimirMenu);
        painelContainer.putClientProperty("menuOpcoesCard", menuOpcoes);

        // Clicar em qualquer área do card (exceto no botão 3 pontos e na faixa de justificativa) abre a visualização da nota
        java.awt.event.MouseAdapter abrirVisualizacaoListener = new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (javax.swing.SwingUtilities.isLeftMouseButton(e)) {
                    btnVisualizar.doClick();
                }
            }
        };
        Component[] areasCliqueVisualizar = new Component[]{
            card, painelCabecalho, painelTopoEsquerda, lblData, lblTipo, lblStatusNotaClinica,
            painelConteudo, painelCorpoEBotoes, txtEvolucao
        };
        for (Component area : areasCliqueVisualizar) {
            area.setCursor(new Cursor(Cursor.HAND_CURSOR));
            area.addMouseListener(abrirVisualizacaoListener);
        }

        return painelContainer;
    }

    //2027-01-02 Guilherme: Resultado do cálculo de prévia limitada por linhas reais para os cards do histórico
    private static final class ResultadoPreviaCard {
        final String textoPrevia;
        final boolean truncado;

        ResultadoPreviaCard(String textoPrevia, boolean truncado) {
            this.textoPrevia = textoPrevia;
            this.truncado = truncado;
        }
    }

    //2027-01-02 Guilherme: Calcula truncamento fiel à largura em pixels (FontMetrics) e quebras de parágrafo
    static ResultadoPreviaCard computarPreviaPorLinhas(String textoOriginal, FontMetrics fm, int larguraUtilPx, int maxLinhas) {
        if (textoOriginal == null || textoOriginal.isEmpty() || maxLinhas <= 0) {
            return new ResultadoPreviaCard(textoOriginal != null ? textoOriginal : "", false);
        }
        String normalizado = textoOriginal.replace("\r\n", "\n").replace("\r", "\n");
        int maxW = Math.max(120, larguraUtilPx);

        java.util.List<String> linhas = new java.util.ArrayList<>();
        String[] paragrafos = normalizado.split("\n", -1);
        boolean excedeu = false;

        for (int p = 0; p < paragrafos.length; p++) {
            String para = paragrafos[p];
            if (para.isEmpty()) {
                if (linhas.size() >= maxLinhas) {
                    excedeu = true;
                    break;
                }
                linhas.add("");
                continue;
            }
            int idx = 0;
            int len = para.length();
            while (idx < len) {
                if (linhas.size() >= maxLinhas) {
                    excedeu = true;
                    break;
                }
                int fim = idx;
                int ultimoEspaco = -1;
                while (fim < len) {
                    char ch = para.charAt(fim);
                    int w = fm != null ? fm.stringWidth(para.substring(idx, fim + 1)) : (fim - idx + 1) * 7;
                    if (w > maxW && fim > idx) {
                        break;
                    }
                    if (Character.isWhitespace(ch)) {
                        ultimoEspaco = fim;
                    }
                    fim++;
                }
                if (fim < len && ultimoEspaco > idx) {
                    linhas.add(para.substring(idx, ultimoEspaco));
                    idx = ultimoEspaco + 1;
                    while (idx < len && para.charAt(idx) == ' ') {
                        idx++;
                    }
                } else {
                    linhas.add(para.substring(idx, fim));
                    idx = fim;
                }
            }
            if (excedeu) {
                break;
            }
        }

        if (!excedeu) {
            return new ResultadoPreviaCard(textoOriginal, false);
        }

        //2027-01-02 Guilherme: Ajusta a última linha visível para acomodar "..." sem quebrar para a 5ª linha
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < linhas.size() - 1; i++) {
            sb.append(linhas.get(i)).append('\n');
        }
        String ultima = linhas.get(linhas.size() - 1).replaceAll("\\s+$", "");
        String reticencias = "...";
        int wRet = fm != null ? fm.stringWidth(reticencias) : 14;
        while (!ultima.isEmpty()) {
            int wUlt = fm != null ? fm.stringWidth(ultima) : ultima.length() * 7;
            if (wUlt + wRet <= maxW) {
                break;
            }
            ultima = ultima.substring(0, ultima.length() - 1);
        }
        // Evita cortar no meio de uma palavra curta quando houver espaço próximo ao final
        int espacoFinal = ultima.lastIndexOf(' ');
        if (espacoFinal > 0 && espacoFinal >= ultima.length() - 12 && ultima.length() > 16) {
            ultima = ultima.substring(0, espacoFinal);
        }
        ultima = ultima.replaceAll("\\s+$", "");
        sb.append(ultima).append(reticencias);
        return new ResultadoPreviaCard(sb.toString(), true);
    }

    //2027-01-02 Guilherme: Desenha ícone vetorial de seta (chevron) para o botão "Ler mais / Mostrar menos"
    private static Icon criarIconeChevron(Color cor, boolean paraBaixo, int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(cor);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int x1 = 2;
        int xm = w / 2;
        int x2 = w - 2;
        if (paraBaixo) {
            int yTop = h / 2 - 2;
            int yBot = h / 2 + 3;
            g2.drawLine(x1, yTop, xm, yBot);
            g2.drawLine(xm, yBot, x2, yTop);
        } else {
            int yTop = h / 2 - 3;
            int yBot = h / 2 + 2;
            g2.drawLine(x1, yBot, xm, yTop);
            g2.drawLine(xm, yTop, x2, yBot);
        }
        g2.dispose();
        return new ImageIcon(img);
    }

    private static void instalarPlaceholderTextArea(final JTextArea area, final String placeholder) {
        area.putClientProperty("JTextArea.placeholderText", placeholder);
        area.setToolTipText(placeholder);
        area.setBorder(new EmptyBorder(8, 10, 8, 10) {
            @Override
            public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                super.paintBorder(c, g, x, y, width, height);
                if (area.getText().isEmpty() && !area.hasFocus()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(new Color(148, 163, 184));
                    g2.setFont(area.getFont());
                    g2.drawString(placeholder, x + 10, y + 22);
                    g2.dispose();
                }
            }
        });
        area.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                area.repaint();
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                area.repaint();
            }
        });
    }

    public static Icon carregarIconeRedimensionado(String caminhoRecurso, Color corTint, int largura, int altura) {
        try {
            java.net.URL url = FichaProntuarioDesignUtil.class.getResource(caminhoRecurso);
            if (url == null) {
                return null;
            }
            ImageIcon orig = new ImageIcon(url);
            if (corTint != null) {
                return ImagemUtil.recolorirERedimensionar(orig, corTint, largura, altura);
            }
            return ImagemUtil.redimensionar(orig, largura, altura);
        } catch (Exception e) {
            return null;
        }
    }

    private static Icon criarIconeRelogioTransparente(Color cor, int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(cor);
        g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawOval(1, 1, w - 3, h - 3);
        int cx = w / 2;
        int cy = h / 2;
        g2.drawLine(cx, cy, cx, 4);
        g2.drawLine(cx, cy, cx + 3, cy + 1);
        g2.dispose();
        return new ImageIcon(img);
    }

    private static Icon criarIconeLixeira(Color cor, int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(cor);
        g2.drawLine(2, 3, w - 3, 3);
        g2.drawLine(5, 1, w - 6, 1);
        g2.drawRoundRect(3, 3, w - 7, h - 5, 2, 2);
        g2.drawLine(6, 6, 6, h - 4);
        g2.drawLine(w - 7, 6, w - 7, h - 4);
        g2.dispose();
        return new ImageIcon(img);
    }

    private static Icon criarIconeDisqueteSalvar(Color cor, int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(cor);
        g2.drawRoundRect(1, 1, w - 3, h - 3, 3, 3);
        g2.fillRect(4, 1, w - 9, 5);
        g2.drawRect(3, h - 7, w - 7, 5);
        g2.dispose();
        return new ImageIcon(img);
    }

    public static String formatarTipoNotaMaiusculo(TipoNotaClinica tipo) {
        if (tipo == null) {
            return "";
        }
        switch (tipo) {
            case EVOLUCAO_CLINICA:
                return "EVOLUÇÃO CLÍNICA";
            case NOTA_DE_SESSAO:
                return "NOTA DE SESSÃO";
            case NOTA_DE_ACOMPANHAMENTO:
                return "NOTA DE ACOMPANHAMENTO";
            case NOTA_DE_AVALIACAO_PSICOLOGICA:
                return "NOTA DE AVALIAÇÃO PSICOLÓGICA";
            case NOTA_DE_OBSERVACAO_CLINICA:
                return "NOTA DE OBSERVAÇÃO CLÍNICA";
            case NOTA_DE_INTERVENCAO_TERAPEUTICA:
                return "NOTA DE INTERVENÇÃO TERAPÊUTICA";
            case NOTA_DE_RESPOSTA_AO_TRATAMENTO:
                return "NOTA DE RESPOSTA AO TRATAMENTO";
            case NOTA_DE_INTERCORRENCIA:
                return "NOTA DE INTERCORRÊNCIA";
            case NOTA_DE_ORIENTACAO_AO_PACIENTE:
                return "NOTA DE ORIENTAÇÃO AO PACIENTE";
            case NOTA_DE_PLANEJAMENTO_TERAPEUTICO:
                return "NOTA DE PLANEJAMENTO TERAPÊUTICO";
            case NOTA_DE_ACOMPANHAMENTO_DE_METAS:
                return "NOTA DE ACOMPANHAMENTO DE METAS";
            case NOTA_DE_ENCERRAMENTO_DO_ATENDIMENTO:
                return "NOTA DE ENCERRAMENTO DO ATENDIMENTO";
            case NOTA_DE_ENCAMINHAMENTO:
                return "NOTA DE ENCAMINHAMENTO";
            case NOTA_DE_CONTATO_COM_O_PACIENTE:
                return "NOTA DE CONTATO COM O PACIENTE";
            case NOTA_ADMINISTRATIVA_RELACIONADA_AO_ATENDIMENTO:
                return "NOTA ADMINISTRATIVA DO ATENDIMENTO";
            default:
                return tipo.name().replace('_', ' ');
        }
    }

    public static String formatarTipoNotaSubtitulo(TipoNotaClinica tipo) {
        if (tipo == null) {
            return "Evolução Clínica";
        }
        if (tipo == TipoNotaClinica.EVOLUCAO_CLINICA) {
            return "Evolução Clínica";
        }
        String m = formatarTipoNotaMaiusculo(tipo).toLowerCase();
        if (m.isEmpty()) {
            return "Evolução Clínica";
        }
        return Character.toUpperCase(m.charAt(0)) + m.substring(1);
    }

    private static JButton criarBotaoAcaoCard(String texto, Icon icone, Color corFundo, Color corTexto, Color corBorda, boolean habilitado) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                if (corBorda != null) {
                    g2.setColor(corBorda);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setBackground(corFundo);
        btn.setForeground(corTexto);
        if (icone != null) {
            btn.setIcon(icone);
            btn.setIconTextGap(3);
        }
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(3, 6, 3, 6));
        btn.setEnabled(habilitado);
        if (habilitado) {
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
        return btn;
    }

    private static JLabel criarBadgeStatusNota(String texto, Color corFundo) {
        JLabel badge = new JLabel(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(corFundo);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        badge.setForeground(Color.WHITE);
        badge.setOpaque(false);
        badge.setBorder(new EmptyBorder(2, 6, 2, 6));
        return badge;
    }

    // =========================================================================
    // ESTILIZAÇÃO DAS 3 SUBTELAS (INATIVAR, RETIFICAR E VISUALIZAR NOTA CLÍNICA)
    // =========================================================================
    /**
     * Aplica o design visual da subtela InativarNotaClinicaView (conforme
     * mockup).
     */
    public static void aplicarDesignInativarNota(
            javax.swing.JDialog dialog,
            JLabel lblTitulo,
            JLabel lblNotaSelecionada,
            JLabel lblMotivo,
            JLabel lblDataAlteracao,
            JTextField txtIdNotaClinica,
            JTextField txtDataHoraAlteracao,
            JScrollPane scrollMotivo,
            JTextArea txtMotivoInativacao,
            JButton btnCancelar,
            JButton btnConfirmar
    ) {
        estilizarDialogNotaComMotivo(
                dialog,
                "Inativar Nota Clínica",
                criarIconeHeaderDocMenos(42, 42),
                lblNotaSelecionada,
                "Nota Selecionada:",
                txtIdNotaClinica,
                lblDataAlteracao,
                "Evolução Clínica alterada em:",
                txtDataHoraAlteracao,
                criarIconeProibidoVerde(18, 18),
                lblMotivo,
                "Motivo da inativação (Obrigatório):",
                scrollMotivo,
                txtMotivoInativacao,
                "Informe o motivo da inativação...",
                btnCancelar,
                "Cancelar",
                btnConfirmar,
                "Confirmar inativação"
        );
    }

    /**
     * Aplica o design visual da subtela RetificarNotaClinicaView (conforme
     * mockup).
     */
    public static void aplicarDesignRetificarNota(
            javax.swing.JDialog dialog,
            JLabel lblTitulo,
            JLabel lblNotaRetificada,
            JLabel lblMotivo,
            JLabel lblDataRetificada,
            JTextField txtIdNotaRetificada,
            JTextField txtDataHoraAlteracaoRetificada,
            JScrollPane scrollMotivo,
            JTextArea txtMotivoRetificacao,
            JButton btnCancelar,
            JButton btnConfirmar
    ) {
        estilizarDialogNotaComMotivo(
                dialog,
                "Retificar Nota Clínica",
                criarIconeHeaderDocLapis(42, 42),
                lblNotaRetificada,
                "Nota retificada:",
                txtIdNotaRetificada,
                lblDataRetificada,
                "Nota retificada em:",
                txtDataHoraAlteracaoRetificada,
                criarIconeLapisVerde(18, 18),
                lblMotivo,
                "Motivo da Retificação da nota (Obrigatório):",
                scrollMotivo,
                txtMotivoRetificacao,
                "Informe o motivo da retificação...",
                btnCancelar,
                "Cancelar",
                btnConfirmar,
                "Confirmar Retificação"
        );
    }

    private static void estilizarDialogNotaComMotivo(
            javax.swing.JDialog dialog,
            String tituloHeader,
            Icon iconeHeader,
            JLabel lblCampo1,
            String textoCampo1,
            JTextField txtCampo1,
            JLabel lblCampo2,
            String textoCampo2,
            JTextField txtCampo2,
            Icon iconeCampo3,
            JLabel lblCampo3,
            String textoCampo3,
            JScrollPane scrollMotivo,
            JTextArea txtMotivo,
            String placeholderMotivo,
            JButton btnCancelar,
            String textoCancelar,
            JButton btnConfirmar,
            String textoConfirmar
    ) {
        dialog.setTitle(tituloHeader);
        dialog.setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        // 1. Cabeçalho verde com faixa diagonal e ícone branco à esquerda
        JPanel bannerHeader = criarBannerHeaderVerde(tituloHeader, iconeHeader);
        root.add(bannerHeader, BorderLayout.NORTH);

        // 2. Corpo branco com ícones circulares verdes e campos arredondados
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(20, 26, 20, 26));

        // Linha 1: # + Rótulo + Campo ID
        JPanel row1 = new JPanel(new BorderLayout(12, 0));
        row1.setOpaque(false);
        row1.setAlignmentX(Component.LEFT_ALIGNMENT);
        row1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JPanel left1 = new JPanel();
        left1.setLayout(new BoxLayout(left1, BoxLayout.X_AXIS));
        left1.setOpaque(false);
        left1.add(criarCirculoIconeVerde(criarIconeHashtagVerde(18, 18), 38));
        left1.add(Box.createHorizontalStrut(12));
        lblCampo1.setText(textoCampo1);
        lblCampo1.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblCampo1.setForeground(new Color(15, 23, 42));
        left1.add(lblCampo1);
        left1.add(Box.createHorizontalStrut(10));

        estilizarTextFieldSomenteLeitura(txtCampo1);
        Container boxCampo1 = criarBoxCampoLeitura(txtCampo1, null);
        row1.add(left1, BorderLayout.WEST);
        row1.add(boxCampo1, BorderLayout.CENTER);
        body.add(row1);
        body.add(Box.createVerticalStrut(14));

        // Linha 2: Calendário + Rótulo + Campo Data/Hora com ícone de calendário à direita
        JPanel row2 = new JPanel(new BorderLayout(12, 0));
        row2.setOpaque(false);
        row2.setAlignmentX(Component.LEFT_ALIGNMENT);
        row2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JPanel left2 = new JPanel();
        left2.setLayout(new BoxLayout(left2, BoxLayout.X_AXIS));
        left2.setOpaque(false);
        left2.add(criarCirculoIconeVerde(criarIconeCalendarioVerde(18, 18), 38));
        left2.add(Box.createHorizontalStrut(12));
        lblCampo2.setText(textoCampo2);
        lblCampo2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblCampo2.setForeground(new Color(15, 23, 42));
        left2.add(lblCampo2);
        left2.add(Box.createHorizontalStrut(10));

        estilizarTextFieldSomenteLeitura(txtCampo2);
        JLabel icoDirCal = new JLabel(criarIconeCalendarioVerde(16, 16));
        icoDirCal.setBorder(new EmptyBorder(0, 4, 0, 6));
        Container boxCampo2 = criarBoxCampoLeitura(txtCampo2, icoDirCal);
        row2.add(left2, BorderLayout.WEST);
        row2.add(boxCampo2, BorderLayout.CENTER);
        body.add(row2);
        body.add(Box.createVerticalStrut(14));

        // Linha 3: Ícone (proibido/lápis) + Rótulo do motivo
        JPanel row3 = new JPanel(new BorderLayout(12, 0));
        row3.setOpaque(false);
        row3.setAlignmentX(Component.LEFT_ALIGNMENT);
        row3.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JPanel left3 = new JPanel();
        left3.setLayout(new BoxLayout(left3, BoxLayout.X_AXIS));
        left3.setOpaque(false);
        left3.add(criarCirculoIconeVerde(iconeCampo3, 38));
        left3.add(Box.createHorizontalStrut(12));
        lblCampo3.setText(textoCampo3);
        lblCampo3.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblCampo3.setForeground(new Color(15, 23, 42));
        left3.add(lblCampo3);
        row3.add(left3, BorderLayout.WEST);
        body.add(row3);
        body.add(Box.createVerticalStrut(8));

        // Caixa de texto do motivo arredondada com placeholder
        txtMotivo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtMotivo.setForeground(new Color(30, 41, 59));
        txtMotivo.setLineWrap(true);
        txtMotivo.setWrapStyleWord(true);
        txtMotivo.setOpaque(false);
        instalarPlaceholderTextArea(txtMotivo, placeholderMotivo);

        scrollMotivo.setOpaque(false);
        scrollMotivo.getViewport().setOpaque(false);
        scrollMotivo.setBorder(BorderFactory.createEmptyBorder());
        ComponenteUtil.formatarScrollInvisivel(scrollMotivo);

        Container boxMotivo = new Container();
        boxMotivo.removeShadow();
        boxMotivo.setBackground(Color.WHITE);
        boxMotivo.setBorderRadius(14);
        boxMotivo.setBorder(new Color(186, 198, 214), 1);
        boxMotivo.setLayout(new BorderLayout());
        boxMotivo.setBorder(new EmptyBorder(6, 6, 6, 6));
        boxMotivo.add(scrollMotivo, BorderLayout.CENTER);
        boxMotivo.setAlignmentX(Component.LEFT_ALIGNMENT);
        boxMotivo.setPreferredSize(new Dimension(520, 175));

        JPanel motivoIndentWrapper = new JPanel(new BorderLayout());
        motivoIndentWrapper.setOpaque(false);
        motivoIndentWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        motivoIndentWrapper.setBorder(new EmptyBorder(0, 48, 0, 0));
        motivoIndentWrapper.add(boxMotivo, BorderLayout.CENTER);
        body.add(motivoIndentWrapper);

        root.add(body, BorderLayout.CENTER);

        // 3. Barra de rodapé verde-clara com botões Cancelar e Confirmar
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(new Color(231, 246, 236));
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(209, 235, 218)),
                new EmptyBorder(14, 52, 14, 34)
        ));

        estilizarBotaoCancelarSubtela(btnCancelar, textoCancelar);
        estilizarBotaoConfirmarSubtela(btnConfirmar, textoConfirmar);

        footer.add(btnCancelar, BorderLayout.WEST);
        footer.add(btnConfirmar, BorderLayout.EAST);

        root.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setMinimumSize(new Dimension(610, 495));
        dialog.setPreferredSize(new Dimension(610, 495));
        dialog.pack();
    }

    /**
     * Aplica o design visual da subtela VisualizarNotaClinicaView (conforme
     * mockup).
     */
    public static void aplicarDesignVisualizarNota(
            javax.swing.JDialog dialog,
            JLabel lblTitulo,
            JLabel lblIdNota,
            JLabel lblData,
            JLabel lblHorario,
            JLabel lblTipo,
            JLabel lblRelatorio,
            JLabel lblObservacao,
            JTextField txtIDNota,
            JTextField txtData,
            JTextField txtHorarioCriacao,
            JTextField txtTipoNotaClinica,
            JScrollPane scrollEvolucao,
            JTextArea txtEvolucaoClinica,
            JScrollPane scrollObservacao,
            JTextArea txtObservacao,
            JLabel lblNomeProfissional,
            JTextField txtNomeProfissional,
            JLabel lblCrpProfissional,
            JTextField txtCrpProfissional
    ) {
        dialog.setTitle("Visualizar Nota");
        //2027-01-02 Guilherme: Permite redimensionar a janela para leitura confortável de notas extensas
        dialog.setResizable(true);

        if (txtHorarioCriacao.getText() != null && txtHorarioCriacao.getText().contains(".")) {
            txtHorarioCriacao.setText(txtHorarioCriacao.getText().substring(0, txtHorarioCriacao.getText().indexOf('.')));
        }

        //2027-01-02 Guilherme: Calcula dimensões confortáveis limitadas à área útil do monitor
        int targetW = 760;
        int targetH = 760;
        try {
            Rectangle usable = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            if (usable != null && usable.width > 0 && usable.height > 0) {
                targetW = Math.min(760, Math.max(620, (int) (usable.width * 0.88)));
                targetH = Math.min(760, Math.max(580, (int) (usable.height * 0.88)));
            }
        } catch (HeadlessException ignored) {
        }

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        // 1. Cabeçalho verde com ícone de documento + lupa
        JPanel bannerHeader = criarBannerHeaderVerde("Visualizar Nota", criarIconeHeaderDocLupa(42, 42));
        bannerHeader.setPreferredSize(new Dimension(targetW, 64));
        root.add(bannerHeader, BorderLayout.NORTH);

        //2027-01-02 Guilherme: Layout GridBag proporcional para priorizar área de leitura clínica
        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(16, 26, 14, 26));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        //2027-01-02 Guilherme: Grade compacta 2x2 de metadados (libera espaço vertical e evita cortes laterais)
        JPanel gridMetadados = new JPanel(new GridLayout(2, 2, 16, 10));
        gridMetadados.setOpaque(false);
        gridMetadados.add(criarCelulaMetadadoVisualizar(
                criarIconeHashtagVerde(15, 15),
                lblIdNota,
                "ID NOTA",
                txtIDNota
        ));
        gridMetadados.add(criarCelulaMetadadoVisualizar(
                criarIconeTagVerde(15, 15),
                lblTipo,
                "Tipo da nota",
                txtTipoNotaClinica
        ));
        gridMetadados.add(criarCelulaMetadadoVisualizar(
                criarIconeCalendarioVerde(15, 15),
                lblData,
                "Data da criação",
                txtData
        ));
        gridMetadados.add(criarCelulaMetadadoVisualizar(
                criarIconeRelogioTransparente(new Color(13, 122, 59), 15, 15),
                lblHorario,
                "Horário de criação",
                txtHorarioCriacao
        ));

        gbc.gridy = 0;
        gbc.weighty = 0.0;
        gbc.insets = new Insets(0, 0, 14, 0);
        body.add(gridMetadados, gbc);

        //2027-01-02 Guilherme: Balanceia dinamicamente o espaço entre Evolução Clínica e Observação conforme o volume de texto
        int lenEvo = txtEvolucaoClinica.getText() != null ? txtEvolucaoClinica.getText().trim().length() : 0;
        int lenObs = txtObservacao.getText() != null ? txtObservacao.getText().trim().length() : 0;
        double weightEvo = 0.60;
        double weightObs = 0.40;
        int alturaEvo = 230;
        int alturaObs = 155;
        if (lenObs > 180 && lenObs > lenEvo * 1.5) {
            weightEvo = 0.42;
            weightObs = 0.58;
            alturaEvo = 165;
            alturaObs = 225;
        } else if (lenEvo > 350 && lenObs <= 80) {
            weightEvo = 0.70;
            weightObs = 0.30;
            alturaEvo = 270;
            alturaObs = 115;
        }

        // Seção 1: Relatório evolução clínica
        gbc.gridy = 1;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 6, 0);
        body.add(criarTituloSecaoVisualizar(criarIconeGraficoBarrasVerde(18, 18), lblRelatorio, "Relatório evolução clínica:"), gbc);

        gbc.gridy = 2;
        gbc.weighty = weightEvo;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 14, 0);
        body.add(criarBoxTextoComIconeDocumento(scrollEvolucao, txtEvolucaoClinica, alturaEvo, 110), gbc);

        // Seção 2: Observação
        gbc.gridy = 3;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 6, 0);
        body.add(criarTituloSecaoVisualizar(criarIconeOlhoVerde(20, 16), lblObservacao, "Observação:"), gbc);

        gbc.gridy = 4;
        gbc.weighty = weightObs;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 14, 0);
        body.add(criarBoxTextoComIconeDocumento(scrollObservacao, txtObservacao, alturaObs, 95), gbc);

        // Seção 3: Nome e CRP do profissional
        JPanel rowProfCrp = new JPanel(new BorderLayout(14, 0));
        rowProfCrp.setOpaque(false);

        JPanel colNome = new JPanel(new BorderLayout(8, 0));
        colNome.setOpaque(false);
        JPanel leftNome = new JPanel();
        leftNome.setLayout(new BoxLayout(leftNome, BoxLayout.X_AXIS));
        leftNome.setOpaque(false);
        leftNome.add(criarCirculoIconeVerde(criarIconeUsuarioVerde(16, 16), 34));
        leftNome.add(Box.createHorizontalStrut(8));
        lblNomeProfissional.setText("Nome:");
        lblNomeProfissional.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblNomeProfissional.setForeground(new Color(15, 23, 42));
        leftNome.add(lblNomeProfissional);
        estilizarTextFieldSomenteLeitura(txtNomeProfissional);
        Container boxNome = criarBoxCampoLeitura(txtNomeProfissional, null);
        boxNome.setPreferredSize(new Dimension(260, 34));
        colNome.add(leftNome, BorderLayout.WEST);
        colNome.add(boxNome, BorderLayout.CENTER);

        JPanel colCrp = new JPanel(new BorderLayout(8, 0));
        colCrp.setOpaque(false);
        lblCrpProfissional.setText("CRP:");
        lblCrpProfissional.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblCrpProfissional.setForeground(new Color(15, 23, 42));
        estilizarTextFieldSomenteLeitura(txtCrpProfissional);
        Container boxCrp = criarBoxCampoLeitura(txtCrpProfissional, null);
        boxCrp.setPreferredSize(new Dimension(160, 34));
        colCrp.add(lblCrpProfissional, BorderLayout.WEST);
        colCrp.add(boxCrp, BorderLayout.CENTER);

        rowProfCrp.add(colNome, BorderLayout.CENTER);
        rowProfCrp.add(colCrp, BorderLayout.EAST);

        gbc.gridy = 5;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 0);
        body.add(rowProfCrp, gbc);

        root.add(body, BorderLayout.CENTER);

        // 3. Barra de rodapé verde-clara com "/ (i) Informações da nota" à direita
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(new Color(231, 246, 236));
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(209, 235, 218)),
                new EmptyBorder(9, 24, 9, 24)
        ));

        JPanel infoRight = new JPanel();
        infoRight.setLayout(new BoxLayout(infoRight, BoxLayout.X_AXIS));
        infoRight.setOpaque(false);

        JLabel lblSlash = new JLabel("/");
        lblSlash.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblSlash.setForeground(new Color(46, 150, 88));

        JLabel lblIcoInfo = new JLabel(criarIconeInfoCirculoVerde(18, 18));
        JLabel lblTextoInfo = new JLabel("Informações da nota");
        lblTextoInfo.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        lblTextoInfo.setForeground(new Color(13, 82, 44));

        infoRight.add(lblSlash);
        infoRight.add(Box.createHorizontalStrut(8));
        infoRight.add(lblIcoInfo);
        infoRight.add(Box.createHorizontalStrut(6));
        infoRight.add(lblTextoInfo);

        footer.add(infoRight, BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setMinimumSize(new Dimension(620, 560));
        dialog.setPreferredSize(new Dimension(targetW, targetH));
        dialog.pack();
    }

    //2027-01-02 Guilherme: Célula compacta de metadado (ícone + rótulo sutil acima do valor) para grade 2x2
    private static JPanel criarCelulaMetadadoVisualizar(
            Icon icone,
            JLabel lbl,
            String textoLabel,
            JTextField txt
    ) {
        JPanel cell = new JPanel(new BorderLayout(10, 0));
        cell.setOpaque(false);

        JPanel icoWrap = new JPanel(new BorderLayout());
        icoWrap.setOpaque(false);
        icoWrap.setBorder(new EmptyBorder(12, 0, 0, 0));
        icoWrap.add(criarCirculoIconeVerde(icone, 32), BorderLayout.NORTH);

        lbl.setText(textoLabel);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(new Color(100, 116, 139));
        lbl.setBorder(new EmptyBorder(0, 2, 3, 0));

        estilizarTextFieldSomenteLeitura(txt);
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txt.setBorder(new EmptyBorder(3, 10, 3, 8));
        Container box = criarBoxCampoLeitura(txt, null);
        box.setPreferredSize(new Dimension(120, 32));

        JPanel rightStack = new JPanel(new BorderLayout());
        rightStack.setOpaque(false);
        rightStack.add(lbl, BorderLayout.NORTH);
        rightStack.add(box, BorderLayout.CENTER);

        cell.add(icoWrap, BorderLayout.WEST);
        cell.add(rightStack, BorderLayout.CENTER);
        return cell;
    }

    private static JPanel criarTituloSecaoVisualizar(Icon icone, JLabel lbl, String texto) {
        JPanel headerSecao = new JPanel();
        headerSecao.setLayout(new BoxLayout(headerSecao, BoxLayout.X_AXIS));
        headerSecao.setOpaque(false);
        headerSecao.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel barraVertical = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(13, 122, 59));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 3, 3);
                g2.dispose();
            }
        };
        barraVertical.setOpaque(false);
        barraVertical.setPreferredSize(new Dimension(4, 22));
        barraVertical.setMaximumSize(new Dimension(4, 22));

        JLabel icoLbl = new JLabel(icone);
        lbl.setText(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lbl.setForeground(new Color(13, 104, 50));

        headerSecao.add(barraVertical);
        headerSecao.add(Box.createHorizontalStrut(8));
        headerSecao.add(icoLbl);
        headerSecao.add(Box.createHorizontalStrut(8));
        headerSecao.add(lbl);
        return headerSecao;
    }

    //2027-01-02 Guilherme: Caixa de leitura clínica ampla sem scroll falso e com rolagem suave sob demanda
    private static Container criarBoxTextoComIconeDocumento(JScrollPane scroll, JTextArea area, int alturaPref, int alturaMin) {
        area.setEditable(false);
        area.setRows(0);
        area.setColumns(0);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        area.setForeground(new Color(15, 23, 42));
        area.setBorder(new EmptyBorder(4, 6, 6, 8));
        try {
            area.setCaretPosition(0);
        } catch (IllegalArgumentException ignored) {
        }

        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        ComponenteUtil.formatarScrollInvisivel(scroll);
        if (scroll.getVerticalScrollBar() != null) {
            scroll.getVerticalScrollBar().setUnitIncrement(16);
        }

        JLabel icoDoc = new JLabel(criarIconeDocumentoVerdePreenchido(20, 24));
        icoDoc.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        icoDoc.setBorder(new EmptyBorder(5, 4, 0, 2));

        Container box = new Container();
        box.removeShadow();
        box.setBackground(new Color(248, 250, 252));
        box.setBorderRadius(12);
        box.setBorder(new Color(203, 213, 225), 1);
        box.setLayout(new BorderLayout(6, 0));
        box.setBorder(new EmptyBorder(8, 10, 8, 8));
        box.add(icoDoc, BorderLayout.WEST);
        box.add(scroll, BorderLayout.CENTER);
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.setMinimumSize(new Dimension(200, alturaMin));
        box.setPreferredSize(new Dimension(680, alturaPref));
        return box;
    }

    private static void estilizarTextFieldSomenteLeitura(JTextField txt) {
        txt.setEditable(false);
        txt.setOpaque(false);
        txt.setBorder(new EmptyBorder(4, 10, 4, 8));
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txt.setForeground(new Color(15, 23, 42));
    }

    private static Container criarBoxCampoLeitura(JTextField txt, JComponent trailingComp) {
        Container box = new Container();
        box.removeShadow();
        box.setBackground(new Color(241, 245, 249));
        box.setBorderRadius(12);
        box.setBorder(new Color(195, 207, 222), 1);
        box.setLayout(new BorderLayout(4, 0));
        box.setBorder(new EmptyBorder(2, 4, 2, 6));
        box.add(txt, BorderLayout.CENTER);
        if (trailingComp != null) {
            box.add(trailingComp, BorderLayout.EAST);
        }
        box.setPreferredSize(new Dimension(240, 36));
        return box;
    }

    private static CircularIconLabel criarCirculoIconeVerde(Icon icone, int diametro) {
        CircularIconLabel circle = new CircularIconLabel();
        circle.setShadowBlur(0);
        circle.setBackground(new Color(220, 252, 231));
        circle.setIconColor(null);
        circle.setIcon(icone);
        circle.setIconWidth(icone.getIconWidth());
        circle.setIconHeight(icone.getIconHeight());
        circle.setPreferredSize(new Dimension(diametro, diametro));
        circle.setMinimumSize(new Dimension(diametro, diametro));
        circle.setMaximumSize(new Dimension(diametro, diametro));
        return circle;
    }

    private static JPanel criarBannerHeaderVerde(final String titulo, final Icon icone) {
        JPanel banner = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                java.awt.GradientPaint gp = new java.awt.GradientPaint(
                        0, 0, new Color(20, 148, 78),
                        w, h, new Color(11, 108, 53)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, w, h);

                // Faixas diagonais translúcidas à direita como nos mockups
                g2.setColor(new Color(255, 255, 255, 28));
                java.awt.Polygon p1 = new java.awt.Polygon(
                        new int[]{w - 170, w - 95, w - 35, w - 110},
                        new int[]{h, 0, 0, h},
                        4
                );
                g2.fillPolygon(p1);
                java.awt.Polygon p2 = new java.awt.Polygon(
                        new int[]{w - 85, w - 15, w, w - 30},
                        new int[]{h, 0, 0, h},
                        4
                );
                g2.fillPolygon(p2);
                g2.dispose();
            }
        };
        banner.setOpaque(false);
        banner.setPreferredSize(new Dimension(595, 70));
        banner.setBorder(new EmptyBorder(12, 26, 12, 26));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.X_AXIS));
        left.setOpaque(false);

        JLabel lblIco = new JLabel(icone);
        JPanel sep = new JPanel();
        sep.setBackground(new Color(255, 255, 255, 110));
        sep.setPreferredSize(new Dimension(1, 38));
        sep.setMaximumSize(new Dimension(1, 38));

        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTit.setForeground(Color.WHITE);

        left.add(lblIco);
        left.add(Box.createHorizontalStrut(16));
        left.add(sep);
        left.add(Box.createHorizontalStrut(18));
        left.add(lblTit);

        banner.add(left, BorderLayout.WEST);
        return banner;
    }

    private static void estilizarBotaoCancelarSubtela(JButton btn, String texto) {
        btn.setText(texto);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        btn.setForeground(new Color(13, 82, 44));
        btn.setBackground(new Color(242, 251, 245));
        btn.setIcon(criarIconeCirculoXVerde(18, 18));
        btn.setIconTextGap(8);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(18, 107, 56), 1, true),
                new EmptyBorder(7, 28, 7, 28)
        ));
    }

    private static void estilizarBotaoConfirmarSubtela(JButton btn, String texto) {
        btn.setText(texto);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        btn.setForeground(Color.WHITE);
        btn.setIcon(criarIconeCheckBranco(18, 18));
        btn.setIconTextGap(8);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        BotaoEstilo.aplicarEfeito(
                btn,
                new Color(14, 122, 60),
                new Color(11, 102, 49),
                new Color(9, 82, 39)
        );
        btn.setBorder(new EmptyBorder(8, 30, 8, 30));
    }

    // Ícones vetoriais nítidos para as subtelas
    private static Icon criarIconeHeaderDocMenos(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawRoundRect(4, 3, 24, 32, 5, 5);
        g2.drawLine(9, 11, 18, 11);
        g2.drawLine(9, 17, 22, 17);
        g2.drawLine(9, 23, 18, 23);
        g2.setColor(new Color(16, 130, 68));
        g2.fillOval(21, 21, 16, 16);
        g2.setColor(Color.WHITE);
        g2.drawOval(21, 21, 16, 16);
        g2.drawLine(25, 29, 33, 29);
        g2.dispose();
        return new ImageIcon(img);
    }

    private static Icon criarIconeHeaderDocLapis(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawRoundRect(4, 3, 24, 32, 5, 5);
        g2.drawLine(9, 11, 20, 11);
        g2.drawLine(9, 17, 22, 17);
        g2.drawLine(9, 23, 17, 23);
        g2.drawLine(22, 29, 34, 17);
        g2.drawLine(25, 32, 37, 20);
        g2.drawLine(21, 33, 25, 32);
        g2.dispose();
        return new ImageIcon(img);
    }

    private static Icon criarIconeHeaderDocLupa(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawRoundRect(4, 3, 24, 32, 5, 5);
        g2.drawLine(9, 11, 20, 11);
        g2.drawLine(9, 17, 22, 17);
        g2.drawLine(9, 23, 17, 23);
        g2.setColor(new Color(16, 130, 68));
        g2.fillOval(20, 20, 13, 13);
        g2.setColor(Color.WHITE);
        g2.drawOval(20, 20, 13, 13);
        g2.drawLine(31, 31, 37, 37);
        g2.dispose();
        return new ImageIcon(img);
    }

    private static Icon criarIconeHashtagVerde(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(13, 115, 55));
        g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(6, 2, 4, h - 3);
        g2.drawLine(w - 5, 2, w - 7, h - 3);
        g2.drawLine(2, 6, w - 3, 6);
        g2.drawLine(2, h - 6, w - 3, h - 6);
        g2.dispose();
        return new ImageIcon(img);
    }

    private static Icon criarIconeCalendarioVerde(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(13, 115, 55));
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawRoundRect(2, 3, w - 4, h - 5, 3, 3);
        g2.drawLine(2, 7, w - 2, 7);
        g2.drawLine(5, 1, 5, 4);
        g2.drawLine(w - 6, 1, w - 6, 4);
        g2.dispose();
        return new ImageIcon(img);
    }

    private static Icon criarIconeProibidoVerde(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(13, 115, 55));
        g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawOval(2, 2, w - 4, h - 4);
        g2.drawLine(4, 4, w - 4, h - 4);
        g2.dispose();
        return new ImageIcon(img);
    }

    private static Icon criarIconeLapisVerde(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(13, 115, 55));
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(3, h - 3, 7, h - 4);
        g2.drawLine(3, h - 3, 4, h - 7);
        g2.drawLine(4, h - 7, w - 5, 2);
        g2.drawLine(7, h - 4, w - 2, 5);
        g2.drawLine(w - 5, 2, w - 2, 5);
        g2.dispose();
        return new ImageIcon(img);
    }

    private static Icon criarIconeTagVerde(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(13, 115, 55));
        g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int[] xs = {8, w - 2, w - 2, 9, 2};
        int[] ys = {2, 2, 9, h - 2, 9};
        g2.drawPolygon(xs, ys, 5);
        g2.fillOval(w - 6, 4, 3, 3);
        g2.dispose();
        return new ImageIcon(img);
    }

    private static Icon criarIconeGraficoBarrasVerde(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(13, 115, 55));
        g2.fillRoundRect(1, h - 7, 4, 6, 2, 2);
        g2.fillRoundRect(7, h - 11, 4, 10, 2, 2);
        g2.fillRoundRect(13, 2, 4, h - 3, 2, 2);
        g2.dispose();
        return new ImageIcon(img);
    }

    private static Icon criarIconeOlhoVerde(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(13, 115, 55));
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawOval(2, 2, w - 4, h - 4);
        g2.fillOval(w / 2 - 3, h / 2 - 3, 6, 6);
        g2.dispose();
        return new ImageIcon(img);
    }

    private static Icon criarIconeDocumentoVerdePreenchido(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(19, 132, 68));
        g2.fillRoundRect(2, 2, w - 4, h - 4, 5, 5);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(6, 9, w - 7, 9);
        g2.drawLine(6, 14, w - 6, 14);
        g2.drawLine(6, 19, w - 9, 19);
        g2.dispose();
        return new ImageIcon(img);
    }

    private static Icon criarIconeCirculoXVerde(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(13, 115, 55));
        g2.fillOval(1, 1, w - 2, h - 2);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(6, 6, w - 6, h - 6);
        g2.drawLine(w - 6, 6, 6, h - 6);
        g2.dispose();
        return new ImageIcon(img);
    }

    private static Icon criarIconeCheckBranco(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(3, h / 2 + 1, w / 2 - 1, h - 4);
        g2.drawLine(w / 2 - 1, h - 4, w - 3, 4);
        g2.dispose();
        return new ImageIcon(img);
    }

    private static Icon criarIconeInfoCirculoVerde(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(13, 115, 55));
        g2.fillOval(1, 1, w - 2, h - 2);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2.drawString("i", w / 2 - 2, h - 5);
        g2.dispose();
        return new ImageIcon(img);
    }

    private static void instalarCliqueTextoCompleto(
            Component[] alvos,
            final String tituloModal,
            final String subtituloMeta,
            final String textoCompleto
    ) {
        java.awt.event.MouseAdapter cliqueListener = new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                abrirModalTextoCompleto(e.getComponent(), tituloModal, subtituloMeta, textoCompleto);
            }
        };
        for (Component c : alvos) {
            if (c != null) {
                c.setCursor(new Cursor(Cursor.HAND_CURSOR));
                if (c instanceof JComponent) {
                    ((JComponent) c).setToolTipText("Clique para visualizar o texto completo");
                }
                c.addMouseListener(cliqueListener);
            }
        }
    }

    private static void abrirModalTextoCompleto(
            Component origem,
            String tituloModal,
            String subtituloMeta,
            String textoCompleto
    ) {
        java.awt.Window owner = origem != null ? javax.swing.SwingUtilities.getWindowAncestor(origem) : null;
        final javax.swing.JDialog dialog = new javax.swing.JDialog(
                owner,
                tituloModal,
                java.awt.Dialog.ModalityType.APPLICATION_MODAL
        );
        dialog.setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        JPanel bannerHeader = criarBannerHeaderVerde(tituloModal, criarIconeHeaderDocLupa(42, 42));
        root.add(bannerHeader, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(18, 24, 18, 24));

        if (subtituloMeta != null && !subtituloMeta.isBlank()) {
            JPanel metaRow = new JPanel();
            metaRow.setLayout(new BoxLayout(metaRow, BoxLayout.X_AXIS));
            metaRow.setOpaque(false);
            metaRow.setAlignmentX(Component.LEFT_ALIGNMENT);

            metaRow.add(criarCirculoIconeVerde(criarIconeInfoCirculoVerde(16, 16), 32));
            metaRow.add(Box.createHorizontalStrut(10));
            JLabel lblMeta = new JLabel(subtituloMeta);
            lblMeta.setFont(new Font("Segoe UI", Font.BOLD, 13));
            lblMeta.setForeground(new Color(30, 41, 59));
            metaRow.add(lblMeta);

            body.add(metaRow);
            body.add(Box.createVerticalStrut(14));
        }

        JTextArea areaTexto = new JTextArea(textoCompleto != null ? textoCompleto : "");
        areaTexto.setEditable(false);
        areaTexto.setLineWrap(true);
        areaTexto.setWrapStyleWord(true);
        areaTexto.setOpaque(false);
        areaTexto.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        areaTexto.setForeground(new Color(15, 23, 42));
        areaTexto.setBorder(new EmptyBorder(6, 8, 6, 8));
        areaTexto.setCaretPosition(0);

        JScrollPane scrollTexto = new JScrollPane(areaTexto);
        scrollTexto.setOpaque(false);
        scrollTexto.getViewport().setOpaque(false);
        scrollTexto.setBorder(BorderFactory.createEmptyBorder());
        ComponenteUtil.formatarScrollInvisivel(scrollTexto);

        Container boxTexto = new Container();
        boxTexto.removeShadow();
        boxTexto.setBackground(new Color(248, 250, 252));
        boxTexto.setBorderRadius(14);
        boxTexto.setBorder(new Color(203, 213, 225), 1);
        boxTexto.setLayout(new BorderLayout());
        boxTexto.setBorder(new EmptyBorder(8, 10, 8, 10));
        boxTexto.add(scrollTexto, BorderLayout.CENTER);
        boxTexto.setAlignmentX(Component.LEFT_ALIGNMENT);
        boxTexto.setPreferredSize(new Dimension(500, 195));

        body.add(boxTexto);
        root.add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(new Color(231, 246, 236));
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(209, 235, 218)),
                new EmptyBorder(12, 24, 12, 24)
        ));

        JButton btnFechar = new JButton("Fechar");
        estilizarBotaoConfirmarSubtela(btnFechar, "Fechar");
        btnFechar.addActionListener(e -> dialog.dispose());
        footer.add(btnFechar, BorderLayout.EAST);

        root.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setMinimumSize(new Dimension(560, 390));
        dialog.setPreferredSize(new Dimension(560, 390));
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    private static JButton criarBotaoTresPontosCard() {
        JButton btn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                int d = Math.min(w, h) - 2;
                int x = (w - d) / 2;
                int y = (h - d) / 2;
                g2.setColor(getModel().isRollover() ? new Color(241, 245, 249) : Color.WHITE);
                g2.fillOval(x, y, d, d);
                g2.setColor(new Color(30, 41, 59));
                g2.setStroke(new BasicStroke(1.35f));
                g2.drawOval(x, y, d, d);
                int cy = h / 2 - 2;
                int cx = w / 2;
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawOval(cx - 8, cy, 4, 4);
                g2.drawOval(cx - 2, cy, 4, 4);
                g2.drawOval(cx + 4, cy, 4, 4);
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(26, 26));
        btn.setMinimumSize(new Dimension(26, 26));
        btn.setMaximumSize(new Dimension(26, 26));
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setToolTipText("Mais opções");
        return btn;
    }

    private static Icon criarIconeUsuarioVerde(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(13, 115, 55));
        g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawOval(w / 2 - 3, 2, 6, 6);
        g2.drawArc(2, h / 2 + 1, w - 4, h / 2, 0, 180);
        g2.dispose();
        return new ImageIcon(img);
    }
}
