
package com.mycompany.sistemaintegramind.SegurancaLicenca;

import com.mycompany.sistemaintegramind.SegurancaLicenca.ValidadorTokenRSA.DadosLicenca;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.prefs.Preferences;

public class LicencaService {

    private static final String CHAVE_ULTIMA_DATA =
            "ultima_data_confiavel";

    private static final String CHAVE_BLOQUEIO =
            "bloqueio_retrocesso";

    private final ValidadorTokenRSA validadorTokenRSA;
    private final Preferences preferencias;

    public LicencaService() {

        this.validadorTokenRSA = new ValidadorTokenRSA();

        this.preferencias =
                Preferences.userNodeForPackage(LicencaService.class);
    }

    /**
     * Verifica se o computador sofreu retrocesso de data.
     */
    private boolean verificarRelogio() {

        try {

            LocalDate hoje = LocalDate.now();

            long ultimaData =
                    preferencias.getLong(CHAVE_ULTIMA_DATA, -1);

            boolean bloqueado =
                    preferencias.getBoolean(CHAVE_BLOQUEIO, false);

            System.out.println("===== VERIFICAÇÃO DO RELÓGIO =====");
            System.out.println("DATA ATUAL: " + hoje);
            System.out.println("ÚLTIMA DATA REGISTRADA: " + ultimaData);
            System.out.println("BLOQUEADO: " + bloqueado);

            if (bloqueado) {

                System.out.println("FALHA: sistema bloqueado por retrocesso.");

                return false;
            }

            if (ultimaData == -1) {

                preferencias.putLong(
                        CHAVE_ULTIMA_DATA,
                        hoje.toEpochDay()
                );

                preferencias.flush();

                System.out.println("PRIMEIRA EXECUÇÃO: DATA REGISTRADA.");

                return true;
            }

            LocalDate dataRegistrada =
                    LocalDate.ofEpochDay(ultimaData);

            if (hoje.isBefore(dataRegistrada)) {

                preferencias.putBoolean(CHAVE_BLOQUEIO, true);
                preferencias.flush();

                System.out.println("FALHA: RETROCESSO DETECTADO.");

                return false;
            }

            if (hoje.isAfter(dataRegistrada)) {

                preferencias.putLong(
                        CHAVE_ULTIMA_DATA,
                        hoje.toEpochDay()
                );

                preferencias.flush();

                System.out.println("DATA ATUALIZADA.");
            }

            return true;

        } catch (Exception e) {

            System.out.println("ERRO AO VERIFICAR RELÓGIO.");

            e.printStackTrace();

            return false;
        }
    }

    /**
     * Verifica a licença armazenada.
     */
    public boolean verificarLicenca(Licenca licenca) {

        System.out.println("===== VERIFICANDO LICENÇA =====");

        if (licenca == null) {

            System.out.println("FALHA: LICENÇA NÃO ENCONTRADA.");

            return false;
        }

        try {

            if (!verificarRelogio()) {

                System.out.println("FALHA: RELÓGIO NÃO AUTORIZADO.");

                return false;
            }

            if (!validadorTokenRSA.validarToken(licenca.getToken())) {

                System.out.println("FALHA: ASSINATURA RSA INVÁLIDA.");

                return false;
            }

            DadosLicenca dados =
                    validadorTokenRSA.extrairDadosToken(
                            licenca.getToken()
                    );

            if (!dados.clinicaId().equals(licenca.getClinicaId())) {

                System.out.println("FALHA: ID DA CLÍNICA DIFERENTE.");

                return false;
            }

            if (!dados.pagamentoId().equals(licenca.getPagamentoId())) {

                System.out.println("FALHA: ID DO PAGAMENTO DIFERENTE.");

                return false;
            }

            if (!dados.dataInicio().equals(licenca.getDataInicio())) {

                System.out.println("FALHA: DATA INICIAL DIFERENTE.");

                return false;
            }

            if (!dados.dataVencimento().equals(licenca.getDataVencimento())) {

                System.out.println("FALHA: VENCIMENTO DIFERENTE.");

                return false;
            }

            LocalDate hoje = LocalDate.now();

            System.out.println("DATA ATUAL: " + hoje);
            System.out.println("INÍCIO: " + dados.dataInicio());
            System.out.println("VENCIMENTO: " + dados.dataVencimento());

            if (hoje.isBefore(dados.dataInicio())) {

                System.out.println("FALHA: LICENÇA AINDA NÃO INICIOU.");

                return false;
            }

            if (hoje.isAfter(dados.dataVencimento())) {

                System.out.println("FALHA: LICENÇA EXPIRADA.");

                return false;
            }

            if (!"ATIVA".equals(licenca.getStatus())) {

                System.out.println("FALHA: STATUS DIFERENTE DE ATIVA.");

                return false;
            }

            System.out.println("LICENÇA VÁLIDA.");

            return true;

        } catch (Exception e) {

            System.out.println("ERRO AO VERIFICAR LICENÇA.");

            e.printStackTrace();

            return false;
        }
    }

