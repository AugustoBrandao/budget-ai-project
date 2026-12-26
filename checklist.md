[CHECKLIST DE DESENVOLVIMENTO]

Siga as etapas na ordem e só avance quando o item "Pronto quando" for verdadeiro.

As telas mostram entradas e saídas, então o sistema registra os dois tipos de transação, e não apenas gastos.

[BANCO DE DADOS]

**Etapa 1: Repositório e Docker - ok**

- [x] Criar o repositório Git com as pastas `backend/` e `frontend/`
- [x] Criar o `.gitignore`, incluindo `.env`, `target/`, `node_modules/` e `dist/`
- [x] Criar o `.env.example` com `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` e `GROQ_API_KEY`, sem valores reais
- [x] Criar o `docker-compose.yml` só com o PostgreSQL: versão fixa da imagem, volume para persistir os dados e `healthcheck`

Pronto quando: `docker compose up -d` deixa o banco com status `healthy` e os dados continuam lá depois de reiniciar o container.

**Etapa 2: Tabela `transactions` - ok**

Uma única tabela atende a esta versão. Não há relacionamentos, porque a categoria é um enum e não existem usuários.

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | bigint | chave primária, gerada pelo banco |
| `description` | varchar(255) | obrigatória |
| `amount` | numeric(12,2) | obrigatório, maior que zero |
| `type` | varchar(20) | `ENTRADA` ou `SAIDA` |
| `category` | varchar(30) | obrigatória |
| `date` | date | obrigatória |
| `created_at` | timestamptz | preenchida automaticamente |

- [x] Escrever a migration `V1__create_transactions.sql`, que o Flyway executa quando o backend inicia (Etapa 3)
- [x] Criar um índice em `date`, usada em todos os filtros por período

[BACKEND]

**Etapa 3: Setup do Java e conexão com o banco - ok**

- [x] Gerar o projeto no Spring Initializr com Java 21 e Maven
- [x] Adicionar as dependências: Web, Validation, Data JPA, PostgreSQL, Flyway e Spring AI OpenAI
- [x] Configurar o `application.yml` lendo senhas e chaves de variáveis de ambiente
- [x] Usar `ddl-auto: validate`, para que só o Flyway altere as tabelas

Pronto quando: a aplicação inicia, o Flyway cria a tabela e não há erro de validação do JPA.

**Etapa 4: Domínio e regras-ok**

- [x] Criar os enums:
  - `TransactionType`: `ENTRADA`, `SAIDA`
  - `Category`: `MERCADO`, `TRANSPORTE`, `MORADIA`, `SAUDE`, `LAZER`, `SALARIO`, `OUTROS`
- [x] Criar a entidade `Transaction`
- [x] Criar os DTOs de entrada e saída, sem expor a entidade nos endpoints
- [x] Criar o `TransactionRepository`, com as somas por categoria e por mês feitas no banco
- [x] Criar o `TransactionService` com as validações: valor maior que zero, descrição obrigatória, data não futura e `SALARIO` apenas em entradas
- [x] Testar as validações do serviço com JUnit e Mockito

Pronto quando: os testes do serviço passam.

**Etapa 5: Endpoints REST - ok**

| Método | Rota | Retorno |
|---|---|---|
| POST | `/transactions` | 201 com a transação criada |
| GET | `/transactions?start=&end=&type=&category=` | 200 com a lista; todos os filtros são opcionais |
| GET | `/transactions/summary?start=&end=` | 200 com entradas, saídas, saldo e gastos por categoria |
| GET | `/transactions/summary/monthly?start=2025-01&end=2026-12` | 200 com entradas e saídas de cada mês |

- [x] Implementar o `TransactionController`, sem regra de negócio
- [x] Tratar os erros em um só lugar (`@RestControllerAdvice`), devolvendo 400 com uma mensagem clara
- [x] Testar os endpoints com MockMvc, incluindo dados inválidos

Exemplo de retorno do resumo:

```json
{
  "start": "2026-12-01",
  "end": "2026-12-31",
  "income": 3000.00,
  "expense": 245.00,
  "balance": 2755.00,
  "expensesByCategory": [
    { "category": "MERCADO", "total": 200.00 },
    { "category": "TRANSPORTE", "total": 45.00 }
  ]
}
```

Pronto quando: é possível criar, listar e resumir transações via `curl`, sem usar IA.

**Etapa 6: Transcrição do áudio-ok**

- [ ] Criar a chave na Groq e conferir os limites do plano gratuito
- [ ] Configurar o Spring AI com a URL da Groq e o modelo `whisper-large-v3-turbo`
- [ ] Gerar um áudio de teste no Mac: `say -v Luciana -o teste.wav --data-format=LEI16@16000 "Gastei 45 reais no mercado hoje"`
- [ ] Criar o `TranscriptionService` com o idioma definido como português
- [ ] Recusar arquivo vazio, grande demais ou que não seja áudio

