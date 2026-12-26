# Budget AI
Criado por Augusto Brandão Barbosa - Senior Full Stack Software Engineer at ySec 

LinkedIn: https://www.linkedin.com/in/augusto-brand%C3%A3o-901866186/

Email: augustobrandao.99@outlook.com

Controle de gastos por voz. Você toca no microfone, diz "Gastei 45 reais no mercado hoje", e o aplicativo entende o pedido, salva a transação e responde em voz alta.

Feito com Spring Boot, Spring AI e Vue, como projeto de um desafio de programação.

![Tela inicial, com o resumo do mês, o microfone e as transações recentes](docs/inicio.png)

## O que o projeto faz

- Registra gastos e entradas de dinheiro, por voz ou por JSON.
- Responde perguntas sobre os gastos, como "Quanto gastei este mês?".
- Mostra o resumo do mês e as transações recentes.
- Mostra gráficos de gastos por categoria e de entradas e saídas por mês.

O que acontece com um comando de voz:

1. O navegador grava o áudio e o envia para a API.
2. O Whisper, na Groq, transcreve o áudio.
3. O modelo de linguagem lê o texto e escolhe uma ferramenta (Tool Calling).
4. A ferramenta chama o serviço Java, que valida os dados e acessa o PostgreSQL.
5. O modelo redige a resposta com o resultado da ferramenta.
6. O navegador mostra a resposta, lê o texto em voz alta e atualiza a tela.

A IA só interpreta o pedido e redige a resposta. As validações e os cálculos ficam no código Java.

![Tela de gráficos, com gastos por categoria e entradas e saídas por mês](docs/graficos.png)

## Como executar

Você precisa de:

