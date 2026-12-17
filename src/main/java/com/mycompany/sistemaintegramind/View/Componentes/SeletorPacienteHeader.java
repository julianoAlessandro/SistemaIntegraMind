package com.mycompany.sistemaintegramind.View.Componentes;

import com.mycompany.sistemaintegramind.Model.entidades.Paciente;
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
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import javax.imageio.ImageIO;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

/**
 * Componente visual reutilizável para o canto superior direito do cabeçalho das
 * telas de Ficha do Paciente.
 *
 * <p>
 * <b>Parte visual pronta:</b> exibe o nome do paciente selecionado e, ao
 * clicar, abre sempre a lista suspensa de pacientes (mesmo quando a lista
 * estiver vazia).</p>
 *
 * <p>
 * <b>Como integrar a lógica (carregar lista e recarregar a tela):</b></p>
 * <pre>{@code
 * // 1. Definir a lista de pacientes carregados do banco:
 * seletorPacienteHeader.setListaPacientes(listaDePacientes);
 *
 * // 2. (Opcional) Carregar sob demanda sempre que o usuário clicar para abrir a lista:
 * seletorPacienteHeader.setOnAbrirLista(() -> {
 *     seletorPacienteHeader.setListaPacientes(pacienteJPA.listarPacientes());
 * });
 *
 * // 3. Reagir quando outro paciente for escolhido na lista para recarregar a Ficha do Paciente:
 * seletorPacienteHeader.setOnPacienteSelecionado(novoPaciente -> {
 *     // Recarregar a tela com o novoPaciente
 * });
 * }</pre>
 */
public class SeletorPacienteHeader extends JPanel {

    private static final Color COR_FUNDO_NORMAL = Color.WHITE;
    private static final Color COR_FUNDO_HOVER = new Color(244, 250, 246);
    private static final Color COR_BORDA_NORMAL = new Color(203, 213, 225);
    private static final Color COR_BORDA_HOVER = new Color(21, 128, 61);
    private static final Color COR_CIRCULO_AVATAR = new Color(214, 237, 226);
    private static final Color COR_VERDE_ESCURO = new Color(13, 82, 65);
    private static final Color COR_SUBTITULO = new Color(100, 116, 139);
    private static final Color COR_ITEM_HOVER = new Color(236, 253, 245);

    private Paciente pacienteSelecionado;
    private final DefaultListModel<Paciente> modeloPacientes = new DefaultListModel<>();
    private final JList<Paciente> listaPacientes = new JList<>(modeloPacientes);
    private final JPopupMenu popupLista = new JPopupMenu();
    private final JScrollPane scrollLista;
    private final JLabel lblEstadoVazio;

    //2026-12-08 Guilherme: Referência da imagem do paciente e painel do avatar para exibição circular no header
    private BufferedImage imagemPaciente;
    private final JPanel pnlAvatar;
    private final JLabel lblNomePaciente;
    private final JPanel pnlSeta;

    private boolean mouseSobre = false;
    private boolean popupAberto = false;
    private int indiceHover = -1;

    // Pontos de extensão para integração da lógica de negócio
    private Consumer<Paciente> onPacienteSelecionado;
    private Runnable onAbrirLista;

