package com.mycompany.sistemaintegramind.View.Componentes;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * Componente visual reutilizável (editável no NetBeans GUI Designer) para
 * exibição e seleção da imagem de perfil do paciente no Cadastro de Pacientes.
 *
 * <p><b>Apenas parte visual:</b> não executa persistência nem abre JFileChooser
 * automaticamente, deixando os pontos de integração prontos para a implementação:</p>
 * <pre>{@code
 * // 1. Capturar o clique no botão "Selecionar Imagem" (ou no avatar):
 * fotoPerfilPacientePicker.getBtnSelecionarImagem().addActionListener(e -> {
 *     // Abrir JFileChooser e carregar a imagem escolhida:
 *     fotoPerfilPacientePicker.setImagemPerfil(arquivoEscolhido);
 * });
 *
 * // 2. Carregar imagem já salva (File, byte[] ou Image):
 * fotoPerfilPacientePicker.setImagemPerfil(bytesDaFoto);
 *
 * // 3. Limpar a foto ao resetar o formulário:
 * fotoPerfilPacientePicker.limparImagem();
 * }</pre>
 */
public class FotoPerfilPacientePicker extends JPanel {

    private static final Color COR_AVATAR_FUNDO = new Color(224, 228, 232);
    private static final Color COR_AVATAR_BORDA = new Color(203, 213, 225);
    private static final Color COR_SILHUETA = new Color(138, 146, 154);
    private static final Color COR_VERDE = new Color(22, 163, 74);
    private static final Color COR_VERDE_ESCURO = new Color(21, 128, 61);
    private static final Color COR_HOVER_BOTAO = new Color(240, 253, 244);
    private static final Color COR_HINT = new Color(100, 116, 139);

    private BufferedImage imagemPerfil;
    private File arquivoImagemSelecionado;
    private Runnable onSelecionarImagem;

    private final JPanel pnlAvatar;
    private final JButton btnSelecionarImagem;
    private final JLabel lblFormatosHint;

