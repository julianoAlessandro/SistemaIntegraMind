package com.mycompany.sistemaintegramind.View.Painel;

import com.mycompany.sistemaintegramind.Model.dto.PainelDashboardDTO;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;

//2026-12-28 Guilherme: Componentes gráficos customizados (Java2D) para os 4 gráficos do PainelView
public final class PainelGraficosCards {

    private static final Color VERDE_ESCURO = new Color(59, 117, 90);
    private static final Color VERDE_MEDIO = new Color(83, 139, 112);
    private static final Color VERDE_CLARO_DONUT = new Color(207, 224, 216);
    private static final Color VERDE_CLARO_BARRA = new Color(166, 204, 185);
    private static final Color VERDE_BADGE_BG = new Color(230, 242, 236);
    private static final Color VERDE_BADGE_ICON = new Color(45, 106, 79);
    private static final Color TEXTO_TITULO = new Color(31, 41, 55);
    private static final Color TEXTO_SECUNDARIO = new Color(100, 116, 139);
    private static final Color TEXTO_VALOR = new Color(51, 65, 85);
    private static final Color GRADE_COR = new Color(237, 241, 239);
    private static final Color DIVISORIA_COR = new Color(234, 239, 237);

    private static final Locale LOCALE_BR = new Locale("pt", "BR");

    private PainelGraficosCards() {
    }

    private enum TipoIcone {
        PAGAMENTO,
        FATURAMENTO,
        PACIENTES,
        AGENDA
    }

    //2026-12-28 Guilherme: Formata valores monetários no padrão brasileiro (R$ 1.234,56)
    private static String formatarMoeda(BigDecimal valor) {
        BigDecimal v = valor != null ? valor : BigDecimal.ZERO;
        return NumberFormat.getCurrencyInstance(LOCALE_BR).format(v);
    }

