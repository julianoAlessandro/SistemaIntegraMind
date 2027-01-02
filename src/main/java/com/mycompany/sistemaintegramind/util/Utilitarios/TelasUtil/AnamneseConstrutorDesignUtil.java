package com.mycompany.sistemaintegramind.util.Utilitarios.TelasUtil;

import com.mycompany.sistemaintegramind.Model.entidades.Paciente;
import com.mycompany.sistemaintegramind.Model.entidades.Enumeradores.TipoPerguntaAnamnese;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;

/**
 * Utilitario central de design moderno do Construtor de Anamnese e motor de
 * preenchimento automatico com dados do cadastro do Paciente.
 *
 * //2026-12-30 Guilherme: Criacao da classe para modernizar a UI do construtor
 * de anamnese e suportar preenchimento automatico por pergunta e por subcampo.
 */
public final class AnamneseConstrutorDesignUtil {

    //2026-12-30 Guilherme: Paleta moderna alinhada a identidade visual do IntegraMIND
    public static final Color COR_PRIMARIA = new Color(21, 108, 63);
    public static final Color COR_PRIMARIA_ESCURA = new Color(13, 82, 55);
    public static final Color COR_PRIMARIA_CLARA = new Color(235, 247, 240);
    public static final Color COR_PRIMARIA_BORDA = new Color(178, 219, 196);
    public static final Color COR_FUNDO_CANVAS = new Color(246, 248, 250);
    public static final Color COR_CARD_BG = Color.WHITE;
    public static final Color COR_CARD_HOVER = new Color(249, 252, 250);
    public static final Color COR_CARD_EDICAO_BG = new Color(252, 254, 253);
    public static final Color COR_BORDA_SUTIL = new Color(225, 232, 238);
    public static final Color COR_BORDA_FOCO = new Color(28, 128, 76);
    public static final Color COR_TEXTO_TITULO = new Color(24, 34, 44);
    public static final Color COR_TEXTO_CORPO = new Color(64, 76, 88);
    public static final Color COR_TEXTO_SUAVE = new Color(112, 124, 136);
    public static final Color COR_AUTO_BG = new Color(232, 245, 254);
    public static final Color COR_AUTO_BORDA = new Color(168, 212, 244);
    public static final Color COR_AUTO_TEXTO = new Color(16, 92, 148);
    public static final Color COR_PERIGO_TEXTO = new Color(185, 52, 52);
    public static final Color COR_PERIGO_BG = new Color(254, 242, 242);
    public static final Color COR_PERIGO_BORDA = new Color(244, 200, 200);
    public static final Color COR_PILL_TIPO_BG = new Color(241, 245, 249);
    public static final Color COR_PILL_TIPO_TEXTO = new Color(71, 85, 105);

    //2026-12-30 Guilherme: Tag interna para vincular auto-preenchimento em subcampos de CAMPOS_LINHA
    public static final String MARCADOR_AUTO_INICIO = "[AUTO:";
    public static final String MARCADOR_AUTO_FIM = "]";

    private static final DateTimeFormatter FORMATO_DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private AnamneseConstrutorDesignUtil() {
    }

    /**
     * Catalogo de campos do cadastro de Paciente disponiveis para preenchimento
     * automatico em perguntas de Anamnese.
     *
     * //2026-12-30 Guilherme: Enum de mapeamento entre perguntas e dados do Paciente.
     */
    public enum CampoPacienteAuto {
        NENHUM("", "Sem preenchimento automático", "Preenchimento manual"),
        NOME("NOME", "Nome completo", "Identificação"),
        SEXO("SEXO", "Sexo", "Identificação"),
        CPF("CPF", "CPF", "Identificação"),
        DATA_NASCIMENTO("DATA_NASCIMENTO", "Data de nascimento", "Identificação"),
        IDADE("IDADE", "Idade", "Identificação"),
        PROFISSAO("PROFISSAO", "Profissão", "Identificação"),
        TELEFONE_PRINCIPAL("TELEFONE_PRINCIPAL", "Telefone principal", "Contato"),
        TELEFONE_CELULAR("TELEFONE_CELULAR", "Telefone celular", "Contato"),
        TELEFONE_URGENCIA("TELEFONE_URGENCIA", "Telefone de urgência", "Contato"),
        TELEFONE_FIXO("TELEFONE_FIXO", "Telefone fixo", "Contato"),
        EMAIL("EMAIL", "E-mail", "Contato"),
        ENDERECO_COMPLETO("ENDERECO_COMPLETO", "Endereço completo", "Endereço"),
        RUA_NUMERO("RUA_NUMERO", "Rua e número", "Endereço"),
        RUA("RUA", "Rua / Logradouro", "Endereço"),
        NUMERO("NUMERO", "Número", "Endereço"),
        COMPLEMENTO("COMPLEMENTO", "Complemento", "Endereço"),
        BAIRRO("BAIRRO", "Bairro", "Endereço"),
        CIDADE("CIDADE", "Cidade", "Endereço"),
        ESTADO("ESTADO", "Estado (UF)", "Endereço"),
        CIDADE_UF("CIDADE_UF", "Cidade / UF", "Endereço"),
        CEP("CEP", "CEP", "Endereço");

