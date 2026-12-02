import { useState } from 'react';
import { useAuth } from '../auth.jsx';

export default function Login() {
  const { login } = useAuth();
  const [form, setForm] = useState({ login: '', senha: '' });
  const [erro, setErro] = useState('');

  async function entrar(e) {
    e.preventDefault();
    setErro('');
    try {
      await login(form.login, form.senha);
    } catch (err) {
      setErro(err.message);
    }
  }

  return (
    <form className="login" onSubmit={entrar}>
      <h1>Sistema de Matrículas</h1>
      <p>Entre com seu usuário e senha.</p>
      {erro && <p className="aviso erro">{erro}</p>}
      <label>Usuário
        <input autoFocus required value={form.login} onChange={(e) => setForm({ ...form, login: e.target.value })} />
      </label>
      <label>Senha
        <input required type="password" value={form.senha} onChange={(e) => setForm({ ...form, senha: e.target.value })} />
      </label>
      <button>Entrar</button>
    </form>
  );
}
