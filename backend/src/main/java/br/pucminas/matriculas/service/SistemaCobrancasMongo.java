package br.pucminas.matriculas.service;

import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.repository.CobrancaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Implementação do protótipo: registra a notificação na coleção "cobrancas" (simula o envio). */
@Component
public class SistemaCobrancasMongo implements SistemaCobrancas {
    private static final Logger log = LoggerFactory.getLogger(SistemaCobrancasMongo.class);
    private final CobrancaRepository repo;

    public SistemaCobrancasMongo(CobrancaRepository repo) {
        this.repo = repo;
    }

    @Override
    public Cobranca notificar(Cobranca cobranca) {
        Cobranca salva = repo.save(cobranca);
        log.info("Cobrança notificada: aluno={} semestre={} créditos={}", salva.alunoId(), salva.semestre(), salva.totalCreditos());
        return salva;
    }
}