        private final String codigo;
        private final String rotulo;
        private final String categoria;

        CampoPacienteAuto(String codigo, String rotulo, String categoria) {
            this.codigo = codigo;
            this.rotulo = rotulo;
            this.categoria = categoria;
        }

        public String getCodigo() {
            return codigo;
        }

        public String getRotulo() {
            return rotulo;
        }

        public String getCategoria() {
            return categoria;
        }

        public boolean isAtivo() {
            return this != NENHUM;
        }

        @Override
        public String toString() {
            return rotulo;
        }

        public static CampoPacienteAuto fromCodigo(String codigo) {
            if (codigo == null || codigo.isBlank()) {
                return NENHUM;
            }
            String limpo = codigo.trim().toUpperCase();
            for (CampoPacienteAuto c : values()) {
                if (c.codigo.equals(limpo) || c.name().equals(limpo)) {
                    return c;
                }
            }
            return NENHUM;
        }
    }

    //2026-12-30 Guilherme: Verifica se um tipo de pergunta suporta auto-preenchimento direto no enunciado
    public static boolean suportaAutoPreenchimentoDireto(TipoPerguntaAnamnese tipo) {
        if (tipo == null) {
            return false;
        }
        return tipo == TipoPerguntaAnamnese.TEXTO_LIVRE
                || tipo == TipoPerguntaAnamnese.MULTIPLA_ESCOLHA
                || tipo == TipoPerguntaAnamnese.CAIXA_SELECAO
                || tipo == TipoPerguntaAnamnese.ESCOLHA_COM_COMPLEMENTO;
    }

    //2026-12-30 Guilherme: Extrai o rotulo visivel de um subcampo de CAMPOS_LINHA removendo a tag [AUTO:...]
    public static String extrairRotuloLimpoCampoLinha(String itemBruto) {
        if (itemBruto == null) {
            return "";
        }
        int idx = itemBruto.indexOf(MARCADOR_AUTO_INICIO);
        if (idx >= 0) {
            int fim = itemBruto.indexOf(MARCADOR_AUTO_FIM, idx);
            if (fim > idx) {
                String antes = itemBruto.substring(0, idx);
                String depois = itemBruto.substring(fim + 1);
                return (antes + depois).trim();
            }
        }
        return itemBruto.trim();
    }

    //2026-12-30 Guilherme: Extrai o CampoPacienteAuto vinculado a um subcampo de CAMPOS_LINHA
    public static CampoPacienteAuto extrairAutoCampoLinha(String itemBruto) {
        if (itemBruto == null) {
            return CampoPacienteAuto.NENHUM;
        }
        int idx = itemBruto.indexOf(MARCADOR_AUTO_INICIO);
        if (idx >= 0) {
            int fim = itemBruto.indexOf(MARCADOR_AUTO_FIM, idx);
            if (fim > idx) {
                String cod = itemBruto.substring(idx + MARCADOR_AUTO_INICIO.length(), fim).trim();
                return CampoPacienteAuto.fromCodigo(cod);
            }
        }
        return CampoPacienteAuto.NENHUM;
    }

    //2026-12-30 Guilherme: Combina rotulo limpo e tag [AUTO:...] para persistencia de CAMPOS_LINHA
    public static String montarOpcaoCampoLinha(String rotulo, CampoPacienteAuto auto) {
        String limpo = extrairRotuloLimpoCampoLinha(rotulo);
        if (auto != null && auto.isAtivo()) {
            return limpo + MARCADOR_AUTO_INICIO + auto.getCodigo() + MARCADOR_AUTO_FIM;
        }
        return limpo;
    }

