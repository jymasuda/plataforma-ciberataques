package com.masuda.importador.validacao;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

import static com.masuda.importador.csv.ConversorAtaque.FORMATO_DATA;

public class ValidadorDeMetricas extends ValidadorBase<RegistroCsv> {

    @Override
    protected void validarCampos(RegistroCsv registro, List<ErroValidacao> erros) {
        validarTimestamp(erros, "Timestamp", registro.valor("Timestamp"));

        exigirInteiroEntre(erros, "Packet Length", registro.valor("Packet Length"),
                1, Integer.MAX_VALUE);

        exigirDecimalEntre(erros, "Anomaly Scores", registro.valor("Anomaly Scores"),
                0, 100);
    }

    private void validarTimestamp(List<ErroValidacao> erros, String campo, String valor) {
        if (!exigirPreenchido(erros, campo, valor)) return;

        try {
            LocalDateTime data = LocalDateTime.parse(valor, FORMATO_DATA);
            if (data.isAfter(LocalDateTime.now())) {
                erro(erros, campo, valor, "data no futuro");
            }
        } catch (DateTimeParseException e) {
            erro(erros, campo, valor, "formato inválido (esperado yyyy-MM-dd HH:mm:ss)");
        }
    }
}