package br.pucminas.matriculas.service;

import br.pucminas.matriculas.model.Cobranca;

/** Porta de integração com o sistema de cobranças (externo à universidade). */
public interface SistemaCobrancas {
    Cobranca notificar(Cobranca cobranca);
}
