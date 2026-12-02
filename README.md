# 🎓 Sistema de Matrículas

> [!NOTE]
> Sistema web para a secretaria de uma universidade gerir o currículo do semestre e para alunos e professores acompanharem as matrículas, com login obrigatório. **Laboratório 03 — DIAW (Engenharia de Software, PUC Minas).**

---

## 📚 Índice
- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Modelo de Análise](#-modelo-de-análise)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
- [Instalação e Execução](#-instalação-e-execução)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Testes](#-testes)
- [Autores](#-autores)

---

## 📝 Sobre o Projeto

Uma universidade quer informatizar suas matrículas. A **secretaria** gera o currículo de cada semestre e mantém cursos, disciplinas, professores e alunos. Durante o **período de matrículas**, o **aluno** escolhe até **4 disciplinas obrigatórias** e **2 optativas** e pode cancelar escolhas anteriores. Ao fim do período, a disciplina com **3 ou mais alunos** fica **ativa**; as demais são **canceladas**. Cada disciplina aceita no máximo **60 alunos** — ao atingir o limite, as inscrições dela se encerram. Quando o aluno finaliza a matrícula, o **sistema de cobranças é notificado**. O **professor** consulta os alunos matriculados em suas disciplinas.

## ✨ Funcionalidades Principais

- 🔐 **Login obrigatório** (usuário e senha) para aluno, professor e secretaria, com senhas em BCrypt e token JWT.
- 🗂️ **Cadastros da secretaria:** cursos (nome e créditos), professores, alunos, disciplinas do semestre e períodos de matrícula.
- 📝 **Matrícula do aluno:** obrigatórias (até 4) e optativas (até 2), cancelamento e finalização.
- 🚦 **Regras de negócio:** período aberto, limite de 60 alunos, mínimo de 3 alunos no encerramento, uma matrícula ativa por disciplina, disciplina do curso do aluno.
- 💳 **Notificação ao sistema de cobranças** ao finalizar a matrícula (coleção `cobrancas`).
- 👩‍🏫 **Consulta do professor:** alunos matriculados nas disciplinas que leciona.

---

## 🧭 Modelo de Análise

### Diagrama de Casos de Uso

```mermaid
flowchart LR
    A([👤 Aluno])
    P([👤 Professor])
    S([👤 Secretaria])
    C([💳 Sistema de Cobranças])

    subgraph SM [Sistema de Matrículas]
        UC1((Fazer login))
        UC2((Matricular em disciplina))
        UC3((Cancelar matrícula))
        UC4((Finalizar matrícula))
        UC5((Consultar alunos da disciplina))
        UC6((Manter cursos))
        UC7((Manter disciplinas / currículo))
        UC8((Manter professores e alunos))
        UC9((Gerenciar período de matrículas))
        UC10((Encerrar período e ativar/cancelar disciplinas))
    end

    A --- UC1 & UC2 & UC3 & UC4
    P --- UC1 & UC5
    S --- UC1 & UC6 & UC7 & UC8 & UC9 & UC10
    UC4 -. notifica .-> C
    UC2 -. "«include» período aberto" .-> UC9
```

### Histórias de Usuário

| # | História | Critérios de aceite |
|---|----------|---------------------|
| US01 | Como **usuário** (aluno, professor ou secretaria), quero entrar com usuário e senha para acessar apenas as funções do meu perfil. | Senha inválida retorna erro; rotas protegidas exigem token; cada perfil só vê suas telas. |
| US02 | Como **secretaria**, quero cadastrar cursos com nome e número de créditos. | Nome obrigatório; créditos ≥ 1. |
| US03 | Como **secretaria**, quero cadastrar professores e alunos com senha inicial. | Login único; senha ≥ 6 caracteres; aluno vinculado a um curso. |
| US04 | Como **secretaria**, quero montar o currículo do semestre cadastrando disciplinas (curso, professor, créditos, semestre). | Disciplina nasce com situação *aberta*. |
| US05 | Como **secretaria**, quero abrir o período de matrículas de um semestre com data de início e fim. | Fim ≥ início; um período por semestre. |
| US06 | Como **aluno**, quero me matricular em até 4 disciplinas obrigatórias. | Bloqueia a 5ª obrigatória; só dentro do período; só disciplinas do meu curso. |
| US07 | Como **aluno**, quero me matricular em até 2 disciplinas optativas. | Bloqueia a 3ª optativa. |
| US08 | Como **aluno**, quero cancelar uma matrícula feita anteriormente durante o período. | Fora do período, o cancelamento é recusado; só cancelo matrículas minhas. |
| US09 | Como **aluno**, quero finalizar minha matrícula para que a cobrança do semestre seja gerada. | Exige ao menos uma matrícula ativa; registra a cobrança com disciplinas e total de créditos. |
| US10 | Como **sistema**, quero encerrar as inscrições de uma disciplina ao atingir 60 alunos. | A 61ª matrícula é recusada e a tela mostra "Inscrições encerradas". |
| US11 | Como **secretaria**, quero encerrar o período para ativar ou cancelar disciplinas. | ≥ 3 alunos → *ativa*; < 3 → *cancelada*; após encerrar, não há novas matrículas. |
| US12 | Como **professor**, quero ver os alunos matriculados em cada uma das minhas disciplinas. | Só vejo disciplinas em que sou o professor. |

---

## 🛠 Tecnologias Utilizadas

| Camada | Tecnologia |
|--------|------------|
| Linguagem | Java (JDK 25) |
| Back-end | Spring Boot 4.0.x (Web MVC, Validation, Security, Data MongoDB) |
| Build | Apache Maven |
| Autenticação | Spring Security + JWT (jjwt) + BCrypt |
| Front-end | React 19 + Vite 7 + React Router |
| Banco de dados | MongoDB Atlas |

## 🏗 Arquitetura

```mermaid
flowchart LR
    UI["React + Vite<br/>(Login, Aluno, Professor, Secretaria)"] -->|"HTTP/JSON + Bearer JWT"| CT["Controllers REST"]
    CT --> SV["Services<br/>(regras de negócio)"]
    SV --> RP["Repositories<br/>(Spring Data MongoDB)"]
    RP --> DB[("MongoDB Atlas")]
    SV -->|notifica| CB["SistemaCobrancas"]
    SEC["JwtAuthFilter + Spring Security"] -.protege.-> CT
```

### Diagrama de Classes

```mermaid
classDiagram
    class Usuario {
        +String id
        +String nome
        +String login
        +String senhaHash
        +Perfil perfil
        +String cursoId
    }
    class Curso { +String id +String nome +int creditos }
    class Disciplina {
        +String id +String nome +int creditos
        +String cursoId +String professorId +String semestre
        +Status status
        +int MAX_ALUNOS = 60
        +int MIN_ALUNOS = 3
    }
    class PeriodoMatricula {
        +String id +String semestre
        +LocalDate dataInicio +LocalDate dataFim +boolean encerrado
        +aberto(hoje) boolean
    }
    class Matricula {
        +String id +String alunoId +String disciplinaId +String semestre
        +Tipo tipo +Status status +Instant criadaEm
    }
    class Cobranca { +String id +String alunoId +String semestre +List disciplinaIds +int totalCreditos }
    class MatriculaService {
        +matricular(alunoId, disciplinaId, tipo) Matricula
        +cancelar(alunoId, matriculaId) void
        +finalizar(alunoId, semestre) Cobranca
    }
    class PeriodoService {
        +criar(periodo) PeriodoMatricula
        +encerrar(id) PeriodoMatricula
    }
    class DisciplinaService {
        +listar(semestre, professorId) List
        +alunos(disciplinaId, solicitanteId, ehProfessor) List
    }
    class SistemaCobrancas { <<interface>> +notificar(Cobranca) Cobranca }

    Curso "1" --> "*" Disciplina : constituído por
    Usuario "1" --> "*" Disciplina : professor leciona
    Usuario "1" --> "*" Matricula : aluno realiza
    Disciplina "1" --> "*" Matricula : recebe
    Disciplina "*" --> "1" PeriodoMatricula : semestre
    Usuario "*" --> "1" Curso : aluno cursa
    MatriculaService ..> Matricula
    MatriculaService ..> SistemaCobrancas
    SistemaCobrancas ..> Cobranca
    PeriodoService ..> PeriodoMatricula
    DisciplinaService ..> Disciplina
```

> Os modelos são mantidos alinhados ao código (`backend/.../model`, `service`, `controller`). Qualquer ajuste feito após o feedback em aula deve ser refletido aqui.

---

## 🚀 Instalação e Execução

### Pré-requisitos
JDK 25, Maven 3.9+, Node.js 20.19+ e uma conta no [MongoDB Atlas](https://www.mongodb.com/atlas) (ou um MongoDB local).

### Variáveis de ambiente (back-end)

| Variável | Descrição |
|----------|-----------|
| `MONGODB_URI` | URI do Atlas **incluindo o nome do banco**, ex.: `mongodb+srv://usuario:senha@cluster.xxxxx.mongodb.net/matriculas?retryWrites=true&w=majority` |
| `JWT_SECRET` | Segredo do JWT, com pelo menos 32 caracteres |
| `CORS_ORIGEM` | Origem do front-end (padrão `http://localhost:5173`) |

No Atlas, libere o seu IP em *Network Access* e crie um usuário em *Database Access*.

### Terminal 1 — Back-end (porta 8080)
```bash
cd backend
export MONGODB_URI="mongodb+srv://..."
export JWT_SECRET="uma-chave-com-no-minimo-32-caracteres"
mvn spring-boot:run
```

### Terminal 2 — Front-end (porta 5173)
```bash
cd frontend
npm install
npm run dev
```
Em desenvolvimento o Vite encaminha `/api` para `localhost:8080`. Em produção, defina `VITE_API_URL` com a URL da API.

### Usuários de teste (criados na primeira execução)

| Perfil | Usuário | Senha |
|--------|---------|-------|
| Secretaria | `secretaria` | `123456` |
| Professor | `professor` | `123456` |
| Aluno | `aluno`, `aluno2`, `aluno3` | `123456` |

A carga inicial também cria o curso, 8 disciplinas e um período de matrículas aberto por 30 dias. **Troque as senhas antes de qualquer uso real.**

### Roteiro de demonstração
1. Entre como `aluno`, matricule-se em 4 obrigatórias e 2 optativas (a 5ª e a 3ª são recusadas) e clique em **Finalizar matrícula**.
2. Entre como `aluno2` e `aluno3` e matricule-os nas mesmas disciplinas (use só algumas para ver o cancelamento).
3. Entre como `professor` e consulte os alunos de cada disciplina.
4. Entre como `secretaria`, aba **Períodos**, clique em **Encerrar período**: disciplinas com < 3 alunos ficam *canceladas*.

### API (resumo)

| Método e rota | Perfil | Função |
|---------------|--------|--------|
| `POST /api/auth/login` | público | Login, retorna JWT |
| `GET/POST/PUT/DELETE /api/cursos` | leitura: todos; escrita: secretaria | Cursos |
| `GET/POST/DELETE /api/usuarios?perfil=` | secretaria | Professores e alunos |
| `GET /api/disciplinas?semestre=` | todos | Currículo com nº de inscritos |
| `POST/PUT/DELETE /api/disciplinas` | secretaria | Manter disciplinas |
| `GET /api/disciplinas/minhas` | professor | Disciplinas que leciona |
| `GET /api/disciplinas/{id}/alunos` | professor, secretaria | Alunos matriculados |
| `GET/POST /api/periodos`, `POST /api/periodos/{id}/encerrar` | leitura: todos; escrita: secretaria | Períodos |
| `GET /api/matriculas/minhas?semestre=` | aluno | Minhas matrículas |
| `POST /api/matriculas`, `DELETE /api/matriculas/{id}` | aluno | Matricular e cancelar |
| `POST /api/matriculas/finalizar` | aluno | Finaliza e notifica cobranças |

---

## 📁 Estrutura de Pastas

```
.
├── README.md
├── backend/                      # Spring Boot (Maven)
│   ├── pom.xml
│   └── src/main/java/br/pucminas/matriculas/
│       ├── model/                # Usuario, Curso, Disciplina, PeriodoMatricula, Matricula, Cobranca
│       ├── repository/           # Spring Data MongoDB
│       ├── service/              # regras de negócio e SistemaCobrancas
│       ├── controller/           # API REST
│       ├── security/             # JwtService, JwtAuthFilter
│       ├── config/               # SecurityConfig, DataSeeder
│       └── dto/
└── frontend/                     # React + Vite
    └── src/ (pages, components, api.js, auth.jsx)
```

## 🧪 Testes

Ainda não há testes automatizados. O próximo passo recomendado é cobrir `MatriculaService` e `PeriodoService` (limites 4/2, 60 alunos, mínimo de 3) com JUnit e Mockito.

## 👨‍💻 Autores

- **João Vitor Soares** — Engenharia de Software, PUC Minas
