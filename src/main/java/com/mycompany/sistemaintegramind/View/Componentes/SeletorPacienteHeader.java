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
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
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
    //2026-12-30 Guilherme: Fontes, cores e bordas cacheadas para evitar alocações a cada hover na lista de pacientes
    private static final Color COR_TEXTO_NORMAL = new Color(30, 41, 59);
    private static final Color COR_TEXTO_HOVER = new Color(15, 23, 42);
    private static final Font FONTE_ITEM_NORMAL = new Font("Segoe UI", Font.PLAIN, 15);
    private static final Font FONTE_ITEM_SELECIONADO = new Font("Segoe UI", Font.BOLD, 15);
    private static final EmptyBorder BORDA_ITEM = new EmptyBorder(6, 14, 6, 14);
    private static final long DEBOUNCE_REABRIR_POPUP_MS = 180L;

    private Paciente pacienteSelecionado;
    private final DefaultListModel<Paciente> modeloPacientes = new DefaultListModel<>();
    private final JList<Paciente> listaPacientes = new JList<>(modeloPacientes);
    private final JPopupMenu popupLista = new JPopupMenu();
    private final JScrollPane scrollLista;
    private final JLabel lblEstadoVazio;

    //2026-12-30 Guilherme: Cache estático da última foto decodificada e pré-escalada para evitar ImageIO.read repetido nas 5 abas
    private static final int TAMANHO_AVATAR_CACHE = 96;
    private static final Object LOCK_CACHE_FOTO = new Object();
    private static byte[] ultimoBytesCacheGlobal;
    private static int ultimoHashCacheGlobal;
    private static BufferedImage ultimaImagemCacheGlobal;

    //2026-12-08 Guilherme: Referência da imagem do paciente e painel do avatar para exibição circular no header
    private BufferedImage imagemPaciente;
    private byte[] bytesImagemAtual;
    private final JPanel pnlAvatar;
    private final JLabel lblNomePaciente;
    private final JPanel pnlSeta;

    private boolean mouseSobre = false;
    private boolean popupAberto = false;
    private int indiceHover = -1;
    //2026-12-30 Guilherme: Evita reabertura acidental ao clicar no cabeçalho para fechar o popup e garante clique único confiável
    private long ultimoFechamentoPopupMs = 0L;
    private int indicePressionado = -1;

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
                lbl.setBorder(BORDA_ITEM);
                lbl.setFont(isSelected ? FONTE_ITEM_SELECIONADO : FONTE_ITEM_NORMAL);
                if (isSelected) {
                    lbl.setBackground(COR_CIRCULO_AVATAR);
                    lbl.setForeground(COR_VERDE_ESCURO);
                } else if (index == indiceHover) {
                    lbl.setBackground(COR_ITEM_HOVER);
                    lbl.setForeground(COR_TEXTO_HOVER);
                } else {
                    lbl.setBackground(Color.WHITE);
                    lbl.setForeground(COR_TEXTO_NORMAL);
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
            public void mousePressed(MouseEvent e) {
                //2026-12-30 Guilherme: Registra o item pressionado para garantir seleção no primeiro clique mesmo com leve movimento do mouse
                if (SwingUtilities.isLeftMouseButton(e)) {
                    int idx = obterIndiceValidoNoPonto(e.getPoint());
                    indicePressionado = idx;
                    if (idx >= 0) {
                        listaPacientes.setSelectedIndex(idx);
                    }
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                //2026-12-30 Guilherme: Dispara seleção no mouseReleased em vez de mouseClicked (que falhava ao mover 1px)
                if (SwingUtilities.isLeftMouseButton(e)) {
                    int idx = obterIndiceValidoNoPonto(e.getPoint());
                    if (idx < 0 && indicePressionado >= 0 && indicePressionado < modeloPacientes.size()) {
                        idx = indicePressionado;
                    }
                    indicePressionado = -1;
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
                indicePressionado = -1;
                ultimoFechamentoPopupMs = System.currentTimeMillis();
                repaint();
            }

            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
                popupAberto = false;
                indiceHover = -1;
                indicePressionado = -1;
                ultimoFechamentoPopupMs = System.currentTimeMillis();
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
            public void mousePressed(MouseEvent e) {
                //2026-12-30 Guilherme: Abre no mousePressed (sem exigir mouse imóvel) e evita reabrir se acabou de fechar no mesmo clique
                if (SwingUtilities.isLeftMouseButton(e)) {
                    if (popupAberto || popupLista.isVisible()) {
                        popupLista.setVisible(false);
                        return;
                    }
                    if (System.currentTimeMillis() - ultimoFechamentoPopupMs < DEBOUNCE_REABRIR_POPUP_MS) {
                        return;
                    }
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
    //2026-12-30 Guilherme: Retorna o índice da célula somente se o clique estiver dentro dos limites reais da linha
    private int obterIndiceValidoNoPonto(java.awt.Point ponto) {
        int idx = listaPacientes.locationToIndex(ponto);
        if (idx < 0 || idx >= modeloPacientes.size()) {
            return -1;
        }
        Rectangle bounds = listaPacientes.getCellBounds(idx, idx);
        return (bounds != null && bounds.contains(ponto)) ? idx : -1;
    }

    //2026-12-30 Guilherme: Sincroniza o destaque visual da lista com o paciente atualmente ativo
    private void destacarPacienteAtualNaLista() {
        if (pacienteSelecionado == null || modeloPacientes.isEmpty()) {
            listaPacientes.clearSelection();
            return;
        }
        Long idAtual = pacienteSelecionado.getId();
        for (int i = 0; i < modeloPacientes.size(); i++) {
            Paciente item = modeloPacientes.getElementAt(i);
            if (item != null && ((idAtual != null && idAtual.equals(item.getId())) || item == pacienteSelecionado)) {
                listaPacientes.setSelectedIndex(i);
                listaPacientes.ensureIndexIsVisible(i);
                return;
            }
        }
        listaPacientes.clearSelection();
    }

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
            destacarPacienteAtualNaLista();
            int linhasVisiveis = Math.min(modeloPacientes.size(), 7);
            int altura = (linhasVisiveis * 40) + 8;
            scrollLista.setPreferredSize(new Dimension(larguraPopup, altura));
            popupLista.add(scrollLista);
        }

        popupLista.pack();
        popupLista.show(this, 0, getHeight() + 4);
    }

    private void selecionarPacienteDaLista(Paciente escolhido) {
        popupLista.setVisible(false);
        if (escolhido == null) {
            return;
        }
        //2026-12-30 Guilherme: Evita recarregar toda a ficha se o usuário clicou no paciente que já está aberto
        if (pacienteSelecionado != null
                && ((pacienteSelecionado.getId() != null && pacienteSelecionado.getId().equals(escolhido.getId()))
                || pacienteSelecionado == escolhido)) {
            return;
        }
        setPacienteSelecionado(escolhido);
        if (onPacienteSelecionado != null) {
            //2026-12-30 Guilherme: Executa a troca no próximo ciclo da EDT para o popup fechar e repintar antes do carregamento
            final Consumer<Paciente> callback = onPacienteSelecionado;
            SwingUtilities.invokeLater(() -> callback.accept(escolhido));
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
            this.bytesImagemAtual = null;
            limparImagemPaciente();
            return;
        }
        //2026-12-30 Guilherme: Evita redecodificar se a mesma imagem já estiver aplicada neste cabeçalho
        if (this.imagemPaciente != null && (this.bytesImagemAtual == bytesImagem
                || (this.bytesImagemAtual != null && Arrays.equals(this.bytesImagemAtual, bytesImagem)))) {
            return;
        }
        //2026-12-30 Guilherme: Reutiliza miniatura em cache global compartilhada entre as 5 abas da Ficha
        int hashAtual = Arrays.hashCode(bytesImagem);
        synchronized (LOCK_CACHE_FOTO) {
            if (ultimaImagemCacheGlobal != null && ultimoHashCacheGlobal == hashAtual
                    && ultimoBytesCacheGlobal != null
                    && (ultimoBytesCacheGlobal == bytesImagem || Arrays.equals(ultimoBytesCacheGlobal, bytesImagem))) {
                this.bytesImagemAtual = bytesImagem;
                this.imagemPaciente = ultimaImagemCacheGlobal;
                pnlAvatar.repaint();
                return;
            }
        }
        try {
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(bytesImagem));
            BufferedImage otimizada = criarMiniaturaAvatar(img);
            this.bytesImagemAtual = bytesImagem;
            this.imagemPaciente = otimizada;
            synchronized (LOCK_CACHE_FOTO) {
                ultimoBytesCacheGlobal = bytesImagem;
                ultimoHashCacheGlobal = hashAtual;
                ultimaImagemCacheGlobal = otimizada;
            }
            pnlAvatar.repaint();
        } catch (Exception e) {
            System.err.println("Aviso ao carregar imagem do paciente no header: " + e.getMessage());
            this.bytesImagemAtual = null;
            limparImagemPaciente();
        }
    }

    //2026-12-30 Guilherme: Pré-escala fotos grandes para 96x96 uma única vez, acelerando repaints do avatar
    private static BufferedImage criarMiniaturaAvatar(BufferedImage origem) {
        if (origem == null) {
            return null;
        }
        int w = origem.getWidth();
        int h = origem.getHeight();
        if (w <= TAMANHO_AVATAR_CACHE && h <= TAMANHO_AVATAR_CACHE) {
            return origem;
        }
        double escala = Math.max((double) TAMANHO_AVATAR_CACHE / w, (double) TAMANHO_AVATAR_CACHE / h);
        int novoW = Math.max(1, (int) Math.round(w * escala));
        int novoH = Math.max(1, (int) Math.round(h * escala));
        BufferedImage thumb = new BufferedImage(novoW, novoH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = thumb.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.drawImage(origem, 0, 0, novoW, novoH, null);
        g2.dispose();
        return thumb;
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
        this.bytesImagemAtual = null;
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
        //2026-12-30 Guilherme: Evita reconstruir o DefaultListModel quando a lista de pacientes não sofreu alterações
        if (listaEquivalenteAoModelo(pacientes)) {
            return;
        }
        modeloPacientes.clear();
        if (pacientes != null) {
            for (Paciente p : pacientes) {
                if (p != null) {
                    modeloPacientes.addElement(p);
                }
            }
        }
    }

    //2026-12-30 Guilherme: Compara rapidamente IDs e nomes para evitar eventos redundantes no JList
    private boolean listaEquivalenteAoModelo(List<Paciente> pacientes) {
        int tamanhoNovo = 0;
        if (pacientes != null) {
            for (Paciente p : pacientes) {
                if (p != null) {
                    tamanhoNovo++;
                }
            }
        }
        if (tamanhoNovo != modeloPacientes.size()) {
            return false;
        }
        if (pacientes == null) {
            return true;
        }
        int idx = 0;
        for (Paciente p : pacientes) {
            if (p == null) {
                continue;
            }
            Paciente atual = modeloPacientes.getElementAt(idx++);
            if (!Objects.equals(atual.getId(), p.getId()) || !Objects.equals(atual.getNome(), p.getNome())) {
                return false;
            }
        }
        return true;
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
