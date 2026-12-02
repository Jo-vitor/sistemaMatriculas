import { useEffect, useState } from 'react';
import { api } from '../api.js';

export default function Professor() {
  const [disciplinas, setDisciplinas] = useState([]);
  const [selecionada, setSelecionada] = useState(null);
  const [alunos, setAlunos] = useState([]);
  const [erro, setErro] = useState('');

  useEffect(() => { api('/disciplinas/minhas').then(setDisciplinas).catch((e) => setErro(e.message)); }, []);

  async function ver(d) {
    setErro('');
    try { setAlunos(await api(`/disciplinas/${d.id}/alunos`)); setSelecionada(d); } catch (e) { setErro(e.message); }
  }

  return (
    <>
      <h2>Minhas disciplinas</h2>
      {erro && <p className="aviso erro">{erro}</p>}
      <table>
        <thead><tr><th>Disciplina</th><th>Semestre</th><th>Inscritos</th><th>Situação</th><th /></tr></thead>
        <tbody>
          {disciplinas.map((d) => (
            <tr key={d.id}>
              <td>{d.nome}</td><td>{d.semestre}</td><td>{d.inscritos}/{d.maxAlunos}</td><td>{d.status.toLowerCase()}</td>
              <td><button className="sec" onClick={() => ver(d)}>Ver alunos</button></td>
            </tr>
          ))}
        </tbody>
      </table>
      {selecionada && (
        <section>
          <h3>Alunos matriculados em {selecionada.nome}</h3>
          {alunos.length === 0 ? <p>Nenhum aluno matriculado até agora.</p> : (
            <ul>{alunos.map((a) => <li key={a.id}>{a.nome} ({a.login})</li>)}</ul>
          )}
        </section>
      )}
    </>
  );
}