    public SeletorPacienteHeader() {
        setOpaque(false);
        setLayout(new BorderLayout(12, 0));
        setBorder(new EmptyBorder(8, 12, 8, 14));
        setPreferredSize(new Dimension(315, 62));
        setMinimumSize(new Dimension(240, 62));
        setMaximumSize(new Dimension(380, 62));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setToolTipText("Clique para selecionar outro paciente");

        //2026-12-08 Guilherme: Avatar circular à esquerda (exibe a foto do paciente se houver, ou ícone padrão)
        pnlAvatar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                int d = Math.min(getWidth(), getHeight());
                int x = (getWidth() - d) / 2;
                int y = (getHeight() - d) / 2;
                if (imagemPaciente != null) {
                    java.awt.Shape clipAnterior = g2.getClip();
                    g2.setClip(new Ellipse2D.Double(x, y, d, d));
                    int imgW = imagemPaciente.getWidth();
                    int imgH = imagemPaciente.getHeight();
                    double escala = Math.max((double) d / imgW, (double) d / imgH);
                    int drawW = (int) Math.round(imgW * escala);
                    int drawH = (int) Math.round(imgH * escala);
                    int drawX = x + (d - drawW) / 2;
                    int drawY = y + (d - drawH) / 2;
                    g2.drawImage(imagemPaciente, drawX, drawY, drawW, drawH, null);
                    g2.setClip(clipAnterior);
                    g2.setColor(COR_BORDA_HOVER);
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawOval(x + 1, y + 1, d - 2, d - 2);
                } else {
                    g2.setColor(COR_CIRCULO_AVATAR);
                    g2.fillOval(x, y, d, d);
                    g2.setColor(COR_VERDE_ESCURO);
                    g2.setStroke(new BasicStroke(2.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    g2.drawOval(cx - 5, cy - 9, 10, 10);
                    g2.drawArc(cx - 10, cy + 2, 20, 12, 0, 180);
                }
                g2.dispose();
            }
        };
        pnlAvatar.setOpaque(false);
        pnlAvatar.setPreferredSize(new Dimension(44, 44));

        // Nome do paciente centralizado verticalmente com o avatar (sem legenda)
        JPanel pnlTextos = new JPanel(new BorderLayout());
        pnlTextos.setOpaque(false);

        lblNomePaciente = new JLabel("Selecionar paciente");
        lblNomePaciente.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblNomePaciente.setForeground(COR_VERDE_ESCURO);
        lblNomePaciente.setVerticalAlignment(javax.swing.SwingConstants.CENTER);

        pnlTextos.add(lblNomePaciente, BorderLayout.CENTER);

        // Seta suspensa à direita
        pnlSeta = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COR_VERDE_ESCURO);
                g2.setStroke(new BasicStroke(2.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                if (popupAberto) {
                    g2.drawLine(cx - 5, cy + 3, cx, cy - 3);
                    g2.drawLine(cx, cy - 3, cx + 5, cy + 3);
                } else {
                    g2.drawLine(cx - 5, cy - 3, cx, cy + 3);
                    g2.drawLine(cx, cy + 3, cx + 5, cy - 3);
                }
                g2.dispose();
            }
        };
        pnlSeta.setOpaque(false);
        pnlSeta.setPreferredSize(new Dimension(20, 44));

        add(pnlAvatar, BorderLayout.WEST);
        add(pnlTextos, BorderLayout.CENTER);
        add(pnlSeta, BorderLayout.EAST);

