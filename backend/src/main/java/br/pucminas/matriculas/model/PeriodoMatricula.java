package br.pucminas.matriculas.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("periodos")
public record PeriodoMatricula(@Id String id,
                               @NotBlank String semestre,
                               @NotNull LocalDate dataInicio,
                               @NotNull LocalDate dataFim,
                               Boolean encerrado) {

    public boolean aberto(LocalDate hoje) {

        return !encerrado && !hoje.isBefore(dataInicio) && !hoje.isAfter(dataFim);
    }

    public PeriodoMatricula encerrar() {
        return new PeriodoMatricula(id, semestre, dataInicio, dataFim, true);
    }
}
