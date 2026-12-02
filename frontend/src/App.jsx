import { Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from './auth.jsx';
import Login from './pages/Login.jsx';
import Aluno from './pages/Aluno.jsx';
import Professor from './pages/Professor.jsx';
import Secretaria from './pages/Secretaria.jsx';

const home = { ALUNO: '/aluno', PROFESSOR: '/professor', SECRETARIA: '/secretaria' };

function Protegida({ perfil, children }) {
  const { user, logout } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  if (user.perfil !== perfil) return <Navigate to={home[user.perfil]} replace />;
  return (
    <>
      <header className="topo">
        <strong>Sistema de Matrículas</strong>
        <span>
          {user.nome} ({user.perfil.toLowerCase()}) <button className="sec" onClick={logout}>Sair</button>
        </span>
      </header>
      <main>{children}</main>
    </>
  );
}

export default function App() {
  const { user } = useAuth();
  return (
    <Routes>
      <Route path="/login" element={user ? <Navigate to={home[user.perfil]} replace /> : <Login />} />
      <Route path="/aluno" element={<Protegida perfil="ALUNO"><Aluno /></Protegida>} />
      <Route path="/professor" element={<Protegida perfil="PROFESSOR"><Professor /></Protegida>} />
      <Route path="/secretaria" element={<Protegida perfil="SECRETARIA"><Secretaria /></Protegida>} />
      <Route path="*" element={<Navigate to="/login" replace />} />
    </Routes>
  );
}
