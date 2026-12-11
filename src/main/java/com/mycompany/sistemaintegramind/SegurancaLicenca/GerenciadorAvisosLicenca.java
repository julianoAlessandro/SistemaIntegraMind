package com.mycompany.sistemaintegramind.SegurancaLicenca;

import com.mycompany.sistemaintegramind.View.Avisos.ExpiraLicenca15DiasView;
import com.mycompany.sistemaintegramind.View.Avisos.ExpiraLicenca10DiasView;
import com.mycompany.sistemaintegramind.View.Avisos.ExpiraLicenca5DiasView;
import com.mycompany.sistemaintegramind.View.Avisos.ExpiraLicenca1DiaView;
import com.mycompany.sistemaintegramind.View.Avisos.LicencaExpirouView;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.prefs.Preferences;
import javax.swing.JFrame;
import javax.swing.Timer;

public class GerenciadorAvisosLicenca {

    //2026-11-28 Juliano: Armazena os horários das notificações
    private final Preferences preferencias = Preferences.userNodeForPackage(GerenciadorAvisosLicenca.class);

    private final LicencaService service;
    private final Licenca licenca;

    private Timer timerAvisos;

    //2026-11-28 Juliano: Controla a janela de aviso aberta
    private JFrame avisoAtual;

    //2026-11-28 Juliano: Verifica a cada minuto
    private static final int INTERVALO_VERIFICACAO = 45 * 1000;

    public GerenciadorAvisosLicenca(LicencaService service, Licenca licenca) {
        this.service = service;
        this.licenca = licenca;
    }

    public void iniciar() {

        if (timerAvisos != null && timerAvisos.isRunning()) {
            return;
        }

        //2026-11-28 Juliano: Verifica imediatamente
        verificarAviso();

        //2026-11-28 Juliano: Continua verificando a licença
        timerAvisos = new Timer(INTERVALO_VERIFICACAO, e -> verificarAviso());

        timerAvisos.start();
    }

    //2026-11-28 Juliano: Verifica os avisos somente nos dias definidos
    private void verificarAviso() {

        if (licenca == null) {
            return;
        }

        //2026-11-28 Juliano: Calcular a quantidade de dias restantes para acabar a licença
        long diasRestantes = service.calcularDiasRestantes(licenca);
        System.out.println("DIAS restantes ---> " + diasRestantes);
        
      

        String chave;

        long intervalo;

        if (diasRestantes == 15) {

            chave = "aviso_15_dias";
            intervalo = 4L * 60 * 60 * 1000;

        } else if (diasRestantes == 10) {

            chave = "aviso_10_dias";
            intervalo = 2L * 60 * 60 * 1000;

        } else if (diasRestantes == 5) {

            chave = "aviso_5_dias";
            intervalo = 60L * 60 * 1000;

        } else if (diasRestantes == 1) {

            chave = "aviso_1_dia";
            intervalo = 20L * 60 *  1000;

        } else {
            return;
        }

        //2026-11-28 Juliano: Separa o controle de cada licença
        chave = chave + "_" + licenca.getDataVencimento().toString();

        //2026-11-28 Juliano: Recupera o horário da última exibição
        long ultimaExibicao = preferencias.getLong(chave, 0L);

        long agora = System.currentTimeMillis();

        // 2026-11-28 Juliano: Evita abrir várias janelas simultaneamente
        if (avisoAtual != null && avisoAtual.isDisplayable()) {
            return;
        }

        if (ultimaExibicao == 0L || agora - ultimaExibicao >= intervalo) {

            System.out.println("CHEGOU A HORA DE EXIBIR O AVISO!");

            exibirAviso(chave, agora, diasRestantes);

        } else {

            System.out.println("AINDA NAO CHEGOU A HORA DO AVISO!");
        }
    }

    //2026-11-28 Juliano: Exibe a tela correspondente
    private void exibirAviso(String chave, long agora, long diasRestantes) {
        System.out.println("ENTROU NO METODO EXIBIR AVISO!");

        JFrame telaAviso;

        if (diasRestantes == 15) {

            telaAviso = new ExpiraLicenca15DiasView();

        } else if (diasRestantes == 10) {

            telaAviso = new ExpiraLicenca10DiasView();

        } else if (diasRestantes == 5) {

            telaAviso = new ExpiraLicenca5DiasView();

        } else if (diasRestantes == 1) {

            telaAviso = new ExpiraLicenca1DiaView();

        } else if (diasRestantes <= 0) {

            telaAviso = new LicencaExpirouView();

        } else {
            return;
        }

        telaAviso.setLocationRelativeTo(null);
        telaAviso.setVisible(true);

        avisoAtual = telaAviso;

        telaAviso.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                avisoAtual = null;
            }
        });

        telaAviso.setLocationRelativeTo(null);

        System.out.println("ABRINDO A JANELA DE AVISO!");

        telaAviso.setVisible(true);

        //2026-11-28 Juliano: Registra o horário da exibição
        preferencias.putLong(chave, agora);

        try {
            preferencias.flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //2026-11-28 Juliano: Interrompe as verificações
    public void parar() {

        if (timerAvisos != null) {
            timerAvisos.stop();
            timerAvisos = null;
        }
    }
}
