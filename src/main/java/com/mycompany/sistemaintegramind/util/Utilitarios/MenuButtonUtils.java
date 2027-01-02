package com.mycompany.sistemaintegramind.util.Utilitarios;

import java.awt.Color;
import java.awt.Cursor;
import java.net.URL;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;

public class MenuButtonUtils {

    //2026-12-30 Guilherme: Cores e cache de ícones para evitar recarregamento de disco e travamentos ao trocar de aba
    private static final Color VERDE_TEMA = new Color(0, 102, 51); // Verde escuro (#006633)
    private static final Color BRANCO = Color.WHITE;
    private static final Map<String, ImageIcon> CACHE_ICONES = new ConcurrentHashMap<>();

    //2026-12-30 Guilherme: Carrega cada ícone do classpath uma única vez e reutiliza a instância em memória
    private static ImageIcon obterIconeEmCache(String caminhoIcone) {
        if (caminhoIcone == null || caminhoIcone.isEmpty()) {
            return null;
        }
        ImageIcon emCache = CACHE_ICONES.get(caminhoIcone);
        if (emCache != null) {
            return emCache;
        }
        try {
            // Remove a barra inicial caso exista para usar com o ContextClassLoader
            String path = caminhoIcone.startsWith("/") ? caminhoIcone.substring(1) : caminhoIcone;
            URL imgURL = Thread.currentThread().getContextClassLoader().getResource(path);
            if (imgURL != null) {
                ImageIcon carregado = new ImageIcon(imgURL);
                CACHE_ICONES.put(caminhoIcone, carregado);
                return carregado;
            } else {
                System.err.println("ÍCONE NÃO ENCONTRADO NO CAMINHO: " + caminhoIcone);
            }
        } catch (Exception e) {
            System.err.println("Erro ao carregar ícone: " + caminhoIcone + " | " + e.getMessage());
        }
        return null;
    }

    public static void selecionarMenu(JButton botaoClicado, JButton[] botoes, String[] iconesBrancos, String[] iconesVerdes) {

        for (int i = 0; i < botoes.length; i++) {
            JButton btn = botoes[i];
            if (btn == null) {
                continue;
            }
            boolean isAtivo = (btn == botaoClicado);

            // Seleciona o caminho correto de acordo com o estado do botão
            String caminhoIcone = isAtivo ? iconesBrancos[i] : iconesVerdes[i];

            Color novoFundo = isAtivo ? VERDE_TEMA : BRANCO;
            Color novoTexto = isAtivo ? BRANCO : VERDE_TEMA;

            //2026-12-30 Guilherme: Só atualiza propriedades que realmente mudaram para evitar relayout desnecessário
            boolean precisouLayout = false;

            if (!novoFundo.equals(btn.getBackground())) {
                btn.setBackground(novoFundo);
            }
            if (!novoTexto.equals(btn.getForeground())) {
                btn.setForeground(novoTexto);
            }

            Icon iconeAnterior = btn.getIcon();
            ImageIcon novoIcone = obterIconeEmCache(caminhoIcone);
            if (novoIcone != null && novoIcone != iconeAnterior) {
                btn.setIcon(novoIcone);
                if (iconeAnterior == null) {
                    precisouLayout = true;
                }
            }

            //2027-01-02 Guilherme: Garante cursor pointer (mãozinha) nos botões de navegação lateral
            if (btn.getCursor() == null || btn.getCursor().getType() != Cursor.HAND_CURSOR) {
                btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            // Força a renderização correta das cores e estilos no Swing
            if (!btn.isOpaque()) {
                btn.setOpaque(true);
            }
            if (!btn.isContentAreaFilled()) {
                btn.setContentAreaFilled(true);
            }
            if (btn.isBorderPainted()) {
                btn.setBorderPainted(false); // Remove a borda padrão se necessário
            }

            if (precisouLayout) {
                btn.revalidate();
            }
            btn.repaint();
        }
    }
}
