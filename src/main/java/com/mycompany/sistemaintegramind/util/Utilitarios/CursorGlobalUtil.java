package com.mycompany.sistemaintegramind.util.Utilitarios;

import java.awt.AWTEvent;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.ContainerEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.WindowEvent;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.AbstractButton;
import javax.swing.JComboBox;
import javax.swing.JLayeredPane;
import javax.swing.JOptionPane;
import javax.swing.JRootPane;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTree;
import javax.swing.JViewport;
import javax.swing.text.JTextComponent;

//2027-01-02 Guilherme: Utilitário global que garante cursor pointer (HAND_CURSOR) em botões e itens clicáveis do sistema
public final class CursorGlobalUtil {

    private static final AtomicBoolean INSTALADO = new AtomicBoolean(false);
    private static final Cursor HAND_CURSOR = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);

    private CursorGlobalUtil() {
    }

    //2027-01-02 Guilherme: Registra listener global no Toolkit (idempotente) para aplicar cursor pointer em todas as telas
    public static void instalar() {
        if (!INSTALADO.compareAndSet(false, true)) {
            return;
        }
        try {
            Toolkit.getDefaultToolkit().addAWTEventListener(event -> {
                if (event instanceof WindowEvent) {
                    WindowEvent we = (WindowEvent) event;
                    if (we.getID() == WindowEvent.WINDOW_OPENED && we.getWindow() != null) {
                        aplicarEmArvore(we.getWindow());
                    }
                } else if (event instanceof ContainerEvent) {
                    ContainerEvent ce = (ContainerEvent) event;
                    if (ce.getID() == ContainerEvent.COMPONENT_ADDED && ce.getChild() != null) {
                        aplicarEmArvore(ce.getChild());
                    }
                } else if (event instanceof MouseEvent) {
                    MouseEvent me = (MouseEvent) event;
                    if (me.getID() == MouseEvent.MOUSE_ENTERED) {
                        Component c = me.getComponent();
                        if (c != null) {
                            aplicarSeClicavel(c);
                        }
                    }
                }
            }, AWTEvent.WINDOW_EVENT_MASK | AWTEvent.CONTAINER_EVENT_MASK | AWTEvent.MOUSE_EVENT_MASK);

            for (Window w : Window.getWindows()) {
                if (w != null && w.isDisplayable()) {
                    aplicarEmArvore(w);
                }
            }
        } catch (Exception ignored) {
        }
    }

    //2027-01-02 Guilherme: Percorre recursivamente uma árvore de componentes aplicando cursor pointer nos elementos clicáveis
    public static void aplicarEmArvore(Component root) {
        if (root == null) {
            return;
        }
        aplicarSeClicavel(root);
        if (root instanceof Container) {
            Component[] children = ((Container) root).getComponents();
            for (Component child : children) {
                aplicarEmArvore(child);
            }
        }
    }

    private static void aplicarSeClicavel(Component c) {
        if (deveUsarCursorHand(c)) {
            c.setCursor(HAND_CURSOR);
        }
    }

    private static boolean deveUsarCursorHand(Component c) {
        if (c == null || !c.isEnabled()) {
            return false;
        }
        //2027-01-02 Guilherme: Preserva cursores customizados (TEXT_CURSOR, WAIT_CURSOR, redimensionamento etc.)
        if (c.isCursorSet()) {
            Cursor atual = c.getCursor();
            if (atual != null && atual.getType() != Cursor.DEFAULT_CURSOR) {
                return false;
            }
        }
        if (c instanceof JTextComponent
                || c instanceof JScrollBar
                || c instanceof JViewport
                || c instanceof JScrollPane
                || c instanceof JTable
                || c instanceof JTree
                || c instanceof JSplitPane
                || c instanceof JRootPane
                || c instanceof JLayeredPane
                || c instanceof JOptionPane
                || c instanceof Window) {
            return false;
        }
        if (c instanceof AbstractButton
                || c instanceof JComboBox
                || c instanceof JTabbedPane
                || c instanceof JSlider) {
            return true;
        }
        return possuiMouseListenerDaAplicacao(c);
    }

    //2027-01-02 Guilherme: Identifica componentes customizados clicáveis (cards, labels, ícones) ignorando listeners internos de UI/Tooltip
    private static boolean possuiMouseListenerDaAplicacao(Component c) {
        MouseListener[] listeners = c.getMouseListeners();
        if (listeners == null || listeners.length == 0) {
            return false;
        }
        for (MouseListener ml : listeners) {
            if (ml == null) {
                continue;
            }
            String cls = ml.getClass().getName();
            if (cls.startsWith("javax.swing.")
                    || cls.startsWith("java.awt.")
                    || cls.startsWith("com.formdev.flatlaf.")
                    || cls.startsWith("sun.")) {
                continue;
            }
            return true;
        }
        return false;
    }
}