    //2026-12-28 Guilherme: Formata valores monetários compactos para o eixo Y e badge (ex: R$ 4.850)
    private static String formatarMoedaInteira(double valor) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(LOCALE_BR);
        nf.setMaximumFractionDigits(0);
        nf.setMinimumFractionDigits(0);
        return nf.format(Math.round(valor));
    }

    //2026-12-28 Guilherme: Calcula passo arredondado bonito para eixos numéricos
    private static double calcularPassoBonito(double maximo, int divisoes, double passoMinimo) {
        if (maximo <= 0) {
            return passoMinimo;
        }
        double bruto = maximo / divisoes;
        double magnitude = Math.pow(10, Math.floor(Math.log10(bruto)));
        double normalizado = bruto / magnitude;
        double multiplicador;
        if (normalizado <= 1.0) {
            multiplicador = 1.0;
        } else if (normalizado <= 2.0) {
            multiplicador = 2.0;
        } else if (normalizado <= 2.5) {
            multiplicador = 2.5;
        } else if (normalizado <= 5.0) {
            multiplicador = 5.0;
        } else {
            multiplicador = 10.0;
        }
        return Math.max(passoMinimo, multiplicador * magnitude);
    }

    //2026-12-28 Guilherme: Cria retângulo com apenas os cantos superiores arredondados para barras
    private static Path2D criarBarraTopoArredondado(double x, double y, double w, double h, double raio) {
        double r = Math.min(raio, Math.min(w / 2.0, h));
        Path2D path = new Path2D.Double();
        if (h <= 0.5) {
            return path;
        }
        path.moveTo(x, y + h);
        path.lineTo(x, y + r);
        path.quadTo(x, y, x + r, y);
        path.lineTo(x + w - r, y);
        path.quadTo(x + w, y, x + w, y + r);
        path.lineTo(x + w, y + h);
        path.closePath();
        return path;
    }

    //2026-12-28 Guilherme: Badge circular com ícone vetorial nítido para o cabeçalho de cada gráfico
    private static class IconBadge extends JPanel {

        private final TipoIcone tipo;

        IconBadge(TipoIcone tipo) {
            this.tipo = tipo;
            setOpaque(false);
            setPreferredSize(new Dimension(34, 34));
            setMinimumSize(new Dimension(34, 34));
            setMaximumSize(new Dimension(34, 34));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int size = Math.min(getWidth(), getHeight()) - 2;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            g2.setColor(VERDE_BADGE_BG);
            g2.fillOval(x, y, size, size);

            g2.setColor(VERDE_BADGE_ICON);
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            int cx = getWidth() / 2;
            int cy = getHeight() / 2;

            switch (tipo) {
                case PAGAMENTO:
                    g2.drawRoundRect(cx - 8, cy - 6, 16, 12, 3, 3);
                    g2.drawLine(cx - 8, cy - 2, cx + 8, cy - 2);
                    g2.fillOval(cx + 2, cy + 1, 3, 3);
                    break;
                case FATURAMENTO:
                    g2.drawLine(cx - 7, cy + 4, cx - 2, cy - 1);
                    g2.drawLine(cx - 2, cy - 1, cx + 1, cy + 2);
                    g2.drawLine(cx + 1, cy + 2, cx + 7, cy - 4);
                    g2.drawLine(cx + 3, cy - 4, cx + 7, cy - 4);
                    g2.drawLine(cx + 7, cy - 4, cx + 7, cy);
                    break;
                case PACIENTES:
                    g2.drawOval(cx - 5, cy - 7, 6, 6);
                    g2.drawArc(cx - 8, cy + 1, 12, 9, 0, 180);
                    g2.drawOval(cx + 2, cy - 5, 4, 4);
                    g2.drawArc(cx + 2, cy + 1, 7, 7, 0, 140);
                    break;
                case AGENDA:
                    g2.drawRoundRect(cx - 7, cy - 6, 14, 13, 3, 3);
                    g2.drawLine(cx - 4, cy - 8, cx - 4, cy - 5);
                    g2.drawLine(cx + 4, cy - 8, cx + 4, cy - 5);
                    g2.drawLine(cx - 7, cy - 2, cx + 7, cy - 2);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 8));
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString("A", cx - fm.stringWidth("A") / 2, cy + 5);
                    break;
            }
            g2.dispose();
        }
    }

    //2026-12-28 Guilherme: Estrutura base compartilhada pelos 4 cards de gráfico (cabeçalho + corpo)
    private abstract static class BaseGraficoCard extends JPanel {

        protected final JPanel headerRightPanel;

        BaseGraficoCard(String titulo, TipoIcone tipoIcone, Runnable onRefresh) {
            setOpaque(false);
            setLayout(new BorderLayout(0, 8));
            setBorder(BorderFactory.createEmptyBorder(12, 16, 10, 16));

            JPanel header = new JPanel(new BorderLayout(8, 0));
            header.setOpaque(false);

            JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            left.setOpaque(false);
            left.add(new IconBadge(tipoIcone));

            JLabel lblTitulo = new JLabel(titulo);
            lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 15));
            lblTitulo.setForeground(TEXTO_TITULO);
            left.add(lblTitulo);

            headerRightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
            headerRightPanel.setOpaque(false);

            JButton btnMenu = new JButton("•••");
            btnMenu.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btnMenu.setForeground(TEXTO_SECUNDARIO);
            btnMenu.setBorderPainted(false);
            btnMenu.setContentAreaFilled(false);
            btnMenu.setFocusPainted(false);
            btnMenu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btnMenu.setToolTipText("Opções do gráfico");

            JPopupMenu popup = new JPopupMenu();
            JMenuItem itemAtualizar = new JMenuItem("Atualizar dados");
            itemAtualizar.addActionListener(e -> {
                if (onRefresh != null) {
                    onRefresh.run();
                }
            });
            popup.add(itemAtualizar);

            btnMenu.addActionListener(e -> popup.show(btnMenu, 0, btnMenu.getHeight()));
            headerRightPanel.add(btnMenu);

            header.add(left, BorderLayout.WEST);
            header.add(headerRightPanel, BorderLayout.EAST);

            add(header, BorderLayout.NORTH);
        }

        public abstract void atualizarDados(PainelDashboardDTO dados);
    }

    // =========================================================================
    // GRÁFICO 1: PAGAMENTOS: PAGO X PENDENTE (DONUT)
    // =========================================================================
    public static class PagamentosDonutCard extends BaseGraficoCard {

        private BigDecimal valorPago = BigDecimal.ZERO;
        private BigDecimal valorPendente = BigDecimal.ZERO;
        private final JPanel canvas;

        public PagamentosDonutCard(Runnable onRefresh) {
            super("Pagamentos: pago x pendente", TipoIcone.PAGAMENTO, onRefresh);
            this.canvas = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    desenharDonut((Graphics2D) g);
                }
            };
            this.canvas.setOpaque(false);
            add(canvas, BorderLayout.CENTER);
        }

        @Override
        public void atualizarDados(PainelDashboardDTO dados) {
            if (dados != null) {
                this.valorPago = dados.getValorPagoMesAtual();
                this.valorPendente = dados.getValorPendenteMesAtual();
            }
            canvas.repaint();
        }

        private void desenharDonut(Graphics2D gOrig) {
            Graphics2D g2 = (Graphics2D) gOrig.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = canvas.getWidth();
            int h = canvas.getHeight();
            if (w <= 40 || h <= 40) {
                g2.dispose();
                return;
            }

            BigDecimal total = valorPago.add(valorPendente);
            double totalDouble = total.doubleValue();
            double pagoDouble = valorPago.doubleValue();
            int pctPago = 0;
            int pctPendente = 0;
            if (totalDouble > 0.0) {
                pctPago = (int) Math.round((pagoDouble / totalDouble) * 100.0);
                pctPendente = 100 - pctPago;
            }

            int areaDonutW = (int) (w * 0.46);
            int diametro = Math.max(80, Math.min(areaDonutW - 24, h - 18));
            int cx = areaDonutW / 2;
            int cy = h / 2;
            int dx = cx - diametro / 2;
            int dy = cy - diametro / 2;

            if (totalDouble <= 0.0) {
                g2.setColor(new Color(230, 236, 233));
                g2.fill(new Ellipse2D.Double(dx, dy, diametro, diametro));
            } else {
                double anguloPago = (pagoDouble / totalDouble) * 360.0;
                double anguloPendente = 360.0 - anguloPago;

                g2.setColor(VERDE_ESCURO);
                g2.fill(new Arc2D.Double(dx, dy, diametro, diametro, 90.0, -anguloPago, Arc2D.PIE));

                if (anguloPendente > 0.01) {
                    g2.setColor(VERDE_CLARO_DONUT);
                    g2.fill(new Arc2D.Double(dx, dy, diametro, diametro, 90.0 - anguloPago, -anguloPendente, Arc2D.PIE));
                }
            }

            // Miolo branco do donut
            int diametroInterno = (int) (diametro * 0.62);
            int ix = cx - diametroInterno / 2;
            int iy = cy - diametroInterno / 2;
            g2.setColor(Color.WHITE);
            g2.fill(new Ellipse2D.Double(ix, iy, diametroInterno, diametroInterno));

            // Texto central do donut ("Total do mês" + valor)
            String lblSub = "Total do mês";
            String lblTotal = formatarMoeda(total);

            Font fontSub = new Font("Segoe UI", Font.PLAIN, 11);
            g2.setFont(fontSub);
            FontMetrics fmSub = g2.getFontMetrics();

            int fontSizeTotal = 15;
            Font fontTotal = new Font("Segoe UI", Font.BOLD, fontSizeTotal);
            FontMetrics fmTotal = g2.getFontMetrics(fontTotal);
            int larguraMaxMiolo = diametroInterno - 14;
            while (fmTotal.stringWidth(lblTotal) > larguraMaxMiolo && fontSizeTotal > 10) {
                fontSizeTotal--;
                fontTotal = new Font("Segoe UI", Font.BOLD, fontSizeTotal);
                fmTotal = g2.getFontMetrics(fontTotal);
            }

            g2.setColor(TEXTO_SECUNDARIO);
            g2.setFont(fontSub);
            g2.drawString(lblSub, cx - fmSub.stringWidth(lblSub) / 2, cy - 4);

            g2.setColor(TEXTO_TITULO);
            g2.setFont(fontTotal);
            g2.drawString(lblTotal, cx - fmTotal.stringWidth(lblTotal) / 2, cy + fmTotal.getAscent() + 2);

            // Legenda detalhada à direita
            int legX = areaDonutW + 12;
            int legRight = w - 12;
            int bloco1Y = cy - 34;
            int bloco2Y = cy + 20;

            desenharItemLegendaDonut(g2, legX, legRight, bloco1Y, VERDE_ESCURO, "Pago", formatarMoeda(valorPago), pctPago + "%");

            g2.setColor(DIVISORIA_COR);
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(legX + 18, cy + 2, legRight, cy + 2);

            desenharItemLegendaDonut(g2, legX, legRight, bloco2Y, VERDE_CLARO_DONUT, "Pendente", formatarMoeda(valorPendente), pctPendente + "%");

            g2.dispose();
        }

        private void desenharItemLegendaDonut(Graphics2D g2, int x, int right, int y, Color cor, String titulo, String valor, String pct) {
            g2.setColor(cor);
            g2.fillOval(x, y - 9, 10, 10);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.setColor(TEXTO_SECUNDARIO);
            g2.drawString(titulo, x + 18, y);

            Font fontVal = new Font("Segoe UI", Font.BOLD, 13);
            g2.setFont(fontVal);
            g2.setColor(TEXTO_TITULO);
            g2.drawString(valor, x + 18, y + 20);

            Font fontPct = new Font("Segoe UI", Font.PLAIN, 12);
            g2.setFont(fontPct);
            FontMetrics fmPct = g2.getFontMetrics();
            g2.setColor(TEXTO_SECUNDARIO);
            g2.drawString(pct, right - fmPct.stringWidth(pct), y + 20);
        }
    }

    // =========================================================================
    // GRÁFICO 2: EVOLUÇÃO DO FATURAMENTO (LINHA + ÁREA + BADGE)
    // =========================================================================
    public static class EvolucaoFaturamentoCard extends BaseGraficoCard {

        private List<String> meses = Collections.emptyList();
        private List<BigDecimal> valores = Collections.emptyList();
        private int indiceHover = -1;
        private final JPanel canvas;

        public EvolucaoFaturamentoCard(Runnable onRefresh) {
            super("Evolução do faturamento", TipoIcone.FATURAMENTO, onRefresh);
            this.canvas = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    desenharLinha((Graphics2D) g);
                }
            };
            this.canvas.setOpaque(false);

            this.canvas.addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    atualizarHover(e.getX());
                }
            });
            this.canvas.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    if (indiceHover != -1) {
                        indiceHover = -1;
                        canvas.repaint();
                    }
                }
            });

            add(canvas, BorderLayout.CENTER);
        }

        @Override
        public void atualizarDados(PainelDashboardDTO dados) {
            if (dados != null) {
                this.meses = dados.getRotulosMeses();
                this.valores = dados.getFaturamentoMensal();
            }
            canvas.repaint();
        }

        private void atualizarHover(int mouseX) {
            int n = meses.size();
            if (n <= 1) {
                return;
            }
            int padLeft = 66;
            int padRight = 24;
            int plotW = canvas.getWidth() - padLeft - padRight;
            if (plotW <= 0) {
                return;
            }
            double stepX = (double) plotW / (n - 1);
            int maisProximo = -1;
            double menorDist = 28.0;
            for (int i = 0; i < n; i++) {
                double px = padLeft + i * stepX;
                double d = Math.abs(mouseX - px);
                if (d < menorDist) {
                    menorDist = d;
                    maisProximo = i;
                }
            }
            if (maisProximo != indiceHover) {
                indiceHover = maisProximo;
                canvas.repaint();
            }
        }

        private void desenharLinha(Graphics2D gOrig) {
            Graphics2D g2 = (Graphics2D) gOrig.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = canvas.getWidth();
            int h = canvas.getHeight();
            if (w <= 80 || h <= 60) {
                g2.dispose();
                return;
            }

            int padLeft = 66;
            int padRight = 24;
            int padTop = 26;
            int padBottom = 28;
            int plotW = w - padLeft - padRight;
            int plotH = h - padTop - padBottom;

            double maxVal = 0.0;
            for (BigDecimal v : valores) {
                if (v != null && v.doubleValue() > maxVal) {
                    maxVal = v.doubleValue();
                }
            }

            int divisoes = 4;
            double passo = calcularPassoBonito(maxVal <= 0 ? 4000.0 : maxVal * 1.15, divisoes, 500.0);
            double eixoMax = passo * divisoes;

            Font fontEixo = new Font("Segoe UI", Font.PLAIN, 11);
            g2.setFont(fontEixo);
            FontMetrics fmEixo = g2.getFontMetrics();

            for (int i = 0; i <= divisoes; i++) {
                double valorLinha = passo * i;
                int y = padTop + plotH - (int) Math.round((valorLinha / eixoMax) * plotH);
                g2.setColor(GRADE_COR);
                g2.setStroke(new BasicStroke(1f));
                g2.drawLine(padLeft, y, w - padRight, y);

                String textoY = formatarMoedaInteira(valorLinha);
                g2.setColor(TEXTO_SECUNDARIO);
                g2.drawString(textoY, padLeft - fmEixo.stringWidth(textoY) - 10, y + 4);
            }

            int n = meses.size();
            if (n == 0 || valores.size() != n) {
                g2.dispose();
                return;
            }

            double[] xs = new double[n];
            double[] ys = new double[n];
            double stepX = n > 1 ? (double) plotW / (n - 1) : 0;

            for (int i = 0; i < n; i++) {
                double v = valores.get(i) != null ? valores.get(i).doubleValue() : 0.0;
                xs[i] = n > 1 ? (padLeft + i * stepX) : (padLeft + plotW / 2.0);
                ys[i] = padTop + plotH - (v / eixoMax) * plotH;

                String mes = meses.get(i);
                g2.setColor(TEXTO_SECUNDARIO);
                g2.setFont(fontEixo);
                g2.drawString(mes, (int) Math.round(xs[i]) - fmEixo.stringWidth(mes) / 2, h - 8);
            }

            // Área com gradiente suave sob a linha
            if (n > 1) {
                Path2D area = new Path2D.Double();
                area.moveTo(xs[0], padTop + plotH);
                for (int i = 0; i < n; i++) {
                    area.lineTo(xs[i], ys[i]);
                }
                area.lineTo(xs[n - 1], padTop + plotH);
                area.closePath();

                g2.setPaint(new GradientPaint(
                        0, padTop, new Color(59, 117, 90, 42),
                        0, padTop + plotH, new Color(59, 117, 90, 0)
                ));
                g2.fill(area);

                Path2D linha = new Path2D.Double();
                linha.moveTo(xs[0], ys[0]);
                for (int i = 1; i < n; i++) {
                    linha.lineTo(xs[i], ys[i]);
                }
                g2.setColor(VERDE_ESCURO);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(linha);
            }

            int destaque = (indiceHover >= 0 && indiceHover < n) ? indiceHover : (n - 1);

            for (int i = 0; i < n; i++) {
                double r = (i == destaque) ? 5.0 : 3.8;
                g2.setColor(Color.WHITE);
                g2.fill(new Ellipse2D.Double(xs[i] - r - 1.5, ys[i] - r - 1.5, (r + 1.5) * 2, (r + 1.5) * 2));
                g2.setColor(VERDE_ESCURO);
                g2.fill(new Ellipse2D.Double(xs[i] - r, ys[i] - r, r * 2, r * 2));
            }

            // Badge em destaque sobre o último mês (ou mês selecionado pelo cursor)
            BigDecimal valDestaque = valores.get(destaque) != null ? valores.get(destaque) : BigDecimal.ZERO;
            String textoBadge = valDestaque.stripTrailingZeros().scale() <= 0
                    ? formatarMoedaInteira(valDestaque.doubleValue())
                    : formatarMoeda(valDestaque);

            Font fontBadge = new Font("Segoe UI", Font.BOLD, 11);
            g2.setFont(fontBadge);
            FontMetrics fmBadge = g2.getFontMetrics();
            int bw = fmBadge.stringWidth(textoBadge) + 16;
            int bh = 22;

            int bx = (int) Math.round(xs[destaque]) - bw / 2;
            bx = Math.max(padLeft, Math.min(w - padRight - bw + 8, bx));
            int by = (int) Math.round(ys[destaque]) - bh - 12;
            if (by < 2) {
                by = 2;
            }

            g2.setColor(VERDE_ESCURO);
            g2.fill(new RoundRectangle2D.Double(bx, by, bw, bh, 8, 8));
            g2.setColor(Color.WHITE);
            g2.drawString(textoBadge, bx + 8, by + 15);

            g2.dispose();
        }
    }

    // =========================================================================
    // GRÁFICO 3: NOVOS PACIENTES CADASTRADOS (BARRAS VERTICAIS)
    // =========================================================================
    public static class NovosPacientesCard extends BaseGraficoCard {

        private List<String> meses = Collections.emptyList();
        private List<Integer> quantidades = Collections.emptyList();
        private int indiceHover = -1;
        private final JPanel canvas;

        public NovosPacientesCard(Runnable onRefresh) {
            super("Novos pacientes cadastrados", TipoIcone.PACIENTES, onRefresh);
            this.canvas = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    desenharBarras((Graphics2D) g);
                }
            };
            this.canvas.setOpaque(false);

            this.canvas.addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    atualizarHover(e.getX());
                }
            });
            this.canvas.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    if (indiceHover != -1) {
                        indiceHover = -1;
                        canvas.setToolTipText(null);
                        canvas.repaint();
                    }
                }
            });

            add(canvas, BorderLayout.CENTER);
        }

        @Override
        public void atualizarDados(PainelDashboardDTO dados) {
            if (dados != null) {
                this.meses = dados.getRotulosMeses();
                this.quantidades = dados.getNovosPacientesMensal();
            }
            canvas.repaint();
        }

        private void atualizarHover(int mouseX) {
            int n = meses.size();
            if (n == 0) {
                return;
            }
            int padLeft = 36;
            int padRight = 16;
            int plotW = canvas.getWidth() - padLeft - padRight;
            if (plotW <= 0) {
                return;
            }
            double slotW = (double) plotW / n;
            int idx = (int) ((mouseX - padLeft) / slotW);
            if (idx < 0 || idx >= n) {
                idx = -1;
            }
            if (idx != indiceHover) {
                indiceHover = idx;
                if (idx >= 0 && idx < quantidades.size()) {
                    int q = quantidades.get(idx);
                    canvas.setToolTipText(meses.get(idx) + ": " + q + (q == 1 ? " novo paciente" : " novos pacientes"));
                } else {
                    canvas.setToolTipText(null);
                }
                canvas.repaint();
            }
        }

        private void desenharBarras(Graphics2D gOrig) {
            Graphics2D g2 = (Graphics2D) gOrig.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = canvas.getWidth();
            int h = canvas.getHeight();
            if (w <= 60 || h <= 60) {
                g2.dispose();
                return;
            }

            int padLeft = 36;
            int padRight = 16;
            int padTop = 22;
            int padBottom = 28;
            int plotW = w - padLeft - padRight;
            int plotH = h - padTop - padBottom;

            int maxQtd = 0;
            for (Integer q : quantidades) {
                if (q != null && q > maxQtd) {
                    maxQtd = q;
                }
            }

            int divisoes = 4;
            int passoInt = (int) Math.ceil(Math.max(1.0, (maxQtd <= 0 ? 12.0 : maxQtd * 1.15) / divisoes));
            if (passoInt > 3 && passoInt % 2 != 0) {
                passoInt++;
            }
            int eixoMax = passoInt * divisoes;

            Font fontEixo = new Font("Segoe UI", Font.PLAIN, 11);
            g2.setFont(fontEixo);
            FontMetrics fmEixo = g2.getFontMetrics();

            for (int i = 0; i <= divisoes; i++) {
                int valorLinha = passoInt * i;
                int y = padTop + plotH - (int) Math.round(((double) valorLinha / eixoMax) * plotH);
                g2.setColor(GRADE_COR);
                g2.setStroke(new BasicStroke(1f));
                g2.drawLine(padLeft, y, w - padRight, y);

                String textoY = String.valueOf(valorLinha);
                g2.setColor(TEXTO_SECUNDARIO);
                g2.drawString(textoY, padLeft - fmEixo.stringWidth(textoY) - 10, y + 4);
            }

            int n = meses.size();
            if (n == 0 || quantidades.size() != n) {
                g2.dispose();
                return;
            }

            double slotW = (double) plotW / n;
            double barW = Math.min(34.0, Math.max(14.0, slotW * 0.44));
            Font fontVal = new Font("Segoe UI", Font.BOLD, 11);
            FontMetrics fmVal = g2.getFontMetrics(fontVal);

            for (int i = 0; i < n; i++) {
                int qtd = quantidades.get(i) != null ? quantidades.get(i) : 0;
                double cx = padLeft + slotW * i + slotW / 2.0;
                double barH = ((double) qtd / eixoMax) * plotH;
                double bx = cx - barW / 2.0;
                double by = padTop + plotH - barH;

                if (qtd > 0) {
                    g2.setColor(i == indiceHover ? VERDE_ESCURO : VERDE_MEDIO);
                    g2.fill(criarBarraTopoArredondado(bx, by, barW, barH, 6.0));
                }

                String txtVal = String.valueOf(qtd);
                g2.setFont(fontVal);
                g2.setColor(TEXTO_VALOR);
                g2.drawString(txtVal, (int) Math.round(cx) - fmVal.stringWidth(txtVal) / 2, (int) Math.round(by) - 6);

                String mes = meses.get(i);
                g2.setFont(fontEixo);
                g2.setColor(TEXTO_SECUNDARIO);
                g2.drawString(mes, (int) Math.round(cx) - fmEixo.stringWidth(mes) / 2, h - 8);
            }

            g2.dispose();
        }
    }

    // =========================================================================
    // GRÁFICO 4: TAXA DE FALTAS E CANCELAMENTOS (BARRAS AGRUPADAS %)
    // =========================================================================
    public static class TaxaFaltasCancelamentosCard extends BaseGraficoCard {

        private List<String> meses = Collections.emptyList();
        private List<Double> taxasFaltas = Collections.emptyList();
        private List<Double> taxasCancelamentos = Collections.emptyList();
        private List<Integer> totalAgendamentos = Collections.emptyList();
        private List<Integer> totalFaltas = Collections.emptyList();
        private List<Integer> totalCancelamentos = Collections.emptyList();
        private int indiceHover = -1;
        private final JPanel canvas;

        public TaxaFaltasCancelamentosCard(Runnable onRefresh) {
            super("Taxa de faltas e cancelamentos", TipoIcone.AGENDA, onRefresh);

            //2026-12-28 Guilherme: Legenda inline de Faltas e Cancelamentos no cabeçalho do gráfico
            JPanel legenda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            legenda.setOpaque(false);
            legenda.add(criarItemLegenda(VERDE_ESCURO, "Faltas"));
            legenda.add(criarItemLegenda(VERDE_CLARO_BARRA, "Cancelamentos"));
            headerRightPanel.add(legenda, 0);

            this.canvas = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    desenharBarrasAgrupadas((Graphics2D) g);
                }
            };
            this.canvas.setOpaque(false);

            this.canvas.addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    atualizarHover(e.getX());
                }
            });
            this.canvas.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    if (indiceHover != -1) {
                        indiceHover = -1;
                        canvas.setToolTipText(null);
                        canvas.repaint();
                    }
                }
            });

            add(canvas, BorderLayout.CENTER);
        }

        private JPanel criarItemLegenda(Color cor, String texto) {
            JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
            item.setOpaque(false);

            JPanel bolinha = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(cor);
                    g2.fillOval(0, 2, 8, 8);
                    g2.dispose();
                }
            };
            bolinha.setOpaque(false);
            bolinha.setPreferredSize(new Dimension(9, 12));

            JLabel lbl = new JLabel(texto);
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            lbl.setForeground(TEXTO_SECUNDARIO);

            item.add(bolinha);
            item.add(lbl);
            return item;
        }

        @Override
        public void atualizarDados(PainelDashboardDTO dados) {
            if (dados != null) {
                this.meses = dados.getRotulosMeses();
                this.taxasFaltas = dados.getTaxaFaltasMensal();
                this.taxasCancelamentos = dados.getTaxaCancelamentosMensal();
                this.totalAgendamentos = dados.getTotalAgendamentosMensal();
                this.totalFaltas = dados.getTotalFaltasMensal();
                this.totalCancelamentos = dados.getTotalCancelamentosMensal();
            }
            canvas.repaint();
        }

        private void atualizarHover(int mouseX) {
            int n = meses.size();
            if (n == 0) {
                return;
            }
            int padLeft = 42;
            int padRight = 14;
            int plotW = canvas.getWidth() - padLeft - padRight;
            if (plotW <= 0) {
                return;
            }
            double slotW = (double) plotW / n;
            int idx = (int) ((mouseX - padLeft) / slotW);
            if (idx < 0 || idx >= n) {
                idx = -1;
            }
            if (idx != indiceHover) {
                indiceHover = idx;
                if (idx >= 0 && idx < totalAgendamentos.size()) {
                    int tot = totalAgendamentos.get(idx);
                    int f = totalFaltas.get(idx);
                    int c = totalCancelamentos.get(idx);
                    int pf = (int) Math.round(taxasFaltas.get(idx));
                    int pc = (int) Math.round(taxasCancelamentos.get(idx));
                    canvas.setToolTipText(meses.get(idx) + ": " + f + " falta(s) (" + pf + "%) | "
                            + c + " cancelamento(s) (" + pc + "%) de " + tot + " agendamento(s)");
                } else {
                    canvas.setToolTipText(null);
                }
                canvas.repaint();
            }
        }

        private void desenharBarrasAgrupadas(Graphics2D gOrig) {
            Graphics2D g2 = (Graphics2D) gOrig.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = canvas.getWidth();
            int h = canvas.getHeight();
            if (w <= 60 || h <= 60) {
                g2.dispose();
                return;
            }

            int padLeft = 42;
            int padRight = 14;
            int padTop = 22;
            int padBottom = 28;
            int plotW = w - padLeft - padRight;
            int plotH = h - padTop - padBottom;

            double maxPct = 0.0;
            for (Double d : taxasFaltas) {
                if (d != null && d > maxPct) {
                    maxPct = d;
                }
            }
            for (Double d : taxasCancelamentos) {
                if (d != null && d > maxPct) {
                    maxPct = d;
                }
            }

            int divisoes = 4;
            double eixoMax = 20.0;
            if (maxPct > 20.0) {
                double passo = calcularPassoBonito(Math.min(100.0, maxPct * 1.15), divisoes, 5.0);
                eixoMax = Math.min(100.0, passo * divisoes);
                if (eixoMax < maxPct) {
                    eixoMax = 100.0;
                }
            }
            double passoPct = eixoMax / divisoes;

            Font fontEixo = new Font("Segoe UI", Font.PLAIN, 11);
            g2.setFont(fontEixo);
            FontMetrics fmEixo = g2.getFontMetrics();

            for (int i = 0; i <= divisoes; i++) {
                double valorLinha = passoPct * i;
                int y = padTop + plotH - (int) Math.round((valorLinha / eixoMax) * plotH);
                g2.setColor(GRADE_COR);
                g2.setStroke(new BasicStroke(1f));
                g2.drawLine(padLeft, y, w - padRight, y);

                String textoY = Math.round(valorLinha) + "%";
                g2.setColor(TEXTO_SECUNDARIO);
                g2.drawString(textoY, padLeft - fmEixo.stringWidth(textoY) - 8, y + 4);
            }

            int n = meses.size();
            if (n == 0 || taxasFaltas.size() != n || taxasCancelamentos.size() != n) {
                g2.dispose();
                return;
            }

            double slotW = (double) plotW / n;
            double gapEntreBarras = 4.0;
            double barW = Math.min(20.0, Math.max(10.0, (slotW * 0.56 - gapEntreBarras) / 2.0));
            Font fontVal = new Font("Segoe UI", Font.PLAIN, 10);
            FontMetrics fmVal = g2.getFontMetrics(fontVal);

            for (int i = 0; i < n; i++) {
                double tf = taxasFaltas.get(i) != null ? taxasFaltas.get(i) : 0.0;
                double tc = taxasCancelamentos.get(i) != null ? taxasCancelamentos.get(i) : 0.0;

                double cx = padLeft + slotW * i + slotW / 2.0;
                double xFalta = cx - gapEntreBarras / 2.0 - barW;
                double xCanc = cx + gapEntreBarras / 2.0;

                double hFalta = Math.min(plotH, (tf / eixoMax) * plotH);
                double hCanc = Math.min(plotH, (tc / eixoMax) * plotH);

                double yFalta = padTop + plotH - hFalta;
                double yCanc = padTop + plotH - hCanc;

                if (tf > 0.0) {
                    g2.setColor(VERDE_ESCURO);
                    g2.fill(criarBarraTopoArredondado(xFalta, yFalta, barW, hFalta, 5.0));
                }
                if (tc > 0.0) {
                    g2.setColor(VERDE_CLARO_BARRA);
                    g2.fill(criarBarraTopoArredondado(xCanc, yCanc, barW, hCanc, 5.0));
                }

                g2.setFont(fontVal);
                g2.setColor(TEXTO_VALOR);
                String txtF = Math.round(tf) + "%";
                String txtC = Math.round(tc) + "%";
                g2.drawString(txtF, (int) Math.round(xFalta + barW / 2.0) - fmVal.stringWidth(txtF) / 2, (int) Math.round(yFalta) - 5);
                g2.drawString(txtC, (int) Math.round(xCanc + barW / 2.0) - fmVal.stringWidth(txtC) / 2, (int) Math.round(yCanc) - 5);

                String mes = meses.get(i);
                g2.setFont(fontEixo);
                g2.setColor(TEXTO_SECUNDARIO);
                g2.drawString(mes, (int) Math.round(cx) - fmEixo.stringWidth(mes) / 2, h - 8);
            }

            g2.dispose();
        }
    }
}