    //2026-12-30 Guilherme: Resolve o valor textual formatado de um CampoPacienteAuto a partir do Paciente
    public static String resolverValorPaciente(Paciente paciente, CampoPacienteAuto campo) {
        if (paciente == null || campo == null || !campo.isAtivo()) {
            return "";
        }
        switch (campo) {
            case NOME:
                return textoSeguro(paciente.getNome());
            case SEXO:
                return formatarSexoPaciente(paciente);
            case CPF:
                return textoSeguro(paciente.getCpf());
            case DATA_NASCIMENTO:
                return paciente.getDataNascimento() != null
                        ? paciente.getDataNascimento().format(FORMATO_DATA_BR)
                        : "";
            case IDADE:
                return resolverIdadePaciente(paciente);
            case PROFISSAO:
                return textoSeguro(paciente.getProfissao());
            case TELEFONE_PRINCIPAL:
                return primeiroNaoVazio(
                        paciente.getTelefoneCelular(),
                        paciente.getTelefoneUrgencia(),
                        paciente.getTelefoneFixo()
                );
            case TELEFONE_CELULAR:
                return textoSeguro(paciente.getTelefoneCelular());
            case TELEFONE_URGENCIA:
                return textoSeguro(paciente.getTelefoneUrgencia());
            case TELEFONE_FIXO:
                return textoSeguro(paciente.getTelefoneFixo());
            case EMAIL:
                return textoSeguro(paciente.getEmail());
            case CEP:
                return textoSeguro(paciente.getCep());
            case RUA:
                return textoSeguro(paciente.getRua());
            case NUMERO:
                return textoSeguro(paciente.getNumero());
            case RUA_NUMERO:
                return montarRuaNumero(paciente);
            case COMPLEMENTO:
                return textoSeguro(paciente.getComplemento());
            case BAIRRO:
                return textoSeguro(paciente.getBairro());
            case CIDADE:
                return textoSeguro(paciente.getCidade());
            case ESTADO:
                return formatarEstadoPaciente(paciente);
            case CIDADE_UF:
                return montarCidadeUf(paciente);
            case ENDERECO_COMPLETO:
                return montarEnderecoCompleto(paciente);
            default:
                return "";
        }
    }

    public static String resolverValorPaciente(Paciente paciente, String codigoCampo) {
        return resolverValorPaciente(paciente, CampoPacienteAuto.fromCodigo(codigoCampo));
    }

    //2026-12-30 Guilherme: Faz correspondencia inteligente entre o valor do Paciente e uma opcao de radio/checkbox
    public static boolean opcaoCorrespondeAoValorPaciente(String textoOpcao, CampoPacienteAuto campo, Paciente paciente) {
        if (textoOpcao == null || textoOpcao.isBlank() || campo == null || !campo.isAtivo() || paciente == null) {
            return false;
        }
        String valor = resolverValorPaciente(paciente, campo);
        if (valor.isBlank()) {
            return false;
        }
        String opNorm = normalizar(textoOpcao);
        String valNorm = normalizar(valor);

        if (opNorm.equals(valNorm)) {
            return true;
        }

        if (campo == CampoPacienteAuto.SEXO) {
            String rawSexo = paciente.getSexo() != null ? normalizar(paciente.getSexo().name()) : "";
            boolean ehMasc = valNorm.startsWith("m") || rawSexo.equals("m") || rawSexo.startsWith("masc");
            boolean ehFem = valNorm.startsWith("f") || rawSexo.equals("f") || rawSexo.startsWith("fem");
            if (ehMasc && (opNorm.equals("m") || opNorm.startsWith("masc"))) {
                return true;
            }
            if (ehFem && (opNorm.equals("f") || opNorm.startsWith("fem"))) {
                return true;
            }
            if (!ehMasc && !ehFem && (opNorm.contains("outro") || opNorm.contains("nao"))) {
                return true;
            }
        }

        if (campo == CampoPacienteAuto.ESTADO && paciente.getEstado() != null) {
            String ufNorm = normalizar(paciente.getEstado().name());
            if (opNorm.equals(ufNorm) || opNorm.endsWith(" " + ufNorm) || opNorm.contains("(" + ufNorm + ")")) {
                return true;
            }
        }

        return false;
    }

