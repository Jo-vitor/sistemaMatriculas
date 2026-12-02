import { useEffect, useState } from 'react';
import { api } from '../api.js';
import Crud from '../components/Crud.jsx';

const abas = ['Cursos', 'Professores', 'Alunos', 'Disciplinas', 'Períodos'];
const fmt = (d) => d.split('-').reverse().join('/');

export default function Secretaria() {
  const [aba, setAba] = useState('Cursos');
  const [cursos, setCursos] = useState([]);
  const [profs, setProfs] = useState([]);

  useEffect(() => {
    api('/cursos').then(setCursos);
    api('/usuarios?perfil=PROFESSOR').then(setProfs);
  }, [aba]);

  const optCursos = cursos.map((c) => ({ value: c.id, label: c.nome }));
  const optProfs = profs.map((p) => ({ value: p.id, label: p.nome }));
  const nomeCurso = (id) => cursos.find((c) => c.id === id)?.nome ?? '—';
  const pessoa = [{ label: 'Nome', valor: (u) => u.nome }, { label: 'Usuário', valor: (u) => u.login }];
  const camposPessoa = [
    { name: 'nome', label: 'Nome' }, { name: 'login', label: 'Usuário' },
    { name: 'senha', label: 'Senha (mín. 6)', type: 'password' },
  ];

  return (
    <>
      <nav className="abas">
        {abas.map((a) => <button key={a} className={a === aba ? '' : 'sec'} onClick={() => setAba(a)}>{a}</button>)}
      </nav>

      {aba === 'Cursos' && (
        <Crud titulo="Cursos" path="/cursos"
          campos={[{ name: 'nome', label: 'Nome' }, { name: 'creditos', label: 'Créditos', type: 'number' }]}
          colunas={[{ label: 'Nome', valor: (c) => c.nome }, { label: 'Créditos', valor: (c) => c.creditos }]} />
      )}
      {aba === 'Professores' && (
        <Crud titulo="Professores" path="/usuarios" listPath="/usuarios?perfil=PROFESSOR"
          fixo={{ perfil: 'PROFESSOR' }} campos={camposPessoa} colunas={pessoa} />
      )}
      {aba === 'Alunos' && (
        <Crud titulo="Alunos" path="/usuarios" listPath="/usuarios?perfil=ALUNO" fixo={{ perfil: 'ALUNO' }}
          campos={[...camposPessoa, { name: 'cursoId', label: 'Curso', type: 'select', options: optCursos }]}
          colunas={[...pessoa, { label: 'Curso', valor: (u) => nomeCurso(u.cursoId) }]} />
      )}
      {aba === 'Disciplinas' && (
        <Crud titulo="Disciplinas (currículo do semestre)" path="/disciplinas"
          campos={[
            { name: 'nome', label: 'Nome' }, { name: 'creditos', label: 'Créditos', type: 'number' },
            { name: 'cursoId', label: 'Curso', type: 'select', options: optCursos },
            { name: 'professorId', label: 'Professor', type: 'select', options: optProfs },
            { name: 'semestre', label: 'Semestre (ex.: 2027.1)' },
          ]}
          colunas={[
            { label: 'Disciplina', valor: (d) => d.nome }, { label: 'Curso', valor: (d) => nomeCurso(d.cursoId) },
            { label: 'Professor', valor: (d) => d.professorNome }, { label: 'Semestre', valor: (d) => d.semestre },
            { label: 'Inscritos', valor: (d) => `${d.inscritos}/${d.maxAlunos}` },
            { label: 'Situação', valor: (d) => d.status.toLowerCase() },
          ]} />
      )}
      {aba === 'Períodos' && (
        <Crud titulo="Períodos de matrícula" path="/periodos" excluir={false}
          campos={[
            { name: 'semestre', label: 'Semestre (ex.: 2027.1)' },
            { name: 'dataInicio', label: 'Início', type: 'date' }, { name: 'dataFim', label: 'Fim', type: 'date' },
          ]}
          colunas={[
            { label: 'Semestre', valor: (p) => p.semestre },
            { label: 'Início', valor: (p) => fmt(p.dataInicio) }, { label: 'Fim', valor: (p) => fmt(p.dataFim) },
            { label: 'Situação', valor: (p) => (p.encerrado ? 'encerrado' : 'em andamento') },
          ]}
          acoes={(p, recarregar) => !p.encerrado && (
            <button onClick={async () => {
              if (!confirm(`Encerrar as matrículas de ${p.semestre}? Disciplinas com menos de 3 alunos serão canceladas.`)) return;
              try { await api(`/periodos/${p.id}/encerrar`, { method: 'POST' }); } catch (e) { alert(e.message); }
              recarregar();
            }}>Encerrar período</button>
          )} />
      )}
    </>
  );
}
