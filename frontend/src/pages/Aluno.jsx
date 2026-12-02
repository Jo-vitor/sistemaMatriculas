import { useCallback, useEffect, useState } from 'react';
import { api } from '../api.js';
import { useAuth } from '../auth.jsx';

const fmt = (d) => d.split('-').reverse().join('/');

export default function Aluno() {
  const { user } = useAuth();
  const [periodo, setPeriodo] = useState(null);
  const [ofertadas, setOfertadas] = useState([]);
  const [minhas, setMinhas] = useState([]);
  const [msg, setMsg] = useState(null);
  const aviso = (tipo, texto) => setMsg({ tipo, texto });

  const carregar = useCallback(async () => {
    const periodos = await api('/periodos');
    const p = periodos.find((x) => !x.encerrado) ?? null;
    setPeriodo(p);
    if (!p) return;
    const [d, m] = await Promise.all([
      api(`/disciplinas?semestre=${p.semestre}`),
      api(`/matriculas/minhas?semestre=${p.semestre}`),
    ]);
    setOfertadas(d.filter((x) => x.cursoId === user.cursoId));
    setMinhas(m);
  }, [user.cursoId]);

  useEffect(() => { carregar().catch((e) => aviso('erro', e.message)); }, [carregar]);

  async function acao(fn, ok) {
    try { await fn(); aviso('ok', ok); await carregar(); } catch (e) { aviso('erro', e.message); }
  }
  const matricular = (d, tipo) => acao(() => api('/matriculas', { method: 'POST', body: { disciplinaId: d.id, tipo } }), `Matrícula realizada em ${d.nome}`);
  const cancelar = (m) => acao(() => api(`/matriculas/${m.id}`, { method: 'DELETE' }), `Matrícula em ${m.disciplinaNome} cancelada`);
  const finalizar = () => acao(() => api('/matriculas/finalizar', { method: 'POST', body: { semestre: periodo.semestre } }), 'Matrícula finalizada. O sistema de cobranças foi notificado.');

  const hoje = new Date().toLocaleDateString('en-CA');
  const aberto = periodo && !periodo.encerrado && periodo.dataInicio <= hoje && hoje <= periodo.dataFim;
  const qtd = (t) => minhas.filter((m) => m.tipo === t).length;

  return (
    <>
      <h2>Matrícula {periodo?.semestre}</h2>
      {msg && <p className={`aviso ${msg.tipo}`}>{msg.texto}</p>}
      {!periodo ? (
        <p>A secretaria ainda não abriu nenhum período de matrículas.</p>
      ) : (
        <p>Período de {fmt(periodo.dataInicio)} a {fmt(periodo.dataFim)}: <b>{aberto ? 'aberto' : 'fechado'}</b></p>
      )}

      <section>
        <h3>Minhas matrículas: {qtd('OBRIGATORIA')}/4 obrigatórias, {qtd('OPTATIVA')}/2 optativas</h3>
        {minhas.length === 0 ? <p>Você ainda não escolheu nenhuma disciplina.</p> : (
          <table>
            <thead><tr><th>Disciplina</th><th>Tipo</th><th>Créditos</th><th /></tr></thead>
            <tbody>
              {minhas.map((m) => (
                <tr key={m.id}>
                  <td>{m.disciplinaNome}</td>
                  <td>{m.tipo === 'OBRIGATORIA' ? 'Obrigatória' : 'Optativa'}</td>
                  <td>{m.creditos}</td>
                  <td><button className="sec" disabled={!aberto} onClick={() => cancelar(m)}>Cancelar matrícula</button></td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
        <button disabled={!aberto || minhas.length === 0} onClick={finalizar}>Finalizar matrícula</button>
      </section>

      <section>
        <h3>Disciplinas ofertadas</h3>
        <table>
          <thead><tr><th>Disciplina</th><th>Professor</th><th>Créditos</th><th>Inscritos</th><th>Situação</th><th /></tr></thead>
          <tbody>
            {ofertadas.map((d) => {
              const jaTem = minhas.some((m) => m.disciplinaId === d.id);
              const lotada = d.inscritos >= d.maxAlunos;
              const bloqueada = !aberto || jaTem || lotada;
              return (
                <tr key={d.id}>
                  <td>{d.nome}</td>
                  <td>{d.professorNome}</td>
                  <td>{d.creditos}</td>
                  <td>{d.inscritos}/{d.maxAlunos}</td>
                  <td>{lotada ? 'Inscrições encerradas' : d.status.toLowerCase()}</td>
                  <td className="acoes">
                    <button disabled={bloqueada} onClick={() => matricular(d, 'OBRIGATORIA')}>Obrigatória</button>
                    <button className="sec" disabled={bloqueada} onClick={() => matricular(d, 'OPTATIVA')}>Optativa</button>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </section>
    </>
  );
}