    private static String formatarSexoPaciente(Paciente paciente) {
        if (paciente == null || paciente.getSexo() == null) {
            return "";
        }
        String nomeEnum = paciente.getSexo().name();
        String strEnum = paciente.getSexo().toString();
        String norm = normalizar(nomeEnum);
        if (norm.equals("m") || norm.startsWith("masc")) {
            return "Masculino";
        }
        if (norm.equals("f") || norm.startsWith("fem")) {
            return "Feminino";
        }
        return (strEnum != null && !strEnum.isBlank()) ? strEnum.trim() : nomeEnum;
    }

    private static String resolverIdadePaciente(Paciente paciente) {
        if (paciente == null) {
            return "";
        }
        String idadeSalva = textoSeguro(paciente.getIdade());
        if (!idadeSalva.isEmpty()) {
            return idadeSalva;
        }
        LocalDate nasc = paciente.getDataNascimento();
        if (nasc == null || nasc.isAfter(LocalDate.now())) {
            return "";
        }
        Period p = Period.between(nasc, LocalDate.now());
        int anos = p.getYears();
        int meses = p.getMonths();
        if (anos == 0) {
            return meses == 1 ? "1 mês" : (meses + " meses");
        }
        if (anos < 12 && meses > 0) {
            return anos + (anos == 1 ? " ano e " : " anos e ") + meses + (meses == 1 ? " mês" : " meses");
        }
        return anos + (anos == 1 ? " ano" : " anos");
    }

    private static String formatarEstadoPaciente(Paciente paciente) {
        if (paciente == null || paciente.getEstado() == null) {
            return "";
        }
        return paciente.getEstado().name();
    }

    private static String montarRuaNumero(Paciente p) {
        String rua = textoSeguro(p.getRua());
        String num = textoSeguro(p.getNumero());
        if (!rua.isEmpty() && !num.isEmpty()) {
            return rua + ", " + num;
        }
        return !rua.isEmpty() ? rua : num;
    }

    private static String montarCidadeUf(Paciente p) {
        String cidade = textoSeguro(p.getCidade());
        String uf = formatarEstadoPaciente(p);
        if (!cidade.isEmpty() && !uf.isEmpty()) {
            return cidade + " / " + uf;
        }
        return !cidade.isEmpty() ? cidade : uf;
    }

    private static String montarEnderecoCompleto(Paciente p) {
        List<String> partes = new ArrayList<>();
        String ruaNum = montarRuaNumero(p);
        if (!ruaNum.isEmpty()) {
            partes.add(ruaNum);
        }
        String comp = textoSeguro(p.getComplemento());
        if (!comp.isEmpty()) {
            partes.add(comp);
        }
        String bairro = textoSeguro(p.getBairro());
        if (!bairro.isEmpty()) {
            partes.add(bairro);
        }
        String cidUf = montarCidadeUf(p);
        if (!cidUf.isEmpty()) {
            partes.add(cidUf);
        }
        String cep = textoSeguro(p.getCep());
        if (!cep.isEmpty()) {
            partes.add("CEP " + cep);
        }
        return String.join(" - ", partes);
    }

    private static String primeiroNaoVazio(String... valores) {
        if (valores == null) {
            return "";
        }
        for (String v : valores) {
            if (v != null && !v.isBlank()) {
                return v.trim();
            }
        }
        return "";
    }

    private static String textoSeguro(String s) {
        return s != null ? s.trim() : "";
    }

