
package com.mycompany.sistemaintegramind.util.Utilitarios;

import com.mycompany.sistemaintegramind.Model.entidades.Paciente;
import com.mycompany.sistemaintegramind.View.Componentes.SeletorPacienteHeader;

public class AtualizarHeaderFichaPaciente {
    
       //2026-12-16 Juliano: Atualizando cabeçalho do paciente
    public static  void atualizarHeaderPaciente(Paciente novoPaciente, SeletorPacienteHeader seletorPacienteHeader) {

        if (novoPaciente == null) {
            return;
        }

        seletorPacienteHeader.setPacienteSelecionado(novoPaciente);
    }
}
