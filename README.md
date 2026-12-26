# Budget AI

API de controle de gastos por voz. Você envia um áudio dizendo "Gastei 45 reais no mercado hoje", e a API entende o pedido, salva a transação no banco e responde em texto.

Feita com Spring Boot e Spring AI, como projeto de um desafio de programação.

## O que o projeto faz

- Registra gastos e entradas de dinheiro, por voz ou por JSON.
- Lista transações por período, tipo e categoria.
- Resume um período: entradas, saídas, saldo e gastos por categoria.
- Resume as entradas e saídas de cada mês.

O que acontece quando um áudio chega:

1. O Whisper, na Groq, transcreve o áudio.
2. O modelo de linguagem lê o texto e escolhe uma ferramenta (Tool Calling).
3. A ferramenta chama o serviço Java, que valida os dados e acessa o PostgreSQL.
4. O modelo redige a resposta com o resultado da ferramenta.

A IA só interpreta o pedido e redige a resposta. As validações e os cálculos ficam no código Java.

## Como executar

Você precisa de:

- Docker, com o Docker Compose
- Java 21 ou mais recente (o Maven é baixado automaticamente)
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
GROQ_API_KEY=sua-chave
```

O `.env` não vai para o Git. Sem a chave da Groq, só os comandos de voz deixam de funcionar.

**3. Inicie o banco e a API**

```bash
docker compose up -d --wait
cd backend
./mvnw spring-boot:run
```

No Windows, use `mvnw.cmd spring-boot:run`. A API fica em `http://localhost:8080`, e as tabelas são criadas no primeiro início.

Para parar, use `Ctrl+C` na API e `docker compose down` no banco. Os dados são mantidos.

## Como testar o fluxo principal

Com a API rodando, abra outro terminal na raiz do projeto.

**1. Envie o áudio de teste**, que diz "Gastei 45 reais no mercado hoje":

```bash
curl -F "audio=@backend/src/test/resources/audio/gastei-45-reais-no-mercado.wav" \
  http://localhost:8080/transactions/ai
```

```json
{
  "transcription": "Gastei R$ 45 no mercado hoje.",
  "answer": "Registro confirmado: Compras no mercado, R$ 45, 26/12/2026."
}
```

O texto de `answer` pode variar um pouco, porque é escrito pela IA.

**2. Confira se a transação foi salva:**

```bash
curl "http://localhost:8080/transactions?category=MERCADO"
```

**3. Experimente com a sua voz.** Grave um áudio de até 10 MB em WAV, MP3, M4A, OGG, WEBM ou FLAC. No macOS, também dá para gerar um:

```bash
say -v Luciana -o teste.wav --data-format=LEI16@16000 "Quanto gastei este mês?"
curl -F "audio=@teste.wav" http://localhost:8080/transactions/ai
```

| Comando | O que acontece |
|---|---|
| "Recebi 3 mil de salário" | Salva uma entrada em `SALARIO` |
| "Quanto gastei este mês?" | Responde com o total de gastos do mês |
| "Quais foram meus gastos com transporte?" | Consulta as transações da categoria |
| "Gastei no mercado" | Pergunta o valor e não salva nada |

A IA não se lembra do comando anterior. Se ela perguntar o valor, repita a frase completa.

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
curl http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d '{"description":"Passagem de ônibus","amount":12.50,"type":"SAIDA","category":"TRANSPORTE","date":"2026-12-25"}'
```

Resumir um período:

```bash
curl "http://localhost:8080/transactions/summary?start=2026-12-01&end=2026-12-31"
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

A resposta é devolvida em texto, e não em áudio. A ideia é que um futuro frontend a leia em voz alta com o recurso do próprio navegador, sem custo.

## Tecnologias

- Java 21, Spring Boot 4.2 e Maven
- Spring AI 2.1, com o cliente OpenAI apontando para a Groq
  - Transcrição: `whisper-large-v3-turbo`
  - Interpretação e Tool Calling: `openai/gpt-oss-20b`
- PostgreSQL 17 com Docker Compose
- Spring Data JPA e Flyway
- JUnit, Mockito e MockMvc

## O que aprendi

- **Tool Calling conecta a IA a código real.** O modelo não acessa o banco: ele escolhe uma função e os argumentos, e a aplicação decide se aceita.
- **Não dá para confiar tudo ao modelo.** Ele não sabe a data de hoje, que precisa ir no prompt, e pode errar contas. Por isso, regras e cálculos ficam no Java.
- **"Compatível com a OpenAI" não significa idêntico.** A Groq recusava a segunda chamada de cada comando, porque o Spring AI devolvia a ela o raciocínio do modelo. A opção `replay-reasoning-content: false` resolveu.
- **Falhas no meio do caminho importam.** Cada comando que usa uma ferramenta chama a IA duas vezes, e a transação já está salva quando a segunda acontece.
- **Um serviço externo pode ser simulado nos testes.** Um servidor local no lugar da Groq permite testar até o limite de uso esgotado, sem gastar nada.