- Docker, com o Docker Compose
- Uma chave gratuita da Groq, criada em [console.groq.com/keys](https://console.groq.com/keys)

**1. Baixe o projeto e crie o arquivo de configuração**

```bash
git clone <url-do-repositorio> budget-ai-project
cd budget-ai-project
cp .env.example .env
```

**2. Preencha o `.env`**

```properties
POSTGRES_DB=budget_ai
POSTGRES_USER=budget
POSTGRES_PASSWORD=escolha-uma-senha
POSTGRES_PORT=5433
FRONTEND_PORT=80
GROQ_API_KEY=sua-chave
```

O `.env` não vai para o Git. Sem a chave da Groq, só os comandos de voz deixam de funcionar.

**3. Inicie tudo**

```bash
docker compose up --build -d --wait
```

Na primeira vez, leva alguns minutos. Depois, abra **http://localhost**. Se a porta 80 estiver em uso, mude `FRONTEND_PORT` no `.env` e inclua a porta no endereço, como `http://localhost:8081`.

Para parar, use `docker compose down`. Os dados são mantidos.

O microfone funciona em `http://localhost`. Em qualquer outro endereço, o navegador exige HTTPS.

### Para desenvolver

Além do Docker, você precisa de Java 21 ou mais recente e de Node 22.12 ou mais recente. Só o banco roda no Docker; use um terminal para cada bloco:

```bash
docker compose up -d --wait postgres
cd backend
./mvnw spring-boot:run
```

```bash
cd frontend
npm install
npm run dev
```

No Windows, use `mvnw.cmd spring-boot:run`. O aplicativo fica em `http://localhost:5173`, e a API, em `http://localhost:8080`.

## Como testar o fluxo principal

1. Abra `http://localhost`, toque no microfone e permita o acesso.
2. Diga "Gastei 45 reais no mercado hoje" e toque de novo para enviar.
3. Confira a transcrição, ouça a resposta e veja o valor de Saída aumentar.

| Comando | O que acontece |
|---|---|
| "Recebi 3 mil de salário" | Salva uma entrada em `SALARIO` |
| "Quanto gastei este mês?" | Responde com o total de gastos do mês |
| "Quais foram meus gastos com transporte?" | Consulta as transações da categoria |
| "Gastei no mercado" | Pergunta o valor e não salva nada |

A IA não se lembra do comando anterior. Se ela perguntar o valor, repita a frase completa.

**Sem microfone**, envie o áudio de teste do repositório, que diz "Gastei 45 reais no mercado hoje":

```bash
curl -F "audio=@backend/src/test/resources/audio/gastei-45-reais-no-mercado.wav" \
  http://localhost/api/transactions/ai
```

```json
{
  "transcription": "Gastei R$ 45 no mercado hoje.",
  "answer": "Registrado: Compras no mercado, R$ 45,00, 26 de dezembro."
}
```

O texto de `answer` pode variar um pouco, porque é escrito pela IA. São aceitos áudios de até 10 MB em WAV, MP3, M4A, OGG, WEBM ou FLAC.

### Testes automatizados

Com o banco rodando, dentro de `backend/`:

```bash
./mvnw test
```

Eles usam um servidor local no lugar da Groq e não deixam dados no banco. Para testar também a transcrição real, que consome o limite da sua conta:

```bash
RUN_GROQ_TESTS=true ./mvnw test -Dtest=GroqTranscriptionTests
```

## Endpoints

Com tudo no Docker, os endereços começam com `http://localhost/api`. No modo de desenvolvimento, use `http://localhost:8080`, sem o `/api`.

| Método | Rota | Função |
|---|---|---|
| POST | `/transactions/ai` | Executa um comando de voz enviado no campo `audio` |
| POST | `/transactions` | Cria uma transação |
| GET | `/transactions` | Lista transações; filtros opcionais: `start`, `end`, `type`, `category` |
| GET | `/transactions/summary?start=2026-12-01&end=2026-12-31` | Resume um período |
| GET | `/transactions/summary/monthly?start=2026-01&end=2026-12` | Mostra entradas e saídas de cada mês |

- **Tipos:** `ENTRADA`, `SAIDA`
- **Categorias:** `MERCADO`, `TRANSPORTE`, `MORADIA`, `SAUDE`, `LAZER`, `SALARIO`, `OUTROS`

Criar uma transação:

```bash
curl http://localhost/api/transactions \
  -H "Content-Type: application/json" \
  -d '{"description":"Passagem de ônibus","amount":12.50,"type":"SAIDA","category":"TRANSPORTE","date":"2026-12-25"}'
```

Resumir um período:

```bash
curl "http://localhost/api/transactions/summary?start=2026-12-01&end=2026-12-31"
```

```json
{
  "start": "2026-12-01",
  "end": "2026-12-31",
  "income": 0.00,
  "expense": 57.50,
  "balance": -57.50,
  "expensesByCategory": [
    { "category": "MERCADO", "total": 45.00 },
    { "category": "TRANSPORTE", "total": 12.50 }
  ]
}
```

Quando algo está errado, a mensagem vem no campo `detail`:

```json
{ "status": 400, "title": "Bad Request", "detail": "O valor deve ser maior que zero." }
```

## Melhorias implementadas

Em relação ao projeto base do desafio:

- **Resumo financeiro:** total de entradas, saídas, saldo e gastos por categoria, disponível nos endpoints e como ferramenta da IA (`getSummary`). As somas são feitas no banco.
- **Validação antes de salvar:** valor maior que zero e com até duas casas decimais, descrição obrigatória, data não futura e `SALARIO` apenas em entradas. As regras valem igualmente para os endpoints e para a IA.
- **Entradas de dinheiro**, além de gastos.
- **Proteção contra registro duplicado:** se a IA falhar depois de salvar, a API confirma o registro em vez de devolver um erro que faria a pessoa repetir o comando.
- **Interface web:** gravação pelo navegador, resumo do mês e gráficos com filtros.

A API devolve a resposta em texto, e o próprio navegador a lê em voz alta (`speechSynthesis`), sem custo. Por isso, a geração de voz não passa pelo Spring AI.

## Tecnologias

- Java 21, Spring Boot 4.2 e Maven
- Spring AI 2.1, com o cliente OpenAI apontando para a Groq
  - Transcrição: `whisper-large-v3-turbo`
  - Interpretação e Tool Calling: `openai/gpt-oss-20b`
- PostgreSQL 17
- Vue 3, TypeScript, Vite, Axios e Chart.js
- Docker Compose e Nginx
- Spring Data JPA e Flyway
- JUnit, Mockito e MockMvc

## O que aprendi

- **Tool Calling conecta a IA a código real.** O modelo não acessa o banco: ele escolhe uma função e os argumentos, e a aplicação decide se aceita.
- **Não dá para confiar tudo ao modelo.** Ele não sabe a data de hoje, que precisa ir no prompt, e pode errar contas. Por isso, regras e cálculos ficam no Java.
- **"Compatível com a OpenAI" não significa idêntico.** A Groq recusava a segunda chamada de cada comando, porque o Spring AI devolvia a ela o raciocínio do modelo. A opção `replay-reasoning-content: false` resolveu.
- **Falhas no meio do caminho importam.** Cada comando que usa uma ferramenta chama a IA duas vezes, e a transação já está salva quando a segunda acontece.
- **Um serviço externo pode ser simulado nos testes.** Um servidor local no lugar da Groq permite testar até o limite de uso esgotado, sem gastar nada.
