import { useCallback, useEffect, useState } from 'react';
import { api } from '../api.js';

/** Tabela + formulário de cadastro reutilizável pelas telas da secretaria. */
export default function Crud({ titulo, path, listPath = path, campos, colunas, fixo = {}, excluir = true, acoes }) {
  const [linhas, setLinhas] = useState([]);
  const [form, setForm] = useState({});
  const [erro, setErro] = useState('');

  const carregar = useCallback(
    () => api(listPath).then(setLinhas).catch((e) => setErro(e.message)),
    [listPath]
  );
  useEffect(() => { carregar(); }, [carregar]);

  async function salvar(e) {
    e.preventDefault();
    setErro('');
    const body = { ...fixo };
    campos.forEach((c) => { body[c.name] = c.type === 'number' ? Number(form[c.name]) : form[c.name] ?? ''; });
    try { await api(path, { method: 'POST', body }); setForm({}); carregar(); } catch (err) { setErro(err.message); }
  }

  async function remover(l) {
    if (!confirm('Excluir este registro?')) return;
    try { await api(`${path}/${l.id}`, { method: 'DELETE' }); carregar(); } catch (err) { setErro(err.message); }
  }

  const set = (n, v) => setForm({ ...form, [n]: v });

  return (
    <section>
      <h3>{titulo}</h3>
      {erro && <p className="aviso erro">{erro}</p>}
      <form className="linha" onSubmit={salvar}>
        {campos.map((c) => (
          <label key={c.name}>{c.label}
            {c.type === 'select' ? (
              <select required value={form[c.name] ?? ''} onChange={(e) => set(c.name, e.target.value)}>
                <option value="">Selecione</option>
                {c.options.map((o) => <option key={o.value} value={o.value}>{o.label}</option>)}
              </select>
            ) : (
              <input required type={c.type ?? 'text'} min={c.type === 'number' ? 1 : undefined}
                value={form[c.name] ?? ''} onChange={(e) => set(c.name, e.target.value)} />
            )}
          </label>
        ))}
        <button>Cadastrar</button>
      </form>
      <table>
        <thead><tr>{colunas.map((c) => <th key={c.label}>{c.label}</th>)}<th /></tr></thead>
        <tbody>
          {linhas.map((l) => (
            <tr key={l.id}>
              {colunas.map((c) => <td key={c.label}>{c.valor(l)}</td>)}
              <td className="acoes">
                {acoes?.(l, carregar)}
                {excluir && <button className="sec" onClick={() => remover(l)}>Excluir</button>}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  );
}