    public FotoPerfilPacientePicker() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(4, 6, 4, 6));
        setPreferredSize(new Dimension(176, 168));
        setMinimumSize(new Dimension(168, 160));

        // 1. Avatar circular com silhueta padrão (ou imagem carregada) + badge verde de câmera
        pnlAvatar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

                int d = 88;
                int x = (getWidth() - d) / 2;
                int y = 2;

                Ellipse2D.Float circulo = new Ellipse2D.Float(x, y, d, d);
                g2.setColor(COR_AVATAR_FUNDO);
                g2.fill(circulo);

                Graphics2D gClip = (Graphics2D) g2.create();
                gClip.clip(circulo);
                if (imagemPerfil != null) {
                    // Recorte central proporcional (cover)
                    int iw = imagemPerfil.getWidth();
                    int ih = imagemPerfil.getHeight();
                    double escala = Math.max((double) d / iw, (double) d / ih);
                    int nw = (int) Math.round(iw * escala);
                    int nh = (int) Math.round(ih * escala);
                    int ix = x + (d - nw) / 2;
                    int iy = y + (d - nh) / 2;
                    gClip.drawImage(imagemPerfil, ix, iy, nw, nh, null);
                } else {
                    // Silhueta padrão de perfil
                    gClip.setColor(COR_SILHUETA);
                    int cx = x + d / 2;
                    gClip.fillOval(cx - 15, y + 18, 30, 30);
                    gClip.fillOval(cx - 30, y + 52, 60, 44);
                }
                gClip.dispose();

                g2.setColor(COR_AVATAR_BORDA);
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(circulo);

                // Badge circular verde com ícone de câmera no canto inferior direito
                int bd = 26;
                int bx = x + d - bd + 2;
                int by = y + d - bd + 2;
                g2.setColor(Color.WHITE);
                g2.fillOval(bx - 2, by - 2, bd + 4, bd + 4);
                g2.setColor(COR_VERDE);
                g2.fillOval(bx, by, bd, bd);

                // Ícone de câmera branco centralizado no badge
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int camX = bx + 6;
                int camY = by + 9;
                g2.fillRoundRect(camX, camY, 14, 10, 3, 3);
                g2.fillRoundRect(camX + 4, camY - 2, 6, 3, 2, 2);
                g2.setColor(COR_VERDE);
                g2.fillOval(camX + 4, camY + 2, 6, 6);
                g2.setColor(Color.WHITE);
                g2.fillOval(camX + 5, camY + 3, 4, 4);

                g2.dispose();
            }
        };
        pnlAvatar.setOpaque(false);
        pnlAvatar.setPreferredSize(new Dimension(110, 96));
        pnlAvatar.setMaximumSize(new Dimension(120, 96));
        pnlAvatar.setAlignmentX(Component.CENTER_ALIGNMENT);
        pnlAvatar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        pnlAvatar.setToolTipText("Clique para selecionar a imagem do paciente");

        // 2. Botão "Selecionar Imagem" com ícone de nuvem + seta verde
        btnSelecionarImagem = new JButton("Selecionar Imagem");
        btnSelecionarImagem.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSelecionarImagem.setForeground(COR_VERDE_ESCURO);
        btnSelecionarImagem.setIcon(criarIconeNuvemUploadVerde(18, 15));
        btnSelecionarImagem.setIconTextGap(6);
        btnSelecionarImagem.setFocusPainted(false);
        btnSelecionarImagem.setContentAreaFilled(false);
        btnSelecionarImagem.setBorderPainted(false);
        btnSelecionarImagem.setOpaque(false);
        btnSelecionarImagem.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSelecionarImagem.setBorder(new EmptyBorder(6, 12, 6, 12));
        btnSelecionarImagem.setPreferredSize(new Dimension(158, 32));
        btnSelecionarImagem.setMaximumSize(new Dimension(164, 32));
        btnSelecionarImagem.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnSelecionarImagem.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(btnSelecionarImagem.getModel().isRollover() ? COR_HOVER_BOTAO : Color.WHITE);
                g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 14, 14);
                g2.setColor(COR_VERDE);
                g2.setStroke(new BasicStroke(1.3f));
                g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 14, 14);
                g2.dispose();
                super.paint(g, c);
            }
        });

        btnSelecionarImagem.addActionListener(e -> {
            if (onSelecionarImagem != null) {
                onSelecionarImagem.run();
            }
        });

        pnlAvatar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    btnSelecionarImagem.doClick();
                }
            }
        });

        // 3. Texto auxiliar abaixo do botão
        lblFormatosHint = new JLabel("<html><div style='text-align:center;'>Formatos: JPG, PNG<br>(Máx. 2MB)</div></html>");
        lblFormatosHint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblFormatosHint.setForeground(COR_HINT);
        lblFormatosHint.setHorizontalAlignment(SwingConstants.CENTER);
        lblFormatosHint.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(pnlAvatar);
        add(Box.createVerticalStrut(6));
        add(btnSelecionarImagem);
        add(Box.createVerticalStrut(4));
        add(lblFormatosHint);
    }

    // =========================================================================
    // API PÚBLICA PARA CARREGAR E MANIPULAR A IMAGEM DE PERFIL DO PACIENTE
    // =========================================================================

    /**
     * Retorna o botão "Selecionar Imagem" para adicionar ActionListener diretamente.
     */
    public JButton getBtnSelecionarImagem() {
        return btnSelecionarImagem;
    }

    /**
     * Registra um callback opcional acionado ao clicar no botão ou no avatar.
     */
    public void setOnSelecionarImagem(Runnable onSelecionarImagem) {
        this.onSelecionarImagem = onSelecionarImagem;
    }

    /**
     * Carrega e exibe a imagem de perfil a partir de um arquivo (JPG, PNG, etc.).
     */
    public void setImagemPerfil(File arquivo) throws IOException {
        if (arquivo == null || !arquivo.isFile()) {
            limparImagem();
            return;
        }
        BufferedImage img = ImageIO.read(arquivo);
        this.arquivoImagemSelecionado = arquivo;
        this.imagemPerfil = img;
        pnlAvatar.repaint();
    }

    /**
     * Carrega e exibe a imagem de perfil a partir de um array de bytes (ex.: BLOB do banco).
     */
    public void setImagemPerfil(byte[] bytesImagem) throws IOException {
        if (bytesImagem == null || bytesImagem.length == 0) {
            limparImagem();
            return;
        }
        try (ByteArrayInputStream bais = new ByteArrayInputStream(bytesImagem)) {
            this.imagemPerfil = ImageIO.read(bais);
        }
        this.arquivoImagemSelecionado = null;
        pnlAvatar.repaint();
    }

    /**
     * Exibe a imagem de perfil a partir de um objeto Image.
     */
    public void setImagemPerfil(Image imagem) {
        if (imagem == null) {
            limparImagem();
            return;
        }
        if (imagem instanceof BufferedImage) {
            this.imagemPerfil = (BufferedImage) imagem;
        } else {
            int w = Math.max(1, imagem.getWidth(null));
            int h = Math.max(1, imagem.getHeight(null));
            BufferedImage buf = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = buf.createGraphics();
            g2.drawImage(imagem, 0, 0, null);
            g2.dispose();
            this.imagemPerfil = buf;
        }
        pnlAvatar.repaint();
    }

    /**
     * Remove a imagem atual e restaura a silhueta padrão.
     */
    public void limparImagem() {
        this.imagemPerfil = null;
        this.arquivoImagemSelecionado = null;
        pnlAvatar.repaint();
    }

    public BufferedImage getImagemPerfil() {
        return imagemPerfil;
    }

    public File getArquivoImagemSelecionado() {
        return arquivoImagemSelecionado;
    }

    public boolean hasImagemPerfil() {
        return imagemPerfil != null;
    }

    private static Icon criarIconeNuvemUploadVerde(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(COR_VERDE);
        g2.fillOval(2, 6, 7, 7);
        g2.fillOval(6, 2, 8, 8);
        g2.fillOval(10, 6, 7, 7);
        g2.fillRect(5, 8, 9, 5);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int cx = w / 2;
        g2.drawLine(cx, 12, cx, 6);
        g2.drawLine(cx - 2, 8, cx, 6);
        g2.drawLine(cx + 2, 8, cx, 6);
        g2.dispose();
        return new ImageIcon(img);
    }
}