Pronto quando: o áudio de teste volta como texto correto. Faça esta etapa antes do Tool Calling, porque a transcrição pela Groq é a parte menos documentada no Spring AI.

**Etapa 7: Interpretação e Tool Callin-ok**

- [x] Configurar o `ChatClient` com o modelo `openai/gpt-oss-20b`
- [x] Escrever o prompt de sistema: responder em português, usar só os dados das ferramentas e pedir o que faltar em vez de inventar
- [x] Enviar a data atual no prompt, no fuso `America/Sao_Paulo`
- [x] Criar as ferramentas `createTransaction`, `findTransactions` e `getSummary`, que chamam o `TransactionService`
- [x] Criar o `POST /transactions/ai`, que recebe o áudio e devolve `{ "transcription": "...", "answer": "..." }`
- [x] Devolver uma mensagem clara quando a Groq falhar ou o limite de uso acabar

Testar com estes comandos:

| Comando | Resultado esperado |
|---|---|
| "Gastei 45 reais no mercado hoje" | Cria uma saída em `MERCADO` |
| "Recebi 3 mil de salário" | Cria uma entrada em `SALARIO` |
| "Quanto gastei este mês?" | Responde com o mesmo total do endpoint de resumo |
| "Gastei no mercado" | Pergunta o valor e não salva nada |

Pronto quando: os quatro comandos funcionam e o banco contém exatamente o que foi pedido.

**Etapa 8: README e primeira entrega-ok**

- [x] Escrever o README com os seis itens pedidos no desafio
- [x] Incluir exemplos de requisições e um áudio de teste

Pronto quando: outra pessoa consegue executar a API seguindo apenas o README. A partir daqui o projeto já pode ser entregue.

[COMUNICAÇÃO ENTRE FRONTEND E BACKEND]

**Etapa 9: Integração-ok**

- [x] O frontend chama sempre `/api/...`; o Vite (desenvolvimento) e o Nginx (Docker) removem o `/api` e encaminham ao backend, o que dispensa configurar CORS
- [x] Criar uma única instância do Axios, com URL base, tempo limite e tratamento de erros
- [x] Criar os tipos TypeScript iguais aos DTOs do backend
- [x] Enviar o áudio como `multipart/form-data`, no campo `audio`
- [x] Padronizar os formatos: datas em `AAAA-MM-DD` e valores como número; a formatação em reais fica só na tela
- [x] Alinhar o tamanho máximo do áudio no Spring e no Nginx

Pronto quando: a tela lista transações vindas do banco, sem erros no console do navegador.

[FRONTEND]

**Etapa 10: Setup-ok**

- [x] Criar o projeto com Vite, Vue e TypeScript
- [x] Instalar Axios, Vue Router e Chart.js
- [x] Criar o menu superior com os itens "Início" e "Gráficos inteligentes"

**Etapa 11: Tela principal**

- [ ] Mostrar no topo o resumo do mês atual: Data (período) | Total (saldo) | Entrada | Saída
- [ ] Colocar o botão de microfone no centro, com os estados: parado, gravando, processando e erro
- [ ] Gravar com `MediaRecorder` e tratar a permissão de microfone negada
- [ ] Mostrar a transcrição e a resposta, para a pessoa conferir o que foi entendido
- [ ] Ler a resposta em voz alta com `speechSynthesis`
- [ ] Atualizar o resumo depois de cada comando

Pronto quando: falar "Gastei 45 reais no mercado hoje" aumenta o valor de Saída sem recarregar a página.

**Etapa 12: Tela "Gráficos inteligentes"**

| Gráfico | Tipo | Filtro | Endpoint |
|---|---|---|---|
| Gastos do mês por categoria | Rosca | Mês e ano | `/transactions/summary` |
| Entradas e saídas por mês | Barras agrupadas | Mês inicial e final | `/transactions/summary/monthly` |
| Gastos por categoria no período | Barras horizontais | Data inicial e final | `/transactions/summary` |

- [ ] Criar os três gráficos com seus filtros
- [ ] Mostrar uma mensagem quando não houver dados no período

Pronto quando: os valores dos gráficos são iguais aos retornados pelos endpoints.

**Etapa 13: Tudo no Docker**

- [ ] Criar o `Dockerfile` do backend, com build em Maven e execução só com o Java
- [ ] Criar o `Dockerfile` do frontend, com build em Node e arquivos servidos pelo Nginx
- [ ] Adicionar os dois serviços ao `docker-compose.yml`, com o backend esperando o banco ficar `healthy`
- [ ] Atualizar o README com o novo modo de execução e prints das telas

Pronto quando: `docker compose up --build` sobe tudo e o fluxo de voz funciona em `http://localhost`. Fora do `localhost`, o navegador só libera o microfone com HTTPS.