    private static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String semAcento = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return semAcento.toLowerCase().replaceAll("[^a-z0-9]+", " ").trim();
    }

    // =========================================================================
    // COMPONENTES VISUAIS MODERNOS DO CONSTRUTOR DE ANAMNESE
    // =========================================================================

    /**
     * Painel arredondado com borda suave e suporte opcional a barra lateral ou
     * superior de destaque (estilo moderno de form builder).
     *
     * //2026-12-30 Guilherme: Card moderno com cantos arredondados e hover suave.
     */
    public static class ModernBuilderCard extends JPanel {

        private final int radius;
        private Color fillColor;
        private Color borderColor;
        private Color accentColor;
        private boolean accentOnLeft;
        private boolean hovered;
        //2026-12-30 Guilherme: Progresso (0..1) da animacao suave de destaque ao abrir card em edicao (somente pintura, zero jank)
        private float highlightProgress = 1.0f;
        private javax.swing.Timer highlightTimer;

        public ModernBuilderCard(int radius, Color fillColor, Color borderColor, Color accentColor, boolean accentOnLeft) {
            this.radius = radius;
            this.fillColor = fillColor;
            this.borderColor = borderColor;
            this.accentColor = accentColor;
            this.accentOnLeft = accentOnLeft;
            setOpaque(false);
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        public void setFillColor(Color fillColor) {
            this.fillColor = fillColor;
            repaint();
        }

        public void setBorderColor(Color borderColor) {
            this.borderColor = borderColor;
            repaint();
        }

        public void setHovered(boolean hovered) {
            this.hovered = hovered;
            repaint();
        }

        //2026-12-30 Guilherme: Animacao suave (160ms ease-out) de destaque visual sem disparar relayout
        public void iniciarAnimacaoEntradaSuave() {
            if (highlightTimer != null && highlightTimer.isRunning()) {
                highlightTimer.stop();
            }
            highlightProgress = 0.0f;
            final long inicio = System.nanoTime();
            final long duracaoNs = 160_000_000L;
            highlightTimer = new javax.swing.Timer(14, e -> {
                float t = Math.min(1.0f, (System.nanoTime() - inicio) / (float) duracaoNs);
                // Cubic ease-out
                highlightProgress = 1.0f - (float) Math.pow(1.0 - t, 3);
                repaint();
                if (t >= 1.0f) {
                    highlightProgress = 1.0f;
                    ((javax.swing.Timer) e.getSource()).stop();
                }
            });
            highlightTimer.setCoalesce(true);
            highlightTimer.start();
        }

        @Override
        public Dimension getMaximumSize() {
            Dimension pref = getPreferredSize();
            return new Dimension(Integer.MAX_VALUE, pref.height);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            RoundRectangle2D.Float shape = new RoundRectangle2D.Float(1f, 1f, w - 3f, h - 3f, radius, radius);

            // Sombra sutil inferior
            g2.setColor(new Color(15, 23, 42, hovered ? 16 : 9));
            g2.fill(new RoundRectangle2D.Float(1f, 2.5f, w - 2.5f, h - 2.5f, radius, radius));

            // Fundo principal
            g2.setColor(fillColor);
            g2.fill(shape);

            // Barra de destaque (esquerda ou topo) recortada dentro do card arredondado
            if (accentColor != null) {
                java.awt.Shape clipAnterior = g2.getClip();
                g2.setClip(shape);
                int alphaAccent = Math.max(0, Math.min(255, Math.round(accentColor.getAlpha() * highlightProgress)));
                g2.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), alphaAccent));
                if (accentOnLeft) {
                    g2.fillRect(1, 1, 5, h - 2);
                } else {
                    int barW = Math.max(1, Math.round((w - 2) * (0.25f + 0.75f * highlightProgress)));
                    int barX = 1 + ((w - 2) - barW) / 2;
                    g2.fillRect(barX, 1, barW, 4);
                }
                g2.setClip(clipAnterior);
            }

            // Borda com transicao suave durante abertura
            Color corBordaAtual = hovered ? COR_PRIMARIA_BORDA : borderColor;
            if (highlightProgress < 1.0f && !hovered) {
                int r = Math.round(COR_BORDA_SUTIL.getRed() + (corBordaAtual.getRed() - COR_BORDA_SUTIL.getRed()) * highlightProgress);
                int gr = Math.round(COR_BORDA_SUTIL.getGreen() + (corBordaAtual.getGreen() - COR_BORDA_SUTIL.getGreen()) * highlightProgress);
                int b = Math.round(COR_BORDA_SUTIL.getBlue() + (corBordaAtual.getBlue() - COR_BORDA_SUTIL.getBlue()) * highlightProgress);
                corBordaAtual = new Color(r, gr, b);
            }
            g2.setColor(corBordaAtual);
            g2.setStroke(new BasicStroke(hovered ? 1.3f : 1.0f));
            g2.draw(shape);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    //2026-12-30 Guilherme: Cria uma pill badge moderna (para tipo de pergunta ou campo auto-preenchido)
    public static JLabel criarPillBadge(String texto, Color fundo, Color textoCor, Color bordaCor, Icon icone) {
        JLabel lbl = new JLabel(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(fundo);
                g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
                if (bordaCor != null) {
                    g2.setColor(bordaCor);
                    g2.setStroke(new BasicStroke(1f));
                    g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setOpaque(false);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(textoCor);
        if (icone != null) {
            lbl.setIcon(icone);
            lbl.setIconTextGap(5);
        }
        //2026-12-30 Guilherme: Folga extra horizontal para evitar recorte do texto bold dentro da pill no Windows DPI
        lbl.setBorder(new EmptyBorder(3, 10, 3, 12));
        return lbl;
    }

    //2026-12-30 Guilherme: Cria pill badge azul de auto-preenchimento do paciente
    public static JLabel criarBadgeAutoPreenchimento(CampoPacienteAuto campo) {
        if (campo == null || !campo.isAtivo()) {
            return null;
        }
        return criarPillBadge(
                "Auto: " + campo.getRotulo(),
                COR_AUTO_BG,
                COR_AUTO_TEXTO,
                COR_AUTO_BORDA,
                criarIconeRaioAuto(COR_AUTO_TEXTO, 12)
        );
    }

    //2026-12-30 Guilherme: Cria botao pill moderno com fundo arredondado e hover suave
    public static JButton criarBotaoPill(String texto, Color fundo, Color fundoHover, Color corTexto, Color corBorda, Icon icone) {
        JButton btn = new JButton(texto) {
            private boolean over = false;

            {
                setOpaque(false);
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setCursor(new Cursor(Cursor.HAND_CURSOR));
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                setForeground(corTexto);
                setBorder(new EmptyBorder(6, 12, 6, 12));
                if (icone != null) {
                    setIcon(icone);
                    setIconTextGap(6);
                }
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (isEnabled()) {
                            over = true;
                            repaint();
                        }
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        over = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                Color bg = !isEnabled() ? new Color(241, 245, 249) : (over ? fundoHover : fundo);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);
                if (corBorda != null) {
                    g2.setColor(corBorda);
                    g2.setStroke(new BasicStroke(1f));
                    g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        return btn;
    }

    //2026-12-30 Guilherme: Cria botao circular compacto para acoes rapidas do card (subir, descer, duplicar, excluir)
    public static JButton criarBotaoIconeCircular(Icon icone, Icon iconeHover, Color fundoNormal, Color fundoHover, String tooltip, boolean habilitado) {
        JButton btn = new JButton(icone) {
            private boolean over = false;

            {
                setOpaque(false);
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setPreferredSize(new Dimension(30, 30));
                setMinimumSize(new Dimension(30, 30));
                setMaximumSize(new Dimension(30, 30));
                setToolTipText(tooltip);
                setEnabled(habilitado);
                if (habilitado) {
                    setCursor(new Cursor(Cursor.HAND_CURSOR));
                    addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseEntered(MouseEvent e) {
                            if (isEnabled()) {
                                over = true;
                                if (iconeHover != null) {
                                    setIcon(iconeHover);
                                }
                                repaint();
                            }
                        }

                        @Override
                        public void mouseExited(MouseEvent e) {
                            over = false;
                            setIcon(icone);
                            repaint();
                        }
                    });
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(!isEnabled() ? new Color(243, 246, 249) : (over ? fundoHover : fundoNormal));
                g2.fillOval(1, 1, getWidth() - 2, getHeight() - 2);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        return btn;
    }

    //2026-12-30 Guilherme: Aplica estilo moderno de input com borda arredondada e destaque de foco
    public static void estilizarCampoTextoModerno(JTextField campo, Font fonte) {
        if (fonte != null) {
            campo.setFont(fonte);
        }
        campo.setForeground(COR_TEXTO_TITULO);
        campo.setBackground(Color.WHITE);
        campo.setOpaque(true);
        Border bordaNormal = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COR_BORDA_SUTIL, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        );
        Border bordaFoco = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COR_BORDA_FOCO, 2, true),
                new EmptyBorder(5, 9, 5, 9)
        );
        campo.setBorder(bordaNormal);
        campo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                campo.setBorder(bordaFoco);
            }

            @Override
            public void focusLost(FocusEvent e) {
                campo.setBorder(bordaNormal);
            }
        });
    }

    //2026-12-30 Guilherme: Aplica estilo limpo a um JComboBox do construtor
    public static void estilizarComboModerno(JComboBox<?> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        combo.setBackground(Color.WHITE);
        combo.setForeground(COR_TEXTO_TITULO);
        combo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        combo.setBorder(BorderFactory.createLineBorder(COR_BORDA_SUTIL, 1, true));
    }

    //2026-12-30 Guilherme: Cria JComboBox de selecao de campo do paciente com renderer elegante por categoria
    public static JComboBox<CampoPacienteAuto> criarComboCampoPacienteAuto(CampoPacienteAuto selecionado) {
        JComboBox<CampoPacienteAuto> combo = new JComboBox<>(CampoPacienteAuto.values());
        estilizarComboModerno(combo);
        combo.setSelectedItem(selecionado != null ? selecionado : CampoPacienteAuto.NENHUM);
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setBorder(new EmptyBorder(4, 8, 4, 8));
                if (value instanceof CampoPacienteAuto) {
                    CampoPacienteAuto c = (CampoPacienteAuto) value;
                    if (!c.isAtivo()) {
                        lbl.setText(c.getRotulo());
                        if (!isSelected) {
                            lbl.setForeground(COR_TEXTO_SUAVE);
                        }
                    } else if (index >= 0) {
                        lbl.setText(c.getCategoria() + "  •  " + c.getRotulo());
                        if (!isSelected) {
                            lbl.setForeground(COR_TEXTO_TITULO);
                        }
                    } else {
                        lbl.setText(c.getRotulo());
                        lbl.setForeground(COR_AUTO_TEXTO);
                        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
                    }
                }
                return lbl;
            }
        });
        return combo;
    }

    //2026-12-30 Guilherme: Cria faixa elegante de configuracao de preenchimento automatico dentro do card de edicao
    public static JPanel criarFaixaConfiguracaoAutoPreenchimento(
            JComboBox<CampoPacienteAuto> cmbAuto,
            Paciente pacienteAtual) {

        ModernBuilderCard faixa = new ModernBuilderCard(10, new Color(243, 249, 254), COR_AUTO_BORDA, null, false);
        faixa.setLayout(new BorderLayout(10, 4));
        faixa.setBorder(new EmptyBorder(8, 12, 8, 12));

        JPanel esquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        esquerda.setOpaque(false);

        JLabel lblTitulo = new JLabel("Preenchimento automático do paciente:");
        lblTitulo.setIcon(criarIconeRaioAuto(COR_AUTO_TEXTO, 14));
        lblTitulo.setIconTextGap(6);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitulo.setForeground(COR_AUTO_TEXTO);

        cmbAuto.setPreferredSize(new Dimension(250, 28));
        esquerda.add(lblTitulo);
        esquerda.add(cmbAuto);

        JLabel lblExemplo = new JLabel();
        lblExemplo.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblExemplo.setForeground(COR_TEXTO_SUAVE);
        lblExemplo.setHorizontalAlignment(SwingConstants.RIGHT);

        Runnable atualizarExemplo = () -> {
            CampoPacienteAuto sel = (CampoPacienteAuto) cmbAuto.getSelectedItem();
            if (sel == null || !sel.isAtivo()) {
                lblExemplo.setText("O profissional preencherá manualmente");
                lblExemplo.setForeground(COR_TEXTO_SUAVE);
            } else {
                String valor = resolverValorPaciente(pacienteAtual, sel);
                if (!valor.isBlank()) {
                    String resumido = valor.length() > 36 ? (valor.substring(0, 33) + "...") : valor;
                    lblExemplo.setText("Prévia do paciente atual: " + resumido);
                    lblExemplo.setForeground(COR_PRIMARIA_ESCURA);
                } else {
                    lblExemplo.setText("Puxará automaticamente quando cadastrado no paciente");
                    lblExemplo.setForeground(COR_AUTO_TEXTO);
                }
            }
        };
        atualizarExemplo.run();
        cmbAuto.addActionListener(e -> atualizarExemplo.run());

        faixa.add(esquerda, BorderLayout.WEST);
        faixa.add(lblExemplo, BorderLayout.CENTER);
        return faixa;
    }

    // =========================================================================
    // ICONES VETORIAIS NITIDOS (GRAPHICS2D)
    // =========================================================================

    public static Icon criarIconeRaioAuto(Color cor, int tamanho) {
        BufferedImage img = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(cor);
        int[] xs = {
            Math.round(tamanho * 0.58f),
            Math.round(tamanho * 0.22f),
            Math.round(tamanho * 0.48f),
            Math.round(tamanho * 0.40f),
            Math.round(tamanho * 0.78f),
            Math.round(tamanho * 0.52f)
        };
        int[] ys = {
            Math.round(tamanho * 0.08f),
            Math.round(tamanho * 0.54f),
            Math.round(tamanho * 0.54f),
            Math.round(tamanho * 0.92f),
            Math.round(tamanho * 0.44f),
            Math.round(tamanho * 0.44f)
        };
        g2.fillPolygon(xs, ys, xs.length);
        g2.dispose();
        return new ImageIcon(img);
    }

    public static Icon criarIconeMais(Color cor, int tamanho) {
        BufferedImage img = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(cor);
        g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int mid = tamanho / 2;
        g2.drawLine(mid, 3, mid, tamanho - 3);
        g2.drawLine(3, mid, tamanho - 3, mid);
        g2.dispose();
        return new ImageIcon(img);
    }

    public static Icon criarIconeSecao(Color cor, int tamanho) {
        BufferedImage img = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(cor);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(2, 4, tamanho - 3, 4);
        g2.drawLine(2, tamanho / 2, tamanho - 5, tamanho / 2);
        g2.drawLine(2, tamanho - 4, tamanho - 7, tamanho - 4);
        g2.dispose();
        return new ImageIcon(img);
    }

    public static Icon criarIconeDuplicar(Color cor, int tamanho) {
        BufferedImage img = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(cor);
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawRoundRect(5, 2, tamanho - 7, tamanho - 7, 3, 3);
        g2.drawRoundRect(2, 5, tamanho - 7, tamanho - 7, 3, 3);
        g2.dispose();
        return new ImageIcon(img);
    }

    public static Icon criarIconeLixeira(Color cor, int tamanho) {
        BufferedImage img = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(cor);
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(3, 4, tamanho - 3, 4);
        g2.drawLine(6, 2, tamanho - 6, 2);
        g2.drawRoundRect(4, 4, tamanho - 8, tamanho - 6, 2, 2);
        g2.drawLine(tamanho / 2 - 2, 7, tamanho / 2 - 2, tamanho - 4);
        g2.drawLine(tamanho / 2 + 2, 7, tamanho / 2 + 2, tamanho - 4);
        g2.dispose();
        return new ImageIcon(img);
    }

    public static Icon criarIconeCheck(Color cor, int tamanho) {
        BufferedImage img = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(cor);
        g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(3, tamanho / 2, tamanho / 2 - 1, tamanho - 4);
        g2.drawLine(tamanho / 2 - 1, tamanho - 4, tamanho - 3, 3);
        g2.dispose();
        return new ImageIcon(img);
    }

    public static Icon criarIconeSeta(boolean paraCima, Color cor, int tamanho) {
        BufferedImage img = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(cor);
        g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int mid = tamanho / 2;
        if (paraCima) {
            g2.drawLine(4, mid + 2, mid, mid - 3);
            g2.drawLine(mid, mid - 3, tamanho - 4, mid + 2);
        } else {
            g2.drawLine(4, mid - 2, mid, mid + 3);
            g2.drawLine(mid, mid + 3, tamanho - 4, mid - 2);
        }
        g2.dispose();
        return new ImageIcon(img);
    }

    //2026-12-30 Guilherme: Icone vetorial nitido de sincronizacao/atualizacao (duas setas curvas)
    public static Icon criarIconeAtualizar(Color cor, int tamanho) {
        int s = Math.max(14, tamanho);
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(cor);
        g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc(2, 2, s - 5, s - 5, 35, 275);
        int ax = s - 3;
        int ay = 4;
        g2.drawLine(ax, ay - 2, ax, ay + 2);
        g2.drawLine(ax, ay + 2, ax - 4, ay + 2);
        g2.dispose();
        return new ImageIcon(img);
    }

    public static Icon criarIconeEditarLapis(Color cor, int tamanho) {
        BufferedImage img = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(cor);
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(3, tamanho - 3, tamanho - 4, 4);
        g2.drawLine(3, tamanho - 3, 6, tamanho - 3);
        g2.drawLine(3, tamanho - 3, 3, tamanho - 6);
        g2.dispose();
        return new ImageIcon(img);
    }

    //2026-12-30 Guilherme: Retorna um rotulo curto e amigavel para o tipo da pergunta nas pill badges
    public static String nomeCurtoTipo(TipoPerguntaAnamnese tipo) {
        if (tipo == null) {
            return "Texto";
        }
        switch (tipo) {
            case SECAO_TITULO:
                return "Seção";
            case TEXTO_LIVRE:
                return "Texto aberto";
            case CAMPOS_LINHA:
                return "Campos na linha";
            case MULTIPLA_ESCOLHA:
                return "Escolha única";
            case CAIXA_SELECAO:
                return "Múltipla seleção";
            case ESCOLHA_COM_COMPLEMENTO:
                return "Escolha + complemento";
            case GRADE_DISPONIBILIDADE:
                return "Grade de horários";
            case ESTRELAS:
                return "Avaliação";
            default:
                return tipo.toString();
        }
    }
}