        // Configuração da lista suspensa (JPopupMenu)
        listaPacientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaPacientes.setBackground(Color.WHITE);
        listaPacientes.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        listaPacientes.setFixedCellHeight(40);
        listaPacientes.setCursor(new Cursor(Cursor.HAND_CURSOR));
        listaPacientes.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                String texto = "";
                if (value instanceof Paciente) {
                    Paciente p = (Paciente) value;
                    texto = (p.getNome() != null && !p.getNome().isBlank()) ? p.getNome() : ("Paciente #" + p.getId());
                } else if (value != null) {
                    texto = value.toString();
                }
                lbl.setText(texto);
                lbl.setBorder(new EmptyBorder(6, 14, 6, 14));
                lbl.setFont(new Font("Segoe UI", isSelected ? Font.BOLD : Font.PLAIN, 15));
                if (isSelected) {
                    lbl.setBackground(COR_CIRCULO_AVATAR);
                    lbl.setForeground(COR_VERDE_ESCURO);
                } else if (index == indiceHover) {
                    lbl.setBackground(COR_ITEM_HOVER);
                    lbl.setForeground(new Color(15, 23, 42));
                } else {
                    lbl.setBackground(Color.WHITE);
                    lbl.setForeground(new Color(30, 41, 59));
                }
                return lbl;
            }
        });

        listaPacientes.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int idx = listaPacientes.locationToIndex(e.getPoint());
                if (idx != indiceHover) {
                    indiceHover = idx;
                    listaPacientes.repaint();
                }
            }
        });

        listaPacientes.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                indiceHover = -1;
                listaPacientes.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                System.out.println("CLIQUE CAPTURADO NA LISTA!");
                if (SwingUtilities.isLeftMouseButton(e)) {
                    int idx = listaPacientes.locationToIndex(e.getPoint());
                    System.out.println("Índice selecionado: " + idx);

                    if (idx >= 0 && idx < modeloPacientes.size()) {
                        Paciente escolhido = modeloPacientes.getElementAt(idx);
                        System.out.println("Paciente escolhido: " + escolhido.getNome());
                        selecionarPacienteDaLista(escolhido);
                    }
                }
            }
        });

        scrollLista = new JScrollPane(listaPacientes);
        scrollLista.setBorder(BorderFactory.createEmptyBorder());
        scrollLista.getViewport().setBackground(Color.WHITE);
        ComponenteUtil.formatarScrollInvisivel(scrollLista);

        lblEstadoVazio = new JLabel("Nenhum paciente na lista");
        lblEstadoVazio.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        lblEstadoVazio.setForeground(COR_SUBTITULO);
        lblEstadoVazio.setBorder(new EmptyBorder(14, 14, 14, 14));
        lblEstadoVazio.setHorizontalAlignment(JLabel.CENTER);

        popupLista.setBackground(Color.WHITE);
        popupLista.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COR_BORDA_NORMAL, 1, true),
                new EmptyBorder(4, 0, 4, 0)
        ));
        popupLista.addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
                popupAberto = true;
                repaint();
            }

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                popupAberto = false;
                indiceHover = -1;
                repaint();
            }

            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
                popupAberto = false;
                indiceHover = -1;
                repaint();
            }
        });

        // Interações de hover e clique no botão do cabeçalho
        MouseAdapter interacaoBotao = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                mouseSobre = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                mouseSobre = false;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    abrirListaPacientes();
                }
            }
        };
        addMouseListener(interacaoBotao);
        pnlAvatar.addMouseListener(interacaoBotao);
        pnlTextos.addMouseListener(interacaoBotao);
        lblNomePaciente.addMouseListener(interacaoBotao);
        pnlSeta.addMouseListener(interacaoBotao);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g2.setColor((mouseSobre || popupAberto) ? COR_FUNDO_HOVER : COR_FUNDO_NORMAL);
        g2.fillRoundRect(0, 0, w - 1, h - 1, 16, 16);
        g2.setColor((mouseSobre || popupAberto) ? COR_BORDA_HOVER : COR_BORDA_NORMAL);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);
        g2.dispose();
    }

    /**
     * Abre a lista suspensa de pacientes logo abaixo do componente, mesmo que a
     * lista esteja vazia.
     */
    public void abrirListaPacientes() {
        if (onAbrirLista != null) {
            onAbrirLista.run();
        }

        popupLista.removeAll();
        int larguraPopup = Math.max(getWidth(), 300);

        if (modeloPacientes.isEmpty()) {
            lblEstadoVazio.setPreferredSize(new Dimension(larguraPopup, 56));
            popupLista.add(lblEstadoVazio);
        } else {
            int linhasVisiveis = Math.min(modeloPacientes.size(), 7);
            int altura = (linhasVisiveis * 40) + 8;
            scrollLista.setPreferredSize(new Dimension(larguraPopup, altura));
            popupLista.add(scrollLista);
        }

        popupLista.pack();
        popupLista.show(this, 0, getHeight() + 4);
    }

    private void selecionarPacienteDaLista(Paciente escolhido) {
        System.out.println("ENTROU EM selecionarPacienteDaLista!");
        popupLista.setVisible(false);
        if (escolhido == null) {
            return;
        }
        setPacienteSelecionado(escolhido);
        System.out.println("Callback registrado? " + (onPacienteSelecionado != null));
        if (onPacienteSelecionado != null) {
            System.out.println("EXECUTANDO CALLBACK!");
            onPacienteSelecionado.accept(escolhido);
        } else {

            System.out.println("CALLBACK NÃO REGISTRADO!");

        }
    }

    // =========================================================================
    // API PÚBLICA PARA INTEGRAÇÃO DA LÓGICA (CARREGAR LISTA E RECARREGAR TELA)
    // =========================================================================
    /**
     * Define o paciente atualmente exibido no componente.
     */
    public void setPacienteSelecionado(Paciente paciente) {
        this.pacienteSelecionado = paciente;
        if (paciente != null && paciente.getNome() != null && !paciente.getNome().isBlank()) {
            lblNomePaciente.setText(paciente.getNome());
        } else {
            lblNomePaciente.setText("Selecionar paciente");
        }
        //2026-12-08 Guilherme: Atualiza automaticamente o avatar do header caso o paciente tenha fotoPerfil salva
        if (paciente != null && paciente.getFotoPerfil() != null && paciente.getFotoPerfil().length > 0) {
            setImagemPaciente(paciente.getFotoPerfil());
        } else {
            limparImagemPaciente();
        }
    }

    //2026-12-08 Guilherme: Define a foto do paciente no avatar circular a partir de um array de bytes (ex: banco de dados)
    public void setImagemPaciente(byte[] bytesImagem) {
        if (bytesImagem == null || bytesImagem.length == 0) {
            limparImagemPaciente();
            return;
        }
        try {
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(bytesImagem));
            this.imagemPaciente = img;
            pnlAvatar.repaint();
        } catch (Exception e) {
            System.err.println("Aviso ao carregar imagem do paciente no header: " + e.getMessage());
            limparImagemPaciente();
        }
    }

    //2026-12-08 Guilherme: Define a foto do paciente no avatar circular a partir de um objeto Image
    public void setImagemPaciente(Image imagem) {
        if (imagem == null) {
            limparImagemPaciente();
            return;
        }
        if (imagem instanceof BufferedImage) {
            this.imagemPaciente = (BufferedImage) imagem;
        } else {
            int w = imagem.getWidth(null);
            int h = imagem.getHeight(null);
            if (w > 0 && h > 0) {
                BufferedImage buf = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2 = buf.createGraphics();
                g2.drawImage(imagem, 0, 0, null);
                g2.dispose();
                this.imagemPaciente = buf;
            } else {
                this.imagemPaciente = null;
            }
        }
        pnlAvatar.repaint();
    }

    //2026-12-08 Guilherme: Remove a foto atual do avatar voltando para o ícone padrão
    public void limparImagemPaciente() {
        this.imagemPaciente = null;
        pnlAvatar.repaint();
    }

    //2026-12-08 Guilherme: Retorna a imagem atualmente exibida no avatar (ou null se estiver no ícone padrão)
    public BufferedImage getImagemPaciente() {
        return imagemPaciente;
    }

    /**
     * Define manualmente apenas o texto do nome exibido (útil no GUI Designer).
     */
    public void setNomePacienteSelecionado(String nome) {
        lblNomePaciente.setText((nome != null && !nome.isBlank()) ? nome : "Selecionar paciente");
    }

    public String getNomePacienteSelecionado() {
        return lblNomePaciente.getText();
    }

    public Paciente getPacienteSelecionado() {
        return pacienteSelecionado;
    }

    /**
     * Preenche a lista suspensa com os pacientes que poderão ser escolhidos.
     */
    public void setListaPacientes(List<Paciente> pacientes) {
        modeloPacientes.clear();
        if (pacientes != null) {
            for (Paciente p : pacientes) {
                if (p != null) {
                    modeloPacientes.addElement(p);
                }
            }
        }
    }

    /**
     * Retorna uma cópia da lista de pacientes atualmente carregada no
     * componente.
     */
    public List<Paciente> getListaPacientes() {
        List<Paciente> lista = new ArrayList<>();
        for (int i = 0; i < modeloPacientes.size(); i++) {
            lista.add(modeloPacientes.getElementAt(i));
        }
        return lista;
    }

    /**
     * Registra o callback executado quando o usuário selecionar um paciente na
     * lista. Use este método para recarregar a Ficha do Paciente com o novo
     * paciente selecionado.
     */
    public void setOnPacienteSelecionado(Consumer<Paciente> onPacienteSelecionado) {
        this.onPacienteSelecionado = onPacienteSelecionado;
    }

    /**
     * Registra um callback opcional executado imediatamente antes de a lista
     * suspensa abrir (útil para carregar os pacientes do banco sob demanda).
     */
    public void setOnAbrirLista(Runnable onAbrirLista) {
        this.onAbrirLista = onAbrirLista;
    }

    /**
     * Retorna o JList interno caso seja necessário personalizar ou adicionar
     * listeners extras.
     */
    public JList<Paciente> getListaPacientesComponente() {
        return listaPacientes;
    }

    /**
     * Retorna o JPopupMenu interno caso seja necessário personalizar ou
     * controlar o popup.
     */
    public JPopupMenu getPopupListaPacientes() {
        return popupLista;
    }
}