    /**
     * Ativa ou revalida uma licença.
     */
    public boolean ativarLicenca(String token) {

        System.out.println("===== INICIANDO ATIVAÇÃO =====");

        try {

            if (token == null || token.trim().isEmpty()) {

                System.out.println("FALHA: TOKEN VAZIO.");

                return false;
            }

            token = token.trim();

            // 1. Validação RSA
            if (!validadorTokenRSA.validarToken(token)) {

                System.out.println("FALHA: ASSINATURA RSA INVÁLIDA.");

                return false;
            }

            System.out.println("SUCESSO: ASSINATURA RSA VÁLIDA.");

            // 2. Extração dos dados
            DadosLicenca dados =
                    validadorTokenRSA.extrairDadosToken(token);

            LocalDate hoje = LocalDate.now();

            System.out.println("DATA ATUAL: " + hoje);
            System.out.println("CLÍNICA ID: " + dados.clinicaId());
            System.out.println("PAGAMENTO ID: " + dados.pagamentoId());
            System.out.println("INÍCIO: " + dados.dataInicio());
            System.out.println("VENCIMENTO: " + dados.dataVencimento());

            // 3. Validação do período
            if (hoje.isBefore(dados.dataInicio())) {

                System.out.println("FALHA: LICENÇA AINDA NÃO INICIOU.");

                return false;
            }

            if (hoje.isAfter(dados.dataVencimento())) {

                System.out.println("FALHA: LICENÇA EXPIRADA.");

                return false;
            }

            System.out.println("DIAS RESTANTES: "
                    + ChronoUnit.DAYS.between(
                            hoje,
                            dados.dataVencimento()
                    ));

            // 4. Verificação da proteção de data
            long ultimaData =
                    preferencias.getLong(CHAVE_ULTIMA_DATA, -1);

            boolean bloqueado =
                    preferencias.getBoolean(CHAVE_BLOQUEIO, false);

            System.out.println("BLOQUEADO: " + bloqueado);
            System.out.println("ÚLTIMA DATA REGISTRADA: " + ultimaData);

            if (ultimaData != -1) {

                LocalDate dataRegistrada =
                        LocalDate.ofEpochDay(ultimaData);

                System.out.println("DATA REGISTRADA: " + dataRegistrada);

                if (hoje.isBefore(dataRegistrada)) {

                    preferencias.putBoolean(CHAVE_BLOQUEIO, true);
                    preferencias.flush();

                    System.out.println(
                            "FALHA: DATA ATUAL ANTERIOR À DATA REGISTRADA."
                    );

                    return false;
                }
            }

            // 5. Revalidação após retrocesso
            if (bloqueado) {

                System.out.println("REVALIDAÇÃO POR RETROCESSO.");

                if (ultimaData == -1) {

                    System.out.println("FALHA: DATA NÃO REGISTRADA.");

                    return false;
                }

                Licenca licencaAtual =
                        new LicencaRepository().buscarLicenca();

                System.out.println(
                        "LICENÇA ANTERIOR EXISTE: "
                        + (licencaAtual != null)
                );

                if (licencaAtual != null
                        && !Objects.equals(
                                licencaAtual.getToken(),
                                token)) {

                    System.out.println(
                            "FALHA: TOKEN DIFERENTE DO ANTERIOR."
                    );

                    return false;
                }
            }

            // 6. Preparação da licença
            Licenca licenca = new Licenca();

            licenca.setToken(token);
            licenca.setClinicaId(dados.clinicaId());
            licenca.setPagamentoId(dados.pagamentoId());
            licenca.setDataInicio(dados.dataInicio());
            licenca.setDataVencimento(dados.dataVencimento());
            licenca.setDataAtivacao(hoje);
            licenca.setStatus("ATIVA");

            // 7. Salvamento
            System.out.println("SALVANDO LICENÇA NO BANCO...");

            new LicencaRepository().salvarOuAtualizar(licenca);

            System.out.println("LICENÇA SALVA COM SUCESSO.");

            // 8. Atualização da proteção
            preferencias.putLong(
                    CHAVE_ULTIMA_DATA,
                    hoje.toEpochDay()
            );

            preferencias.putBoolean(CHAVE_BLOQUEIO, false);

            preferencias.flush();

            System.out.println("PROTEÇÃO DE DATA ATUALIZADA.");
            System.out.println("LICENÇA ATIVADA COM SUCESSO!");

            return true;

        } catch (Exception e) {

            System.out.println("===== ERRO NA ATIVAÇÃO =====");

            e.printStackTrace();

            return false;
        }
    }

    /**
     * RECUPERAÇÃO MANUAL.
     *
     * ATENÇÃO:
     * Não chamar na inicialização do sistema.
     * Utilizar somente em ambiente de teste ou recuperação controlada.
     */
    public void redefinirProtecaoData() {

        try {

            preferencias.remove(CHAVE_ULTIMA_DATA);
            preferencias.remove(CHAVE_BLOQUEIO);

            preferencias.flush();

            System.out.println(
                    "PROTEÇÃO DE DATA REDEFINIDA MANUALMENTE."
            );

        } catch (Exception e) {

            System.out.println("ERRO AO REDEFINIR PROTEÇÃO.");

            e.printStackTrace();
        }
    }

    /**
     * Consulta o bloqueio por retrocesso.
     */
    public boolean isBloqueioPorRetrocesso() {

        return preferencias.getBoolean(
                CHAVE_BLOQUEIO,
                false
        );
    }

    /**
     * Calcula os dias restantes.
     */
    public long calcularDiasRestantes(Licenca licenca) {

        if (licenca == null
                || licenca.getDataVencimento() == null) {

            System.out.println("FALHA: LICENÇA OU VENCIMENTO NULO.");

            return -1;
        }

        if (!verificarRelogio()) {

            System.out.println("FALHA: RELÓGIO BLOQUEADO.");

            return -1;
        }

        long dias = ChronoUnit.DAYS.between(
                LocalDate.now(),
                licenca.getDataVencimento()
        );

        System.out.println("DIAS RESTANTES: " + dias);

        return dias;
    }
}
