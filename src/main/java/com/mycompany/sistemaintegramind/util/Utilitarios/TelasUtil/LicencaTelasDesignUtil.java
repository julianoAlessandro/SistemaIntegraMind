package com.mycompany.sistemaintegramind.util.Utilitarios.TelasUtil;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

//2026-12-29 Guilherme: Utilitário visual centralizado para as telas de ativação de token, avisos de vencimento e expiração de licença
public final class LicencaTelasDesignUtil {

    private static final String FONTE_PADRAO = escolherFonteSistema();

    private LicencaTelasDesignUtil() {
    }

    private static String escolherFonteSistema() {
        String[] candidatas = {"Segoe UI", "DM Sans", "Carlito", "DejaVu Sans", "SansSerif"};
        String[] disponiveis = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();
        for (String candidata : candidatas) {
            for (String disp : disponiveis) {
                if (disp.equalsIgnoreCase(candidata)) {
                    return disp;
                }
            }
        }
        return "SansSerif";
    }

    private static Font fonte(int style, float size) {
        return new Font(FONTE_PADRAO, style, Math.round(size));
    }

    private static void configurarQualidade(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    // =========================================================================
    // 1. TELAS DE AVISO DE VENCIMENTO (15, 10, 5 e 1 dia)
    // =========================================================================

    private static final class TemaAviso {
        final int dias;
        final String numeroTexto;
        final String titulo;
        final String mensagemHtml;
        final Color corBorda;
        final Color corHeaderBg;
        final Color corBodyGradFim;
        final Color corHalo;
        final Color corIcone;
        final Color corNumero;
        final Color corDivisor;
        final Color corTitulo;
        final Color corBotao;
        final Color corBotaoHover;
        final Color corOndaClara;
        final Color corOndaMedia;
        final boolean iconeCalendario;

        TemaAviso(int dias, String numeroTexto, String titulo, String mensagemHtml,
                  Color corBorda, Color corHeaderBg, Color corBodyGradFim,
                  Color corHalo, Color corIcone, Color corNumero, Color corDivisor,
                  Color corTitulo, Color corBotao, Color corBotaoHover,
                  Color corOndaClara, Color corOndaMedia, boolean iconeCalendario) {
            this.dias = dias;
            this.numeroTexto = numeroTexto;
            this.titulo = titulo;
            this.mensagemHtml = mensagemHtml;
            this.corBorda = corBorda;
            this.corHeaderBg = corHeaderBg;
            this.corBodyGradFim = corBodyGradFim;
            this.corHalo = corHalo;
            this.corIcone = corIcone;
            this.corNumero = corNumero;
            this.corDivisor = corDivisor;
            this.corTitulo = corTitulo;
            this.corBotao = corBotao;
            this.corBotaoHover = corBotaoHover;
            this.corOndaClara = corOndaClara;
            this.corOndaMedia = corOndaMedia;
            this.iconeCalendario = iconeCalendario;
        }
    }

    private static TemaAviso obterTemaAviso(int dias) {
        if (dias == 15) {
            return new TemaAviso(
                    15,
                    "15 dias",
                    "Sua licença está próxima de vencer!",
                    "<html><body style='width:275px; line-height:1.38;'>Faltam 15 dias para que sua licença vença.<br>Renove-a para continuar usando o<br>sistema normalmente.</body></html>",
                    new Color(172, 219, 191),
                    new Color(246, 250, 247),
                    new Color(245, 252, 248),
                    new Color(224, 245, 232),
                    new Color(21, 128, 61),
                    new Color(14, 96, 51),
                    new Color(185, 223, 199),
                    new Color(14, 96, 51),
                    new Color(11, 102, 55),
                    new Color(8, 82, 44),
                    new Color(214, 242, 224, 175),
                    new Color(152, 214, 176, 200),
                    true
            );
        } else if (dias == 10) {
            return new TemaAviso(
                    10,
                    "10 dias",
                    "Atenção!",
                    "<html><body style='width:275px; line-height:1.38;'>Faltam 10 dias para que sua licença vença.<br>Não deixe para a última hora!</body></html>",
                    new Color(239, 221, 171),
                    new Color(253, 251, 244),
                    new Color(255, 252, 242),
                    new Color(254, 243, 211),
                    new Color(245, 184, 34),
                    new Color(138, 84, 4),
                    new Color(236, 216, 158),
                    new Color(229, 148, 0),
                    new Color(229, 154, 11),
                    new Color(201, 132, 6),
                    new Color(253, 240, 200, 175),
                    new Color(249, 218, 132, 200),
                    false
            );
        } else if (dias == 5) {
            return new TemaAviso(
                    5,
                    "5 dias",
                    "Urgência!",
                    "<html><body style='width:280px; line-height:1.38;'>Faltam apenas <b>5 dias</b> para o vencimento<br>da sua licença. Renove agora para evitar<br>a interrupção do sistema.</body></html>",
                    new Color(242, 197, 162),
                    new Color(253, 248, 244),
                    new Color(255, 249, 244),
                    new Color(253, 232, 216),
                    new Color(242, 95, 12),
                    new Color(200, 74, 8),
                    new Color(239, 189, 153),
                    new Color(232, 89, 12),
                    new Color(232, 89, 12),
                    new Color(202, 74, 6),
                    new Color(252, 226, 204, 175),
                    new Color(248, 190, 144, 200),
                    false
            );
        } else {
            return new TemaAviso(
                    1,
                    "1 dia",
                    "Crítico!",
                    "<html><body style='width:275px; line-height:1.38;'><b>Sua licença expira em 1 dia!</b><br>Renove imediatamente para<br>continuar utilizando o sistema.</body></html>",
                    new Color(236, 178, 184),
                    new Color(253, 246, 247),
                    new Color(255, 247, 248),
                    new Color(252, 226, 230),
                    new Color(208, 20, 30),
                    new Color(178, 16, 24),
                    new Color(232, 170, 176),
                    new Color(200, 22, 32),
                    new Color(200, 22, 32),
                    new Color(168, 14, 22),
                    new Color(250, 220, 224, 175),
                    new Color(240, 164, 174, 200),
                    false
            );
        }
    }

    //2026-12-29 Guilherme: Aplica o design visual de card de aviso de vencimento mantendo intacta a lógica do botão original
    public static void aplicarEstiloAvisoVencimento(JFrame frame, JButton btnEntendi, int dias) {
        if (frame == null || btnEntendi == null) {
            return;
        }
        TemaAviso tema = obterTemaAviso(dias);
        prepararJanelaSemBorda(frame);

        JPanel root = criarPainelCardAviso(frame, btnEntendi, tema);
        frame.setContentPane(root);
        frame.setSize(580, 326);
        frame.setLocationRelativeTo(null);
        frame.revalidate();
        frame.repaint();
    }

    //2026-12-29 Guilherme: Constrói o painel visual completo do card de aviso (também utilizável para pré-visualização)
    public static JPanel criarPainelCardAviso(JFrame frame, JButton btnEntendi, int dias) {
        return criarPainelCardAviso(frame, btnEntendi, obterTemaAviso(dias));
    }

    private static JPanel criarPainelCardAviso(final JFrame frame, final JButton btnEntendi, final TemaAviso tema) {
        final int shadowPad = 6;
        final int radius = 16;

        JPanel wrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                configurarQualidade(g2);

                int w = getWidth();
                int h = getHeight();
                int cx = shadowPad;
                int cy = shadowPad;
                int cw = w - shadowPad * 2;
                int ch = h - shadowPad * 2;

                // Sombra suave externa
                for (int i = shadowPad; i >= 1; i--) {
                    float alpha = 0.042f * (shadowPad - i + 1) / shadowPad;
                    g2.setColor(new Color(15, 23, 42, Math.round(alpha * 255)));
                    g2.fill(new RoundRectangle2D.Double(cx - i * 0.5, cy - i * 0.3 + 2, cw + i, ch + i, radius + i, radius + i));
                }

                Shape cardShape = new RoundRectangle2D.Double(cx, cy, cw, ch, radius, radius);
                g2.setClip(cardShape);

                // Fundo do corpo com gradiente sutil
                g2.setPaint(new GradientPaint(cx, cy + 52, Color.WHITE, cx + cw, cy + ch, tema.corBodyGradFim));
                g2.fillRect(cx, cy, cw, ch);

                // Cabeçalho sutil
                g2.setColor(tema.corHeaderBg);
                g2.fillRect(cx, cy, cw, 50);

                // Linha divisória do cabeçalho
                g2.setColor(new Color(tema.corBorda.getRed(), tema.corBorda.getGreen(), tema.corBorda.getBlue(), 115));
                g2.fillRect(cx, cy + 50, cw, 1);

                // Ondas decorativas no canto inferior direito (suaves e mais elevadas na lateral direita)
                Path2D ondaClara = new Path2D.Double();
                ondaClara.moveTo(cx + cw * 0.58, cy + ch);
                ondaClara.curveTo(cx + cw * 0.74, cy + ch - 10, cx + cw * 0.85, cy + ch - 74, cx + cw, cy + ch - 96);
                ondaClara.lineTo(cx + cw, cy + ch);
                ondaClara.closePath();
                g2.setColor(tema.corOndaClara);
                g2.fill(ondaClara);

                Path2D ondaMedia = new Path2D.Double();
                ondaMedia.moveTo(cx + cw * 0.70, cy + ch);
                ondaMedia.curveTo(cx + cw * 0.82, cy + ch - 10, cx + cw * 0.90, cy + ch - 52, cx + cw, cy + ch - 58);
                ondaMedia.lineTo(cx + cw, cy + ch);
                ondaMedia.closePath();
                g2.setColor(tema.corOndaMedia);
                g2.fill(ondaMedia);

                // Borda arredondada do card
                g2.setClip(null);
                g2.setColor(tema.corBorda);
                g2.setStroke(new BasicStroke(1.3f));
                g2.draw(new RoundRectangle2D.Double(cx + 0.5, cy + 0.5, cw - 1, ch - 1, radius, radius));

                g2.dispose();
            }
        };
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(shadowPad, shadowPad, shadowPad, shadowPad));

        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);

        // --- Header ---
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(0, 50));
        header.setBorder(new EmptyBorder(0, 16, 0, 10));

        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        brandPanel.setOpaque(false);
        JLabel lblLogo = new JLabel(criarIconeCerebro(29, new Color(21, 128, 61)));
        JLabel lblMarca = new JLabel("IntegraMind");
        lblMarca.setFont(fonte(Font.BOLD, 17.5f));
        lblMarca.setForeground(new Color(14, 96, 51));
        brandPanel.add(lblLogo);
        brandPanel.add(lblMarca);
        header.add(brandPanel, BorderLayout.WEST);

        JButton btnFechar = criarBotaoFecharX(frame, new Color(90, 102, 118));
        header.add(btnFechar, BorderLayout.EAST);

        if (frame != null) {
            habilitarArraste(frame, header);
        }

        // --- Corpo (2 colunas + divisor vertical) ---
        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(12, 20, 16, 22));
        GridBagConstraints gbc = new GridBagConstraints();

        // Coluna esquerda: halo + ícone + número + legenda (2 JLabels simples para nunca cortar texto)
        JPanel leftCol = new JPanel();
        leftCol.setOpaque(false);
        leftCol.setLayout(new BoxLayout(leftCol, BoxLayout.Y_AXIS));
        leftCol.setPreferredSize(new Dimension(176, 224));

        JLabel lblIcone = new JLabel(tema.iconeCalendario
                ? criarIconeCalendarioHalo(90, tema.corHalo, tema.corIcone)
                : criarIconeAlertaTrianguloHalo(90, tema.corHalo, tema.corIcone));
        lblIcone.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblNumero = new JLabel(tema.numeroTexto);
        lblNumero.setFont(fonte(Font.BOLD, 35f));
        lblNumero.setForeground(tema.corNumero);
        lblNumero.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub1 = new JLabel("para o vencimento");
        lblSub1.setFont(fonte(Font.PLAIN, 13.5f));
        lblSub1.setForeground(new Color(28, 37, 44));
        lblSub1.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub2 = new JLabel("da sua licença");
        lblSub2.setFont(fonte(Font.PLAIN, 13.5f));
        lblSub2.setForeground(new Color(28, 37, 44));
        lblSub2.setAlignmentX(Component.CENTER_ALIGNMENT);

        leftCol.add(Box.createVerticalGlue());
        leftCol.add(lblIcone);
        leftCol.add(Box.createVerticalStrut(4));
        leftCol.add(lblNumero);
        leftCol.add(Box.createVerticalStrut(1));
        leftCol.add(lblSub1);
        leftCol.add(lblSub2);
        leftCol.add(Box.createVerticalGlue());

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        body.add(leftCol, gbc);

        // Divisor vertical fino
        JPanel divisor = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(tema.corDivisor);
                g2.fillRect(0, 8, 1, Math.max(1, getHeight() - 22));
                g2.dispose();
            }
        };
        divisor.setOpaque(false);
        divisor.setPreferredSize(new Dimension(1, 184));
        gbc.gridx = 1;
        gbc.insets = new Insets(0, 8, 0, 18);
        gbc.fill = GridBagConstraints.VERTICAL;
        body.add(divisor, gbc);

        // Coluna direita: título + texto + botão Entendi
        JPanel rightCol = new JPanel();
        rightCol.setOpaque(false);
        rightCol.setLayout(new BoxLayout(rightCol, BoxLayout.Y_AXIS));

        JLabel lblTitulo = new JLabel(tema.titulo);
        lblTitulo.setFont(fonte(Font.BOLD, tema.dias == 15 ? 18f : 27f));
        lblTitulo.setForeground(tema.corTitulo);
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblMensagem = new JLabel(tema.mensagemHtml);
        lblMensagem.setFont(fonte(Font.PLAIN, 14f));
        lblMensagem.setForeground(new Color(30, 41, 51));
        lblMensagem.setAlignmentX(Component.LEFT_ALIGNMENT);

        estilizarBotaoArredondado(
                btnEntendi,
                "Entendi",
                criarIconeCheck(16, Color.WHITE),
                tema.corBotao,
                tema.corBotaoHover,
                null,
                12,
                156,
                42,
                15f
        );
        btnEntendi.setAlignmentX(Component.LEFT_ALIGNMENT);

        rightCol.add(Box.createVerticalStrut(10));
        rightCol.add(lblTitulo);
        rightCol.add(Box.createVerticalStrut(10));
        rightCol.add(lblMensagem);
        rightCol.add(Box.createVerticalGlue());
        rightCol.add(Box.createVerticalStrut(14));
        rightCol.add(btnEntendi);
        rightCol.add(Box.createVerticalStrut(6));

        gbc.gridx = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 0, 0);
        gbc.fill = GridBagConstraints.BOTH;
        body.add(rightCol, gbc);

        content.add(header, BorderLayout.NORTH);
        content.add(body, BorderLayout.CENTER);
        wrapper.add(content, BorderLayout.CENTER);
        return wrapper;
    }

    // =========================================================================
    // 2. TELA DE LICENÇA EXPIRADA (LicencaExpirouView)
    // =========================================================================

    //2026-12-29 Guilherme: Aplica o design visual da tela de licença expirada mantendo intacta a lógica do botão OK
    public static void aplicarEstiloLicencaExpirada(JFrame frame, JButton btnOk) {
        if (frame == null || btnOk == null) {
            return;
        }
        prepararJanelaSemBorda(frame);

        JPanel root = criarPainelLicencaExpirada(frame, btnOk);
        frame.setContentPane(root);
        frame.setSize(668, 446);
        frame.setLocationRelativeTo(null);
        frame.revalidate();
        frame.repaint();
    }

    //2026-12-29 Guilherme: Constrói o painel visual da tela de licença expirada
    public static JPanel criarPainelLicencaExpirada(final JFrame frame, final JButton btnOk) {
        final int shadowPad = 6;
        final int radius = 20;
        final Color vermelhoBorda = new Color(224, 24, 34);
        final Color vermelhoEscuro = new Color(188, 16, 24);

        JPanel wrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                configurarQualidade(g2);

                int w = getWidth();
                int h = getHeight();
                int cx = shadowPad;
                int cy = shadowPad;
                int cw = w - shadowPad * 2;
                int ch = h - shadowPad * 2;

                // Sombra externa sutil
                for (int i = shadowPad; i >= 1; i--) {
                    float alpha = 0.042f * (shadowPad - i + 1) / shadowPad;
                    g2.setColor(new Color(15, 23, 42, Math.round(alpha * 255)));
                    g2.fill(new RoundRectangle2D.Double(cx - i * 0.5, cy - i * 0.3 + 2, cw + i, ch + i, radius + i, radius + i));
                }

                Shape cardShape = new RoundRectangle2D.Double(cx, cy, cw, ch, radius, radius);
                g2.setClip(cardShape);

                // Fundo branco
                g2.setColor(Color.WHITE);
                g2.fillRect(cx, cy, cw, ch);

                // Divisor vermelho fino abaixo do cabeçalho
                g2.setColor(new Color(235, 58, 66));
                g2.fillRect(cx, cy + 56, cw, 1);

                // Camada de onda 1 (rosa claro de fundo - levemente mais baixa para dar respiro ao escudo e botão)
                Path2D ondaRosa = new Path2D.Double();
                ondaRosa.moveTo(cx, cy + ch * 0.65);
                ondaRosa.curveTo(cx + cw * 0.16, cy + ch * 0.76, cx + cw * 0.38, cy + ch * 0.94, cx + cw * 0.62, cy + ch * 0.93);
                ondaRosa.curveTo(cx + cw * 0.80, cy + ch * 0.91, cx + cw * 0.90, cy + ch * 0.79, cx + cw, cy + ch * 0.76);
                ondaRosa.lineTo(cx + cw, cy + ch);
                ondaRosa.lineTo(cx, cy + ch);
                ondaRosa.closePath();
                g2.setColor(new Color(252, 214, 218));
                g2.fill(ondaRosa);

                // Camada de onda 2 (coral médio)
                Path2D ondaCoral = new Path2D.Double();
                ondaCoral.moveTo(cx, cy + ch * 0.78);
                ondaCoral.curveTo(cx + cw * 0.22, cy + ch * 0.82, cx + cw * 0.42, cy + ch * 0.97, cx + cw * 0.68, cy + ch * 0.94);
                ondaCoral.curveTo(cx + cw * 0.82, cy + ch * 0.92, cx + cw * 0.91, cy + ch * 0.83, cx + cw, cy + ch * 0.81);
                ondaCoral.lineTo(cx + cw, cy + ch);
                ondaCoral.lineTo(cx, cy + ch);
                ondaCoral.closePath();
                g2.setColor(new Color(244, 118, 126));
                g2.fill(ondaCoral);

                // Camada de onda 3 (vermelho vibrante na base)
                Path2D ondaVermelha = new Path2D.Double();
                ondaVermelha.moveTo(cx, cy + ch * 0.85);
                ondaVermelha.curveTo(cx + cw * 0.20, cy + ch * 0.86, cx + cw * 0.42, cy + ch * 1.00, cx + cw * 0.64, cy + ch * 0.98);
                ondaVermelha.curveTo(cx + cw * 0.80, cy + ch * 0.96, cx + cw * 0.90, cy + ch * 0.84, cx + cw, cy + ch * 0.83);
                ondaVermelha.lineTo(cx + cw, cy + ch);
                ondaVermelha.lineTo(cx, cy + ch);
                ondaVermelha.closePath();
                g2.setColor(new Color(224, 22, 32));
                g2.fill(ondaVermelha);

                // Borda vermelha arredondada
                g2.setClip(null);
                g2.setColor(vermelhoBorda);
                g2.setStroke(new BasicStroke(2.2f));
                g2.draw(new RoundRectangle2D.Double(cx + 1, cy + 1, cw - 2, ch - 2, radius, radius));

                g2.dispose();
            }
        };
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(shadowPad, shadowPad, shadowPad, shadowPad));

        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);

        // --- Header ---
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(0, 56));
        header.setBorder(new EmptyBorder(0, 18, 0, 12));

        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 9));
        brandPanel.setOpaque(false);
        brandPanel.add(new JLabel(criarIconeCerebro(36, new Color(18, 122, 62))));

        JPanel sepHeader = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(new Color(203, 213, 225));
                g.fillRect(0, 2, 1, getHeight() - 4);
            }
        };
        sepHeader.setOpaque(false);
        sepHeader.setPreferredSize(new Dimension(1, 28));
        brandPanel.add(sepHeader);

        JLabel lblMarca = new JLabel("IntegraMind");
        lblMarca.setFont(fonte(Font.BOLD, 22.5f));
        lblMarca.setForeground(new Color(14, 106, 56));
        brandPanel.add(lblMarca);
        header.add(brandPanel, BorderLayout.WEST);

        JButton btnFechar = criarBotaoFecharX(frame, new Color(90, 102, 118));
        header.add(btnFechar, BorderLayout.EAST);

        if (frame != null) {
            habilitarArraste(frame, header);
        }

        // --- Centro (Escudo à esquerda + divisor vermelho + informações à direita) ---
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(14, 22, 4, 24));
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel lblEscudo = new JLabel(criarIconeEscudoCadeadoHalo(178));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.NORTH;
        gbc.insets = new Insets(4, 2, 0, 14);
        center.add(lblEscudo, gbc);

        JPanel divisorVermelho = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(new Color(220, 38, 38));
                g.fillRect(0, 4, 2, Math.max(1, getHeight() - 36));
            }
        };
        divisorVermelho.setOpaque(false);
        divisorVermelho.setPreferredSize(new Dimension(2, 188));
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.VERTICAL;
        gbc.insets = new Insets(4, 0, 12, 20);
        center.add(divisorVermelho, gbc);

        // Coluna direita
        JPanel rightCol = new JPanel();
        rightCol.setOpaque(false);
        rightCol.setLayout(new BoxLayout(rightCol, BoxLayout.Y_AXIS));

        JLabel lblTitulo = new JLabel("Licença Expirada!");
        lblTitulo.setFont(fonte(Font.BOLD, 34.5f));
        lblTitulo.setForeground(vermelhoEscuro);
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubtitulo = new JLabel(
                "<html><body style='width:320px; line-height:1.32;'>Sua licença de uso do IntegraMIND<br>expirou. O sistema foi <span style='color:#C81922;'><b>bloqueado</b></span>.</body></html>");
        lblSubtitulo.setFont(fonte(Font.PLAIN, 16.5f));
        lblSubtitulo.setForeground(new Color(26, 36, 48));
        lblSubtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Caixa rosa de alerta (BorderLayout + 2 JLabels simples centralizados verticalmente para renderização exata)
        JPanel caixaAlerta = new JPanel(new BorderLayout(14, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                configurarQualidade(g2);
                g2.setColor(new Color(253, 224, 227));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 12, 12));
                g2.setColor(new Color(245, 168, 174));
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 2, getHeight() - 2, 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        caixaAlerta.setOpaque(false);
        caixaAlerta.setBorder(new EmptyBorder(11, 14, 11, 16));
        caixaAlerta.setAlignmentX(Component.LEFT_ALIGNMENT);
        caixaAlerta.setPreferredSize(new Dimension(358, 66));
        caixaAlerta.setMinimumSize(new Dimension(340, 66));
        caixaAlerta.setMaximumSize(new Dimension(380, 68));

        JLabel lblIconeAlerta = new JLabel(criarIconeCirculoExclamacao(34, new Color(196, 18, 26)));
        lblIconeAlerta.setVerticalAlignment(SwingConstants.CENTER);
        caixaAlerta.add(lblIconeAlerta, BorderLayout.WEST);

        JPanel alertaTextoCol = new JPanel();
        alertaTextoCol.setOpaque(false);
        alertaTextoCol.setLayout(new BoxLayout(alertaTextoCol, BoxLayout.Y_AXIS));
        JLabel lblAlertaL1 = new JLabel("Renove sua licença para continuar");
        lblAlertaL1.setFont(fonte(Font.PLAIN, 14.5f));
        lblAlertaL1.setForeground(new Color(148, 22, 28));
        JLabel lblAlertaL2 = new JLabel("utilizando o sistema.");
        lblAlertaL2.setFont(fonte(Font.PLAIN, 14.5f));
        lblAlertaL2.setForeground(new Color(148, 22, 28));
        alertaTextoCol.add(Box.createVerticalGlue());
        alertaTextoCol.add(lblAlertaL1);
        alertaTextoCol.add(Box.createVerticalStrut(2));
        alertaTextoCol.add(lblAlertaL2);
        alertaTextoCol.add(Box.createVerticalGlue());
        caixaAlerta.add(alertaTextoCol, BorderLayout.CENTER);

        // Linha do telefone (alinhamento vertical preciso com ícone verde)
        JPanel phoneRow = new JPanel(new BorderLayout(12, 0));
        phoneRow.setOpaque(false);
        phoneRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        phoneRow.setMaximumSize(new Dimension(360, 48));

        JLabel lblTelIcon = new JLabel(criarIconeTelefone(28, new Color(18, 118, 60)));
        lblTelIcon.setVerticalAlignment(SwingConstants.CENTER);
        phoneRow.add(lblTelIcon, BorderLayout.WEST);

        JPanel phoneText = new JPanel();
        phoneText.setOpaque(false);
        phoneText.setLayout(new BoxLayout(phoneText, BoxLayout.Y_AXIS));
        JLabel lblTelLabel = new JLabel("Telefone para contato:");
        lblTelLabel.setFont(fonte(Font.PLAIN, 14.5f));
        lblTelLabel.setForeground(new Color(30, 41, 51));
        //2026-12-29 Guilherme: Permite selecionar/copiar o telefone com Ctrl+C ou com 1 clique no botão copiar
        final String numeroContato = "+55 19 997476035";
        JPanel phoneNumRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        phoneNumRow.setOpaque(false);
        phoneNumRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        final JTextField txtTelNum = new JTextField(numeroContato);
        txtTelNum.setEditable(false);
        txtTelNum.setOpaque(false);
        txtTelNum.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
        txtTelNum.setFont(fonte(Font.BOLD, 17f));
        txtTelNum.setForeground(new Color(14, 106, 56));
        txtTelNum.setSelectionColor(new Color(209, 242, 221));
        txtTelNum.setSelectedTextColor(new Color(10, 74, 38));
        txtTelNum.setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));

        final Icon icCopiarNormal = criarIconeDocumentosCopia(16, new Color(88, 104, 96));
        final Icon icCopiarHover = criarIconeDocumentosCopia(16, new Color(14, 106, 56));
        final Icon icCopiarOk = criarIconeCheck(15, new Color(21, 128, 61));
        final boolean[] hoverCopiarTel = {false};
        final boolean[] copiadoTel = {false};

        final JLabel lblStatusCopiado = new JLabel("Copiado!");
        lblStatusCopiado.setFont(fonte(Font.BOLD, 12f));
        lblStatusCopiado.setForeground(new Color(21, 128, 61));
        lblStatusCopiado.setBorder(new EmptyBorder(0, 4, 0, 0));
        lblStatusCopiado.setVisible(false);

        final JButton btnCopiarTel = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                configurarQualidade(g2);
                int w = getWidth();
                int h = getHeight();
                if (hoverCopiarTel[0] || copiadoTel[0]) {
                    g2.setColor(new Color(21, 128, 61, 22));
                    g2.fill(new RoundRectangle2D.Double(1, 1, w - 2, h - 2, 7, 7));
                }
                Icon ic = copiadoTel[0] ? icCopiarOk : (hoverCopiarTel[0] ? icCopiarHover : icCopiarNormal);
                ic.paintIcon(this, g2, (w - ic.getIconWidth()) / 2, (h - ic.getIconHeight()) / 2);
                g2.dispose();
            }
        };
        btnCopiarTel.setPreferredSize(new Dimension(24, 24));
        btnCopiarTel.setContentAreaFilled(false);
        btnCopiarTel.setBorderPainted(false);
        btnCopiarTel.setFocusPainted(false);
        btnCopiarTel.setOpaque(false);
        btnCopiarTel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCopiarTel.setToolTipText("Copiar número de telefone");
        btnCopiarTel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { hoverCopiarTel[0] = true; btnCopiarTel.repaint(); }
            @Override
            public void mouseExited(MouseEvent e) { hoverCopiarTel[0] = false; btnCopiarTel.repaint(); }
        });
        btnCopiarTel.addActionListener(e -> {
            try {
                Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
                if (clipboard != null) {
                    clipboard.setContents(new StringSelection(numeroContato), null);
                }
                copiadoTel[0] = true;
                lblStatusCopiado.setVisible(true);
                btnCopiarTel.repaint();
                javax.swing.Timer t = new javax.swing.Timer(1200, ev -> {
                    copiadoTel[0] = false;
                    lblStatusCopiado.setVisible(false);
                    btnCopiarTel.repaint();
                });
                t.setRepeats(false);
                t.start();
            } catch (Exception ignored) {
                txtTelNum.selectAll();
                txtTelNum.copy();
            }
        });

        phoneNumRow.add(txtTelNum);
        phoneNumRow.add(btnCopiarTel);
        phoneNumRow.add(lblStatusCopiado);

        lblTelLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        phoneText.add(lblTelLabel);
        phoneText.add(Box.createVerticalStrut(1));
        phoneText.add(phoneNumRow);
        phoneRow.add(phoneText, BorderLayout.CENTER);

        rightCol.add(lblTitulo);
        rightCol.add(Box.createVerticalStrut(6));
        rightCol.add(lblSubtitulo);
        rightCol.add(Box.createVerticalStrut(14));
        rightCol.add(caixaAlerta);
        rightCol.add(Box.createVerticalStrut(14));
        rightCol.add(phoneRow);

        gbc.gridx = 2;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 0, 0);
        center.add(rightCol, gbc);

        // --- Rodapé com botão OK centralizado e bom respiro acima da borda inferior ---
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(2, 0, 24, 0));

        estilizarBotaoArredondado(
                btnOk,
                "OK",
                criarIconeCheck(20, Color.WHITE),
                new Color(14, 106, 56),
                new Color(10, 84, 44),
                null,
                12,
                196,
                46,
                18f
        );
        footer.add(btnOk);

        content.add(header, BorderLayout.NORTH);
        content.add(center, BorderLayout.CENTER);
        content.add(footer, BorderLayout.SOUTH);
        wrapper.add(content, BorderLayout.CENTER);
        return wrapper;
    }

    // =========================================================================
    // 3. TELA DE ATIVAÇÃO DE TOKEN (ValidarTokenView)
    // =========================================================================

    //2026-12-29 Guilherme: Aplica o design visual da tela de ativação de token preservando todos os componentes e eventos originais
    public static void aplicarEstiloValidarToken(JFrame frame, JTextArea txtAreaToken, JScrollPane scrollPane, JButton btnAtivarLicenca) {
        if (frame == null || txtAreaToken == null || scrollPane == null || btnAtivarLicenca == null) {
            return;
        }
        frame.setTitle("IntegraMIND - Ativação do Sistema");
        frame.setIconImage(criarImagemIconeJanela());
        frame.setResizable(false);

        JPanel root = criarPainelValidarToken(txtAreaToken, scrollPane, btnAtivarLicenca);
        frame.setContentPane(root);
        frame.setSize(920, 600);
        frame.setLocationRelativeTo(null);
        frame.revalidate();
        frame.repaint();
    }

    //2026-12-29 Guilherme: Constrói o painel visual completo da tela de validação de token
    public static JPanel criarPainelValidarToken(final JTextArea txtAreaToken, final JScrollPane scrollPane, final JButton btnAtivarLicenca) {
        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                configurarQualidade(g2);

                int w = getWidth();
                int h = getHeight();

                // Fundo branco principal
                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, w, h);

                // Ondas verdes suaves no canto superior direito (mais discretas e translúcidas)
                Path2D ondaTop1 = new Path2D.Double();
                ondaTop1.moveTo(w * 0.76, 0);
                ondaTop1.curveTo(w * 0.83, h * 0.12, w * 0.91, h * 0.19, w, h * 0.24);
                ondaTop1.lineTo(w, 0);
                ondaTop1.closePath();
                g2.setColor(new Color(236, 247, 238, 195));
                g2.fill(ondaTop1);

                Path2D ondaTop2 = new Path2D.Double();
                ondaTop2.moveTo(w * 0.84, 0);
                ondaTop2.curveTo(w * 0.90, h * 0.08, w * 0.95, h * 0.13, w, h * 0.17);
                ondaTop2.lineTo(w, 0);
                ondaTop2.closePath();
                g2.setPaint(new GradientPaint(w * 0.84f, 0, new Color(188, 230, 194, 130), w, h * 0.17f, new Color(142, 208, 150, 165)));
                g2.fill(ondaTop2);

                // Onda suave inferior esquerda mais alongada avançando para a direita na base
                Path2D ondaBot = new Path2D.Double();
                ondaBot.moveTo(w * 0.20, h);
                ondaBot.curveTo(w * 0.25, h * 0.83, w * 0.36, h * 0.92, w * 0.50, h);
                ondaBot.closePath();
                g2.setColor(new Color(232, 245, 234, 210));
                g2.fill(ondaBot);

                // Faixa curva verde-limão na borda direita da sidebar (mais fina no topo, abrindo suavemente embaixo)
                double sbBase = 216;
                Path2D faixaClara = new Path2D.Double();
                faixaClara.moveTo(0, 0);
                faixaClara.lineTo(sbBase + 16, 0);
                faixaClara.curveTo(sbBase + 32, h * 0.28, sbBase - 12, h * 0.62, sbBase + 42, h);
                faixaClara.lineTo(0, h);
                faixaClara.closePath();
                g2.setPaint(new GradientPaint(0, 0, new Color(62, 180, 74), 0, h, new Color(138, 222, 120)));
                g2.fill(faixaClara);

                // Sidebar principal verde escuro com curva orgânica
                Path2D sidebarShape = new Path2D.Double();
                sidebarShape.moveTo(0, 0);
                sidebarShape.lineTo(sbBase + 3, 0);
                sidebarShape.curveTo(sbBase + 22, h * 0.28, sbBase - 24, h * 0.62, sbBase + 14, h);
                sidebarShape.lineTo(0, h);
                sidebarShape.closePath();
                g2.setPaint(new GradientPaint(0, 0, new Color(6, 68, 30), 0, h, new Color(3, 44, 18)));
                g2.fill(sidebarShape);

                // Folhas botânicas no canto inferior esquerdo (maiores e mais luminosas, clipadas dentro da sidebar)
                Shape oldClip = g2.getClip();
                g2.setClip(sidebarShape);
                desenharFolhasBotanicas(g2, -4, h - 275, 236, 280);
                g2.setClip(oldClip);

                g2.dispose();
            }
        };
        root.setOpaque(true);

        // --- Sidebar esquerda (conteúdo textual/logo) ---
        JPanel sidebar = new JPanel();
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(42, 12, 20, 24));

        JLabel lblLogoBranco = new JLabel(criarIconeCerebro(82, Color.WHITE));
        lblLogoBranco.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblMarcaSidebar = new JLabel("IntegraMIND");
        lblMarcaSidebar.setFont(fonte(Font.BOLD, 26.5f));
        lblMarcaSidebar.setForeground(Color.WHITE);
        lblMarcaSidebar.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel linhaVerdeSidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(56, 178, 77, 40), getWidth() / 2f, 0, new Color(84, 206, 98, 220), true));
                g2.fillRect(0, 0, getWidth(), 2);
                g2.dispose();
            }
        };
        linhaVerdeSidebar.setOpaque(false);
        linhaVerdeSidebar.setMaximumSize(new Dimension(134, 2));
        linhaVerdeSidebar.setPreferredSize(new Dimension(134, 2));
        linhaVerdeSidebar.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTagline = new JLabel("<html><div style='text-align:center;'>Gestão inteligente<br>em saúde</div></html>", SwingConstants.CENTER);
        lblTagline.setFont(fonte(Font.ITALIC, 14.5f));
        lblTagline.setForeground(new Color(206, 236, 214));
        lblTagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(lblLogoBranco);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(lblMarcaSidebar);
        sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(linhaVerdeSidebar);
        sidebar.add(Box.createVerticalStrut(13));
        sidebar.add(lblTagline);
        sidebar.add(Box.createVerticalGlue());

        // --- Painel direito principal ---
        JPanel mainArea = new JPanel(new GridBagLayout());
        mainArea.setOpaque(false);
        mainArea.setBorder(new EmptyBorder(22, 34, 20, 44));

        JPanel formStack = new JPanel();
        formStack.setOpaque(false);
        formStack.setLayout(new BoxLayout(formStack, BoxLayout.Y_AXIS));
        formStack.setPreferredSize(new Dimension(560, 508));

        // Escudo verde com linhas laterais suaves
        JPanel shieldRow = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                configurarQualidade(g2);
                int y = getHeight() / 2;
                int mid = getWidth() / 2;
                g2.setPaint(new GradientPaint(24, y, new Color(34, 165, 71, 0), mid - 46, y, new Color(34, 165, 71, 175)));
                g2.setStroke(new BasicStroke(1.3f));
                g2.drawLine(24, y, mid - 46, y);
                g2.setPaint(new GradientPaint(mid + 46, y, new Color(34, 165, 71, 175), getWidth() - 24, y, new Color(34, 165, 71, 0)));
                g2.drawLine(mid + 46, y, getWidth() - 24, y);
                g2.dispose();
            }
        };
        shieldRow.setOpaque(false);
        shieldRow.setMaximumSize(new Dimension(560, 58));
        shieldRow.setPreferredSize(new Dimension(560, 58));
        JLabel lblEscudoVerde = new JLabel(criarIconeEscudoCheck(48, new Color(34, 165, 71), Color.WHITE), SwingConstants.CENTER);
        shieldRow.add(lblEscudoVerde, BorderLayout.CENTER);
        shieldRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTitulo = new JLabel("Ativação do sistema", SwingConstants.CENTER);
        lblTitulo.setFont(fonte(Font.BOLD, 32f));
        lblTitulo.setForeground(new Color(10, 62, 30));
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubtitulo = new JLabel(
                "<html><div style='text-align:center; line-height:1.35;'>Insira o token de licença fornecido pelo administrador<br>para liberar o acesso ao IntegraMIND.</div></html>",
                SwingConstants.CENTER);
        lblSubtitulo.setFont(fonte(Font.PLAIN, 15f));
        lblSubtitulo.setForeground(new Color(40, 54, 46));
        lblSubtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Label do campo "Token de licença" com ícone de chave
        JPanel labelTokenRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        labelTokenRow.setOpaque(false);
        labelTokenRow.setMaximumSize(new Dimension(560, 26));
        labelTokenRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        labelTokenRow.add(new JLabel(criarIconeChave(18, new Color(18, 122, 62))));
        JLabel lblToken = new JLabel("Token de licença");
        lblToken.setFont(fonte(Font.BOLD, 15f));
        lblToken.setForeground(new Color(16, 36, 24));
        labelTokenRow.add(lblToken);

        // Container arredondado para o txtAreaToken original
        final boolean[] emFoco = {false};
        final JPanel tokenBox = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                configurarQualidade(g2);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Double(1, 1, w - 2, h - 2, 12, 12));
                g2.setColor(emFoco[0] ? new Color(24, 138, 68) : new Color(202, 213, 207));
                g2.setStroke(new BasicStroke(emFoco[0] ? 1.8f : 1.1f));
                g2.draw(new RoundRectangle2D.Double(1, 1, w - 2, h - 2, 12, 12));

                // Pequenas linhas de redimensionamento decorativas no canto inferior direito
                g2.setColor(new Color(156, 170, 164));
                g2.setStroke(new BasicStroke(1.1f));
                g2.drawLine(w - 14, h - 5, w - 5, h - 14);
                g2.drawLine(w - 10, h - 5, w - 5, h - 10);
                g2.dispose();
            }

            @Override
            protected void paintChildren(Graphics g) {
                super.paintChildren(g);
                // Placeholder visual quando vazio (não altera txtAreaToken.getText())
                if (txtAreaToken.getText() == null || txtAreaToken.getText().isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    configurarQualidade(g2);
                    g2.setFont(fonte(Font.PLAIN, 15f));
                    g2.setColor(new Color(122, 136, 130));
                    g2.drawString("Cole seu token de licença aqui...", 16, 30);
                    g2.dispose();
                }
            }
        };
        tokenBox.setOpaque(false);
        tokenBox.setBorder(new EmptyBorder(10, 12, 10, 10));
        tokenBox.setMaximumSize(new Dimension(560, 106));
        tokenBox.setPreferredSize(new Dimension(560, 106));
        tokenBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        //2026-12-29 Guilherme: Reduz rows iniciais para evitar scrollbar ao abrir vazio mantendo quebra de linha
        txtAreaToken.setRows(1);
        txtAreaToken.setColumns(1);
        txtAreaToken.setFont(fonte(Font.PLAIN, 14f));
        txtAreaToken.setForeground(new Color(18, 34, 24));
        txtAreaToken.setCaretColor(new Color(14, 106, 56));
        txtAreaToken.setLineWrap(true);
        txtAreaToken.setWrapStyleWord(true);
        txtAreaToken.setOpaque(false);
        txtAreaToken.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        txtAreaToken.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                emFoco[0] = true;
                tokenBox.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                emFoco[0] = false;
                tokenBox.repaint();
            }
        });
        txtAreaToken.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) { tokenBox.repaint(); }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) { tokenBox.repaint(); }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) { tokenBox.repaint(); }
        });

        scrollPane.setViewportView(txtAreaToken);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        //2026-12-29 Guilherme: Oculta barra horizontal e aplica barra vertical fina e discreta apenas quando necessário
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        estilizarScrollBarDiscreta(scrollPane.getVerticalScrollBar());
        tokenBox.add(scrollPane, BorderLayout.CENTER);

        //2026-12-29 Guilherme: Botão funcional de colar token da área de transferência no canto superior direito
        JPanel rightIconWrap = new JPanel(new BorderLayout());
        rightIconWrap.setOpaque(false);
        rightIconWrap.setBorder(new EmptyBorder(0, 4, 0, 0));
        final Icon iconeColarNormal = criarIconeDocumentosCopia(20, new Color(88, 104, 96));
        final Icon iconeColarHover = criarIconeDocumentosCopia(20, new Color(14, 106, 56));
        final Icon iconeColarOk = criarIconeCheck(18, new Color(21, 128, 61));
        final boolean[] hoverColar = {false};
        final boolean[] coladoRecente = {false};

        final JButton btnColarToken = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                configurarQualidade(g2);
                int w = getWidth();
                int h = getHeight();
                if (hoverColar[0] || coladoRecente[0]) {
                    g2.setColor(new Color(21, 128, 61, 22));
                    g2.fill(new RoundRectangle2D.Double(1, 1, w - 2, h - 2, 8, 8));
                }
                Icon ic = coladoRecente[0] ? iconeColarOk : (hoverColar[0] ? iconeColarHover : iconeColarNormal);
                int ix = (w - ic.getIconWidth()) / 2;
                int iy = (h - ic.getIconHeight()) / 2;
                ic.paintIcon(this, g2, ix, iy);
                g2.dispose();
            }
        };
        btnColarToken.setPreferredSize(new Dimension(30, 30));
        btnColarToken.setContentAreaFilled(false);
        btnColarToken.setBorderPainted(false);
        btnColarToken.setFocusPainted(false);
        btnColarToken.setOpaque(false);
        btnColarToken.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnColarToken.setToolTipText("Colar token da área de transferência");
        btnColarToken.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { hoverColar[0] = true; btnColarToken.repaint(); }
            @Override
            public void mouseExited(MouseEvent e) { hoverColar[0] = false; btnColarToken.repaint(); }
        });
        btnColarToken.addActionListener(e -> {
            try {
                Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
                if (clipboard != null && clipboard.isDataFlavorAvailable(DataFlavor.stringFlavor)) {
                    Object dados = clipboard.getData(DataFlavor.stringFlavor);
                    if (dados instanceof String) {
                        String texto = ((String) dados).trim();
                        if (!texto.isEmpty()) {
                            txtAreaToken.setText(texto);
                            txtAreaToken.setCaretPosition(texto.length());
                            txtAreaToken.requestFocusInWindow();
                            tokenBox.repaint();
                            coladoRecente[0] = true;
                            btnColarToken.repaint();
                            javax.swing.Timer t = new javax.swing.Timer(900, ev -> {
                                coladoRecente[0] = false;
                                btnColarToken.repaint();
                            });
                            t.setRepeats(false);
                            t.start();
                        }
                    }
                }
            } catch (Exception ex) {
                txtAreaToken.requestFocusInWindow();
                txtAreaToken.paste();
                tokenBox.repaint();
            }
        });
        rightIconWrap.add(btnColarToken, BorderLayout.NORTH);
        tokenBox.add(rightIconWrap, BorderLayout.EAST);

        // Linha informativa abaixo da caixa de texto
        JPanel infoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        infoRow.setOpaque(false);
        infoRow.setMaximumSize(new Dimension(560, 24));
        infoRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoRow.add(new JLabel(criarIconeInfo(17, new Color(18, 122, 62))));
        JLabel lblInfo = new JLabel("O token será validado com segurança por assinatura digital.");
        lblInfo.setFont(fonte(Font.PLAIN, 13f));
        lblInfo.setForeground(new Color(72, 90, 80));
        infoRow.add(lblInfo);

        // Botão principal VALIDAR E ATIVAR LICENÇA (reaproveitando btnAtivarLicenca!)
        estilizarBotaoArredondado(
                btnAtivarLicenca,
                "VALIDAR E ATIVAR LICENÇA",
                criarIconeEscudoCheck(22, Color.WHITE, new Color(10, 84, 37)),
                new Color(8, 84, 37),
                new Color(12, 106, 48),
                new Color(62, 192, 82),
                10,
                560,
                52,
                15.5f
        );
        btnAtivarLicenca.setMaximumSize(new Dimension(560, 52));
        btnAtivarLicenca.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Linha de segurança no rodapé com divisores horizontais
        JPanel segurancaRow = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                int y = getHeight() / 2;
                int mid = getWidth() / 2;
                g2.setColor(new Color(216, 224, 219));
                g2.drawLine(18, y, mid - 148, y);
                g2.drawLine(mid + 148, y, getWidth() - 18, y);
                g2.dispose();
            }
        };
        segurancaRow.setOpaque(false);
        segurancaRow.setMaximumSize(new Dimension(560, 26));
        segurancaRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel segCenter = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 3));
        segCenter.setOpaque(false);
        segCenter.add(new JLabel(criarIconeCadeadoPequeno(16, new Color(18, 122, 62))));
        JLabel lblSeg = new JLabel("Sua licença e seus dados são protegidos.");
        lblSeg.setFont(fonte(Font.PLAIN, 12.5f));
        lblSeg.setForeground(new Color(78, 94, 85));
        segCenter.add(lblSeg);
        segurancaRow.add(segCenter, BorderLayout.CENTER);

        // Rodapé institucional
        JLabel lblRodape = new JLabel(
                "<html><span style='color:#0A4E25;'><b>IntegraMIND</b></span> <span style='color:#16803D;'>&bull;</span> <i style='color:#4E6056;'>Gestão inteligente em saúde</i></html>",
                SwingConstants.CENTER);
        lblRodape.setFont(fonte(Font.PLAIN, 13f));
        lblRodape.setAlignmentX(Component.CENTER_ALIGNMENT);

        formStack.add(shieldRow);
        formStack.add(Box.createVerticalStrut(4));
        formStack.add(lblTitulo);
        formStack.add(Box.createVerticalStrut(8));
        formStack.add(lblSubtitulo);
        formStack.add(Box.createVerticalStrut(24));
        formStack.add(labelTokenRow);
        formStack.add(Box.createVerticalStrut(6));
        formStack.add(tokenBox);
        formStack.add(Box.createVerticalStrut(10));
        formStack.add(infoRow);
        formStack.add(Box.createVerticalStrut(18));
        formStack.add(btnAtivarLicenca);
        formStack.add(Box.createVerticalStrut(22));
        formStack.add(segurancaRow);
        formStack.add(Box.createVerticalStrut(14));
        formStack.add(lblRodape);

        mainArea.add(formStack);

        root.add(sidebar, BorderLayout.WEST);
        root.add(mainArea, BorderLayout.CENTER);
        return root;
    }

    // =========================================================================
    // COMPONENTES E UTILITÁRIOS DE JANELA
    // =========================================================================

    //2026-12-29 Guilherme: Estiliza a barra de rolagem vertical sem setas e com thumb fino arredondado
    private static void estilizarScrollBarDiscreta(JScrollBar scrollBar) {
        if (scrollBar == null) {
            return;
        }
        scrollBar.setOpaque(false);
        scrollBar.setPreferredSize(new Dimension(6, 0));
        scrollBar.setUnitIncrement(12);
        scrollBar.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(160, 176, 168, 150);
                this.trackColor = new Color(0, 0, 0, 0);
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return criarBotaoVazioScroll();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return criarBotaoVazioScroll();
            }

            private JButton criarBotaoVazioScroll() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                b.setMinimumSize(new Dimension(0, 0));
                b.setMaximumSize(new Dimension(0, 0));
                b.setBorderPainted(false);
                b.setContentAreaFilled(false);
                return b;
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, java.awt.Rectangle trackBounds) {
                // Trilha transparente
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, java.awt.Rectangle thumbBounds) {
                if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                configurarQualidade(g2);
                g2.setColor(isDragging ? new Color(110, 134, 122, 200) : thumbColor);
                g2.fill(new RoundRectangle2D.Double(thumbBounds.x + 1, thumbBounds.y + 2,
                        Math.max(2, thumbBounds.width - 2), Math.max(8, thumbBounds.height - 4), 6, 6));
                g2.dispose();
            }
        });
    }

    private static void prepararJanelaSemBorda(JFrame frame) {
        if (!frame.isDisplayable()) {
            frame.setUndecorated(true);
            try {
                frame.setBackground(new Color(0, 0, 0, 0));
            } catch (Exception ignored) {
                frame.setBackground(Color.WHITE);
            }
        }
    }

    private static void habilitarArraste(final JFrame frame, JComponent area) {
        final Point[] origem = {null};
        area.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                origem[0] = e.getPoint();
            }
        });
        area.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (origem[0] != null) {
                    Point loc = frame.getLocation();
                    frame.setLocation(loc.x + e.getX() - origem[0].x, loc.y + e.getY() - origem[0].y);
                }
            }
        });
    }

    private static JButton criarBotaoFecharX(final JFrame frame, final Color corNormal) {
        JButton btn = new JButton() {
            private boolean hover = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                    @Override
                    public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                configurarQualidade(g2);
                double cx = getWidth() / 2.0;
                double cy = getHeight() / 2.0;
                if (hover) {
                    g2.setColor(new Color(15, 23, 42, 20));
                    g2.fill(new Ellipse2D.Double(cx - 14, cy - 14, 28, 28));
                }
                g2.setColor(hover ? new Color(30, 41, 59) : corNormal);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                double half = 6.2;
                g2.draw(new Line2D.Double(cx - half, cy - half, cx + half, cy + half));
                g2.draw(new Line2D.Double(cx + half, cy - half, cx - half, cy + half));
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(36, 36));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setToolTipText("Fechar");
        btn.addActionListener(e -> {
            if (frame != null) {
                frame.dispose();
            }
        });
        return btn;
    }

    private static void estilizarBotaoArredondado(
            final JButton botao,
            final String texto,
            final Icon icone,
            final Color corBase,
            final Color corHover,
            final Color corBordaInferior,
            final int radius,
            final int largura,
            final int altura,
            final float tamanhoFonte) {

        botao.setText(texto);
        botao.setIcon(icone);
        botao.setIconTextGap(10);
        botao.setFont(fonte(Font.BOLD, tamanhoFonte));
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setBorderPainted(false);
        botao.setContentAreaFilled(false);
        botao.setOpaque(false);
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botao.setPreferredSize(new Dimension(largura, altura));
        botao.setMinimumSize(new Dimension(largura, altura));
        botao.setMaximumSize(new Dimension(Math.max(largura, 200), altura));

        final boolean[] hover = {false};
        botao.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { hover[0] = true; botao.repaint(); }
            @Override
            public void mouseExited(MouseEvent e) { hover[0] = false; botao.repaint(); }
        });

        botao.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                configurarQualidade(g2);
                int w = c.getWidth();
                int h = c.getHeight();

                if (corBordaInferior != null) {
                    g2.setColor(corBordaInferior);
                    g2.fill(new RoundRectangle2D.Double(0, 2, w, h - 2, radius, radius));
                    g2.setColor(hover[0] ? corHover : corBase);
                    g2.fill(new RoundRectangle2D.Double(0, 0, w, h - 3, radius, radius));
                } else {
                    g2.setColor(hover[0] ? corHover : corBase);
                    g2.fill(new RoundRectangle2D.Double(0, 0, w, h, radius, radius));
                }

                // Desenha ícone + texto perfeitamente centralizados
                FontMetrics fm = g2.getFontMetrics(botao.getFont());
                int textW = fm.stringWidth(botao.getText());
                int iconW = icone != null ? icone.getIconWidth() : 0;
                int iconH = icone != null ? icone.getIconHeight() : 0;
                int gap = icone != null ? botao.getIconTextGap() : 0;
                int totalW = iconW + gap + textW;
                int startX = (w - totalW) / 2;
                int baseY = (h - (corBordaInferior != null ? 2 : 0) + fm.getAscent() - fm.getDescent()) / 2;

                if (icone != null) {
                    int iconY = (h - (corBordaInferior != null ? 2 : 0) - iconH) / 2;
                    icone.paintIcon(c, g2, startX, iconY);
                }
                g2.setFont(botao.getFont());
                g2.setColor(Color.WHITE);
                g2.drawString(botao.getText(), startX + iconW + gap, baseY);

                g2.dispose();
            }
        });
    }

    // =========================================================================
    // DESENHO VETORIAL (ÍCONES E ILUSTRAÇÕES)
    // =========================================================================

    private static Image criarImagemIconeJanela() {
        BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        configurarQualidade(g2);
        criarIconeCerebro(28, new Color(20, 128, 62)).paintIcon(null, g2, 2, 2);
        g2.dispose();
        return img;
    }

    //2026-12-29 Guilherme: Desenha ramo botânico orgânico com todas as folhas conectadas exatamente ao caule curvo
    private static void desenharFolhasBotanicas(Graphics2D g2, int x, int y, int w, int h) {
        // Pontos de controle do caule principal (curva Bézier cúbica suave da base até o nó da folha superior)
        double p0x = x + w * 0.25, p0y = y + h + 6;
        double p1x = x + w * 0.27, p1y = y + h * 0.78;
        double p2x = x + w * 0.34, p2y = y + h * 0.56;
        double p3x = x + w * 0.43, p3y = y + h * 0.42;

        // Calcula pontos exatos sobre o caule B(t) para que nenhuma folha fique solta
        double[] n1 = pontoBezier(p0x, p0y, p1x, p1y, p2x, p2y, p3x, p3y, 0.22); // nó inferior
        double[] n2 = pontoBezier(p0x, p0y, p1x, p1y, p2x, p2y, p3x, p3y, 0.44); // nó médio-baixo
        double[] n3 = pontoBezier(p0x, p0y, p1x, p1y, p2x, p2y, p3x, p3y, 0.68); // nó médio-alto
        double[] n4 = pontoBezier(p0x, p0y, p1x, p1y, p2x, p2y, p3x, p3y, 1.00); // ponta do caule (folha topo)

        // Folha secundária de fundo (mais escura, dá profundidade como no mockup)
        desenharFolhaOrganica(g2, n1[0], n1[1], x + w * 0.01, y + h * 0.56, 36, -0.18,
                new Color(18, 96, 44, 150), new Color(6, 52, 24, 190));
        desenharFolhaOrganica(g2, n1[0], n1[1], x + w * 0.78, y + h * 0.78, 34, 0.22,
                new Color(22, 114, 52, 165), new Color(8, 60, 26, 200));

        // Caule principal desenhado antes das folhas em primeiro plano para emenda limpa
        g2.setPaint(new GradientPaint((float) p0x, (float) p0y, new Color(10, 68, 30, 210),
                (float) p3x, (float) p3y, new Color(34, 146, 66, 220)));
        g2.setStroke(new BasicStroke(3.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D caule = new Path2D.Double();
        caule.moveTo(p0x, p0y);
        caule.curveTo(p1x, p1y, p2x, p2y, p3x, p3y);
        g2.draw(caule);

        // Folha média esquerda (brota exatamente de n3)
        desenharFolhaOrganica(g2, n3[0], n3[1], x + w * 0.06, y + h * 0.24, 34, -0.16,
                new Color(30, 142, 62, 185), new Color(8, 70, 30, 210));

        // Folha grande direita em primeiro plano (brota exatamente de n2, larga e arqueada como no mockup)
        desenharFolhaOrganica(g2, n2[0], n2[1], x + w * 0.94, y + h * 0.44, 46, 0.24,
                new Color(52, 186, 82, 215), new Color(12, 92, 40, 225));

        // Folha principal superior (brota exatamente na ponta n4 do caule, sem o caule atravessar a folha)
        desenharFolhaOrganica(g2, n4[0], n4[1], x + w * 0.74, y + h * 0.06, 44, -0.14,
                new Color(58, 196, 88, 220), new Color(14, 98, 42, 230));
    }

    private static double[] pontoBezier(double x0, double y0, double x1, double y1,
                                        double x2, double y2, double x3, double y3, double t) {
        double u = 1.0 - t;
        double tt = t * t;
        double uu = u * u;
        double uuu = uu * u;
        double ttt = tt * t;
        double px = uuu * x0 + 3 * uu * t * x1 + 3 * u * tt * x2 + ttt * x3;
        double py = uuu * y0 + 3 * uu * t * y1 + 3 * u * tt * y2 + ttt * y3;
        return new double[]{px, py};
    }

    private static void desenharFolhaOrganica(Graphics2D g2, double x0, double y0, double x1, double y1,
                                              double largura, double curvatura, Color corTopo, Color corBase) {
        double dx = x1 - x0;
        double dy = y1 - y0;
        double len = Math.hypot(dx, dy);
        if (len < 1) return;

        // Vetor unitário ao longo da folha e normal perpendicular
        double ux = dx / len;
        double uy = dy / len;
        double nx = -uy;
        double ny = ux;

        // Ponto médio deslocado pela curvatura natural da folha
        double bend = len * curvatura;
        double midX = x0 + dx * 0.48 + nx * bend;
        double midY = y0 + dy * 0.48 + ny * bend;

        // Contorno orgânico assimétrico (mais cheio próximo à base/meio e afinando suavemente até a ponta)
        double c1aX = x0 + dx * 0.24 + nx * (largura * 0.95 + bend * 0.6);
        double c1aY = y0 + dy * 0.24 + ny * (largura * 0.95 + bend * 0.6);
        double c2aX = x0 + dx * 0.72 + nx * (largura * 0.62 + bend * 0.8);
        double c2aY = y0 + dy * 0.72 + ny * (largura * 0.62 + bend * 0.8);

        double c1bX = x0 + dx * 0.72 - nx * (largura * 0.52 - bend * 0.8);
        double c1bY = y0 + dy * 0.72 - ny * (largura * 0.52 - bend * 0.8);
        double c2bX = x0 + dx * 0.24 - nx * (largura * 0.82 - bend * 0.6);
        double c2bY = y0 + dy * 0.24 - ny * (largura * 0.82 - bend * 0.6);

        Path2D folha = new Path2D.Double();
        folha.moveTo(x0, y0);
        folha.curveTo(c1aX, c1aY, c2aX, c2aY, x1, y1);
        folha.curveTo(c1bX, c1bY, c2bX, c2bY, x0, y0);
        folha.closePath();

        g2.setPaint(new GradientPaint((float) x1, (float) y1, corTopo, (float) x0, (float) y0, corBase));
        g2.fill(folha);

        // Nervura central curva acompanhando a curvatura da folha
        Path2D nervura = new Path2D.Double();
        nervura.moveTo(x0, y0);
        nervura.quadTo(midX, midY, x0 + dx * 0.90 + nx * (bend * 0.35), y0 + dy * 0.90 + ny * (bend * 0.35));
        g2.setColor(new Color(145, 232, 160, 75));
        g2.setStroke(new BasicStroke(1.35f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(nervura);
    }

    private static Icon criarIconeCerebro(final int size, final Color cor) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                configurarQualidade(g2);
                g2.translate(x, y);
                double s = size / 64.0;
                g2.scale(s, s);
                g2.setColor(cor);
                g2.setStroke(new BasicStroke(3.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                // Hemisfério esquerdo
                Path2D esq = new Path2D.Double();
                esq.moveTo(30, 12);
                esq.curveTo(20, 8, 12, 16, 13, 25);
                esq.curveTo(6, 28, 7, 42, 15, 45);
                esq.curveTo(14, 54, 24, 58, 30, 52);
                esq.lineTo(30, 12);
                g2.draw(esq);

                // Hemisfério direito
                Path2D dir = new Path2D.Double();
                dir.moveTo(34, 12);
                dir.curveTo(44, 8, 52, 16, 51, 25);
                dir.curveTo(58, 28, 57, 42, 49, 45);
                dir.curveTo(50, 54, 40, 58, 34, 52);
                dir.lineTo(34, 12);
                g2.draw(dir);

                // Circuitos internos + nós
                g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(22, 20, 22, 30));
                g2.draw(new Line2D.Double(22, 30, 16, 36));
                g2.draw(new Line2D.Double(24, 40, 24, 47));
                g2.fill(new Ellipse2D.Double(19.5, 17.5, 5, 5));
                g2.fill(new Ellipse2D.Double(13.5, 34, 5, 5));

                g2.draw(new Line2D.Double(42, 20, 42, 31));
                g2.draw(new Line2D.Double(42, 31, 49, 31));
                g2.draw(new Line2D.Double(40, 41, 45, 46));
                g2.fill(new Ellipse2D.Double(39.5, 17.5, 5, 5));
                g2.fill(new Ellipse2D.Double(47, 28.5, 5, 5));
                g2.fill(new Ellipse2D.Double(43, 44, 5, 5));

                g2.dispose();
            }

            @Override
            public int getIconWidth() { return size; }
            @Override
            public int getIconHeight() { return size; }
        };
    }

    private static Icon criarIconeCalendarioHalo(final int size, final Color halo, final Color cor) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                configurarQualidade(g2);
                g2.translate(x, y);
                g2.setColor(halo);
                g2.fill(new Ellipse2D.Double(0, 0, size, size));

                double s = size / 88.0;
                g2.scale(s, s);

                // Corpo do calendário
                g2.setColor(cor);
                g2.setStroke(new BasicStroke(3.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new RoundRectangle2D.Double(21, 24, 42, 38, 8, 8));
                // Barra superior preenchida
                g2.fill(new RoundRectangle2D.Double(21, 24, 42, 11, 6, 6));
                // Argolas superiores
                g2.draw(new Line2D.Double(32, 18, 32, 26));
                g2.draw(new Line2D.Double(52, 18, 52, 26));
                // Grade de dias
                for (int r = 0; r < 2; r++) {
                    for (int col = 0; col < 3; col++) {
                        if (r == 1 && col == 2) continue;
                        g2.fill(new RoundRectangle2D.Double(28 + col * 10, 41 + r * 9, 5.5, 5.5, 2, 2));
                    }
                }
                // Relógio no canto inferior direito
                g2.setColor(halo);
                g2.fill(new Ellipse2D.Double(46, 44, 24, 24));
                g2.setColor(Color.WHITE);
                g2.fill(new Ellipse2D.Double(48, 46, 20, 20));
                g2.setColor(cor);
                g2.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Ellipse2D.Double(48, 46, 20, 20));
                g2.draw(new Line2D.Double(58, 51, 58, 56));
                g2.draw(new Line2D.Double(58, 56, 62, 58.5));

                g2.dispose();
            }

            @Override
            public int getIconWidth() { return size; }
            @Override
            public int getIconHeight() { return size; }
        };
    }

    private static Icon criarIconeAlertaTrianguloHalo(final int size, final Color halo, final Color cor) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                configurarQualidade(g2);
                g2.translate(x, y);
                g2.setColor(halo);
                g2.fill(new Ellipse2D.Double(0, 0, size, size));

                double s = size / 88.0;
                g2.scale(s, s);

                // Triângulo arredondado
                Path2D tri = new Path2D.Double();
                tri.moveTo(44, 18);
                tri.lineTo(70, 64);
                tri.lineTo(18, 64);
                tri.closePath();

                g2.setColor(cor);
                g2.setStroke(new BasicStroke(8.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(tri);
                g2.fill(tri);

                // Exclamação branca
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(4.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(44, 32, 44, 48));
                g2.fill(new Ellipse2D.Double(41.2, 53.5, 5.6, 5.6));

                g2.dispose();
            }

            @Override
            public int getIconWidth() { return size; }
            @Override
            public int getIconHeight() { return size; }
        };
    }

    private static Icon criarIconeEscudoCadeadoHalo(final int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                configurarQualidade(g2);
                g2.translate(x, y);
                double s = size / 178.0;
                g2.scale(s, s);

                // Halo rosado difuso em camadas suaves
                g2.setColor(new Color(253, 232, 235, 130));
                g2.fill(new Ellipse2D.Double(2, 2, 174, 174));
                g2.setColor(new Color(253, 224, 228, 160));
                g2.fill(new Ellipse2D.Double(10, 10, 158, 158));
                g2.setColor(new Color(254, 240, 242));
                g2.fill(new Ellipse2D.Double(18, 18, 142, 142));

                // Escudo vermelho com ombros suaves e gradiente vibrante
                Path2D shield = new Path2D.Double();
                shield.moveTo(89, 28);
                shield.quadTo(114, 38, 138, 46);
                shield.curveTo(138, 92, 124, 126, 89, 148);
                shield.curveTo(54, 126, 40, 92, 40, 46);
                shield.quadTo(64, 38, 89, 28);
                shield.closePath();

                g2.setPaint(new GradientPaint(89, 28, new Color(242, 24, 34), 89, 148, new Color(148, 8, 14)));
                g2.fill(shield);

                // Cadeado branco no centro do escudo
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(7.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Arc2D.Double(74, 59, 30, 32, 0, 180, Arc2D.OPEN));
                g2.draw(new Line2D.Double(74, 75, 74, 84));
                g2.draw(new Line2D.Double(104, 75, 104, 84));
                g2.fill(new RoundRectangle2D.Double(65, 82, 48, 37, 10, 10));

                // Fechadura vermelha dentro do cadeado
                g2.setColor(new Color(168, 12, 18));
                g2.fill(new Ellipse2D.Double(84, 92, 10, 10));
                g2.fill(new RoundRectangle2D.Double(86.2, 99, 5.6, 12, 2, 2));

                g2.dispose();
            }

            @Override
            public int getIconWidth() { return size; }
            @Override
            public int getIconHeight() { return size; }
        };
    }

    private static Icon criarIconeEscudoCheck(final int size, final Color corEscudo, final Color corCheck) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                configurarQualidade(g2);
                g2.translate(x, y);
                double s = size / 48.0;
                g2.scale(s, s);

                Path2D shield = new Path2D.Double();
                shield.moveTo(24, 3);
                shield.lineTo(42, 10);
                shield.curveTo(42, 26, 36, 38, 24, 45);
                shield.curveTo(12, 38, 6, 26, 6, 10);
                shield.closePath();
                g2.setColor(corEscudo);
                g2.fill(shield);

                g2.setColor(corCheck);
                g2.setStroke(new BasicStroke(4.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D ck = new Path2D.Double();
                ck.moveTo(15, 24);
                ck.lineTo(22, 31);
                ck.lineTo(34, 17);
                g2.draw(ck);

                g2.dispose();
            }

            @Override
            public int getIconWidth() { return size; }
            @Override
            public int getIconHeight() { return size; }
        };
    }

    private static Icon criarIconeCheck(final int size, final Color cor) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                configurarQualidade(g2);
                g2.translate(x, y);
                double s = size / 20.0;
                g2.scale(s, s);
                g2.setColor(cor);
                g2.setStroke(new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D ck = new Path2D.Double();
                ck.moveTo(3, 10.5);
                ck.lineTo(8, 15.5);
                ck.lineTo(17, 5);
                g2.draw(ck);
                g2.dispose();
            }

            @Override
            public int getIconWidth() { return size; }
            @Override
            public int getIconHeight() { return size; }
        };
    }

    private static Icon criarIconeCirculoExclamacao(final int size, final Color cor) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                configurarQualidade(g2);
                g2.translate(x, y);
                double s = size / 32.0;
                g2.scale(s, s);
                g2.setColor(cor);
                g2.fill(new Ellipse2D.Double(1, 1, 30, 30));
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(3.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(16, 8, 16, 18));
                g2.fill(new Ellipse2D.Double(14, 22, 4, 4));
                g2.dispose();
            }

            @Override
            public int getIconWidth() { return size; }
            @Override
            public int getIconHeight() { return size; }
        };
    }

    private static Icon criarIconeTelefone(final int size, final Color cor) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                configurarQualidade(g2);
                g2.translate(x, y);
                double s = size / 28.0;
                g2.scale(s, s);
                g2.setColor(cor);
                Path2D phone = new Path2D.Double();
                phone.moveTo(6, 4);
                phone.lineTo(10, 4);
                phone.lineTo(12, 10);
                phone.lineTo(9.5, 12.5);
                phone.curveTo(11, 15.5, 13.5, 18, 16.5, 19.5);
                phone.lineTo(19, 17);
                phone.lineTo(25, 19);
                phone.lineTo(25, 23);
                phone.curveTo(25, 24.5, 23.5, 25.5, 21.5, 25.5);
                phone.curveTo(12, 25, 4, 17, 3.5, 7.5);
                phone.curveTo(3.5, 5.5, 4.5, 4, 6, 4);
                phone.closePath();
                g2.fill(phone);
                g2.dispose();
            }

            @Override
            public int getIconWidth() { return size; }
            @Override
            public int getIconHeight() { return size; }
        };
    }

    private static Icon criarIconeChave(final int size, final Color cor) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                configurarQualidade(g2);
                g2.translate(x, y);
                double s = size / 24.0;
                g2.scale(s, s);
                g2.setColor(cor);
                g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.fill(new Ellipse2D.Double(10, 2, 11, 11));
                g2.setColor(Color.WHITE);
                g2.fill(new Ellipse2D.Double(14, 5.5, 3.5, 3.5));
                g2.setColor(cor);
                g2.draw(new Line2D.Double(12, 11, 3, 20));
                g2.draw(new Line2D.Double(6, 17, 9, 20));
                g2.draw(new Line2D.Double(9, 14, 11.5, 16.5));
                g2.dispose();
            }

            @Override
            public int getIconWidth() { return size; }
            @Override
            public int getIconHeight() { return size; }
        };
    }

    private static Icon criarIconeDocumentosCopia(final int size, final Color cor) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                configurarQualidade(g2);
                g2.translate(x, y);
                double s = size / 24.0;
                g2.scale(s, s);
                g2.setColor(cor);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new RoundRectangle2D.Double(8, 3, 12, 14, 2.5, 2.5));
                Path2D front = new Path2D.Double();
                front.moveTo(16, 17);
                front.lineTo(16, 20);
                front.lineTo(4, 20);
                front.lineTo(4, 7);
                front.lineTo(8, 7);
                g2.draw(front);
                g2.dispose();
            }

            @Override
            public int getIconWidth() { return size; }
            @Override
            public int getIconHeight() { return size; }
        };
    }

    private static Icon criarIconeInfo(final int size, final Color cor) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                configurarQualidade(g2);
                g2.translate(x, y);
                double s = size / 20.0;
                g2.scale(s, s);
                g2.setColor(cor);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Ellipse2D.Double(1.5, 1.5, 17, 17));
                g2.fill(new Ellipse2D.Double(8.9, 5.2, 2.2, 2.2));
                g2.draw(new Line2D.Double(10, 9.2, 10, 14.5));
                g2.dispose();
            }

            @Override
            public int getIconWidth() { return size; }
            @Override
            public int getIconHeight() { return size; }
        };
    }

    private static Icon criarIconeCadeadoPequeno(final int size, final Color cor) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                configurarQualidade(g2);
                g2.translate(x, y);
                double s = size / 20.0;
                g2.scale(s, s);
                g2.setColor(cor);
                g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Arc2D.Double(6, 2.5, 8, 9, 0, 180, Arc2D.OPEN));
                g2.draw(new RoundRectangle2D.Double(4, 8.5, 12, 9.5, 2.5, 2.5));
                g2.fill(new Ellipse2D.Double(8.8, 11.8, 2.4, 2.4));
                g2.dispose();
            }

            @Override
            public int getIconWidth() { return size; }
            @Override
            public int getIconHeight() { return size; }
        };
    }
}
