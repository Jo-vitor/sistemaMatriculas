package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.Cobranca;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CobrancaRepository extends MongoRepository<Cobranca, String> { }
