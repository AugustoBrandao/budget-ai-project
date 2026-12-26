[TESTE DE PROGRAMAÇÃO]

Agora é a sua hora de praticar, aprender fazendo e evoluir um projeto completo com Spring Boot e Inteligência Artificial. Neste desafio, você vai trabalhar com uma API Inteligente desenvolvida com Spring AI. O projeto mostra como integrar recursos de IA a uma aplicação Java, mantendo uma arquitetura organizada e pronta para evoluir. Antes de começar, acesse os repositórios do projeto:

Nas aulas, o expert Poiani constrói os principais passos junto com você. Por isso, use o projeto como base, revise os conteúdos sempre que precisar e depois evolua a solução com as suas próprias ideias.

O Que Criar
O objetivo é evoluir uma API de orçamento que usa IA para processar comandos de voz relacionados a transações financeiras. Na prática, o fluxo principal é:

Receber um arquivo de áudio enviado pelo cliente;
Transformar o áudio em texto;
Usar IA para entender a intenção do comando;
Executar uma função real da aplicação;
Criar ou consultar transações financeiras;
Gerar uma resposta final para a pessoa usuária.
O foco não é apenas usar IA. O mais importante é entender como conectar IA com uma aplicação real, respeitando as responsabilidades do código e a organização do projeto.

Como Fazer
Siga o caminho apresentado nas aulas e no repositório. O projeto passa por temas importantes, como:

Configuração do Spring AI;
Integração com modelos de linguagem;
Uso do ChatClient;
Tool Calling para executar funções reais;
Transcrição de áudio em texto;
Geração de voz a partir de texto;
Persistência de dados;
Exposição de endpoints REST;
Evolução e auditoria da API.
Se você ainda está começando, tudo bem. Primeiro, tente executar o projeto como foi apresentado. Depois, escolha uma melhoria simples para implementar.

Ideias Para Evoluir
Depois de entender o projeto base, você pode evoluir a API de diferentes formas.

Adicionar novos tipos de consulta financeira;
Melhorar as respostas geradas pela IA;
Criar novas ferramentas para o Tool Calling;
Adicionar validações antes de salvar uma transação;
Melhorar os endpoints REST;
Criar testes para os principais fluxos;
Documentar melhor como usar a API;
Propor uma nova ideia de assistente usando a mesma base técnica.
Escolha uma evolução compatível com o seu momento. Uma melhoria pequena, bem explicada e funcionando, vale muito mais do que uma ideia grande incompleta.

O Que Entregar
Dê um Fork no repositório do expert ou crie seu próprio repositório no GitHub com a sua versão do projeto. No README.md, explique de forma simples:

O que o projeto faz;
Como executar a aplicação;
Qual melhoria você implementou;
Quais tecnologias foram usadas;
Como testar o fluxo principal;
O que você aprendeu durante o desafio.
Se você fez prints, exemplos de requisições, testes ou anotações, inclua também. Isso ajuda a mostrar seu processo de aprendizagem.

Resultado Esperado
Ao final, você terá um projeto prático mostrando como usar Spring Boot e Spring AI para criar uma API inteligente com recursos de texto, áudio e execução de funções reais.

Comece pelo projeto base, avance com calma e evolua um passo de cada vez. O importante é entender o fluxo, testar a solução e mostrar claramente o que você construiu.

Bons estudos e bom projeto 🚀

[PLANEJAMENTO DO PROJETO]

1- Qual projeto faremos? Quais será o seu objetivo e suas funções? 

**Projeto: Budget AI, uma API de controle de gastos por voz**

**Objetivo**

Permitir que a pessoa registre e consulte seus gastos falando, sem preencher formulários. A API recebe um áudio, entende o pedido com IA, executa a ação no banco de dados e responde em áudio.

Exemplos de comandos:

- "Gastei 45 reais no mercado hoje" → cria uma transação
- "Quais foram meus gastos com transporte?" → lista as transações da categoria
- "Quanto gastei este mês?" → retorna o total e o resumo por categoria

**Funções**

1. Registrar um gasto, por voz ou por JSON.
2. Listar gastos por categoria.
3. Resumir os gastos de um período, com total geral e total por categoria (**melhoria em relação ao projeto base**).
4. Validar os dados antes de salvar: valor maior que zero, descrição obrigatória, categoria existente e data não futura (**melhoria em relação ao projeto base**).

**Fluxo principal**

1. O cliente envia o áudio para a API.
2. O áudio é transcrito em texto.
3. O `ChatClient` interpreta o texto e escolhe a ferramenta (Tool Calling).
4. A ferramenta chama o serviço da aplicação, que valida os dados e acessa o banco.
5. A IA monta a resposta com o resultado da ferramenta.
6. A resposta é convertida em voz e devolvida ao cliente.

A IA apenas interpreta o pedido e redige a resposta. As validações e os cálculos ficam no código Java, para que os valores não dependam do modelo.

**Endpoints**

| Método | Rota | Função |
|---|---|---|
| POST | `/transactions/ai` | Recebe o áudio e devolve a resposta em áudio |
| POST | `/transactions` | Cria uma transação via JSON |
| GET | `/transactions?category=MERCADO` | Lista as transações de uma categoria |
| GET | `/transactions/summary?start=2026-12-01&end=2026-12-31` | Resume os gastos do período |

**Ferramentas disponíveis para a IA**

- `createTransaction`: cria uma transação
- `findTransactionsByCategory`: busca transações por categoria
- `getSummary`: calcula o resumo de um período

Como o modelo não sabe a data atual, ela será enviada no prompt para que ele interprete "hoje" e "este mês".

**Entidade principal: `Transaction`**

| Campo | Tipo | Exemplo |
|---|---|---|
| `id` | Long | 1 |
| `description` | String | "Compras no mercado" |
| `amount` | BigDecimal | 45.00 |
| `category` | Enum | MERCADO, TRANSPORTE, MORADIA, SAUDE, LAZER, OUTROS |
| `date` | LocalDate | 2026-12-26 |
| `createdAt` | LocalDateTime | preenchido automaticamente (auditoria) |

**Tecnologias**

- Java 21 e Spring Boot
- Spring AI com o cliente OpenAI apontando para a Groq, que tem API compatível e plano gratuito:
  - Chat e Tool Calling: `openai/gpt-oss-20b`
  - Transcrição: `whisper-large-v3-turbo`
- Geração de voz: comando `say` do macOS (voz Luciana, pt-BR), gratuito e offline, isolado em uma interface `SpeechService` para poder ser trocado depois
- Spring Data JPA com banco H2
- Bean Validation
- JUnit e Mockito para os testes

**Fora do escopo desta versão**

Login, múltiplos usuários, receitas (entradas de dinheiro), interface gráfica e integração com bancos.

[AUGUSTO - COMO EU PLANEJEI EU PLANEJEI ESSE SISTEMA]

- Monorepo contendo os diretórios de front-end e back-end... docker e nginx caso seja necessário. 
- Frontend com HTML, CSS, JavaScript e Typescript, VueJs e axios para executar requisições http
- Acho que a pegada seria transcrever o audio ainda no frontend e apenas fazer a requisição no backend, mais rápido e prático. 
- O backend faz a transação e retorna para o frontend, sem precisar interpretar o texto. 

Tecnologias Frontend
- VueJs com TypeScript
- Axios para chamadas Http
- Vite ou Nginx para transformar em servidor web
- Talvez um Python para fazer os gráficos de transações

Tecnologias Backend
- Java 
- PostgreeSQL
- Docker Compose

**Opinião sobre o planejamento**

A base é boa: monorepo, Vue com TypeScript, Java, PostgreSQL e Docker Compose funcionam bem juntos. Eu mudaria dois pontos: onde o áudio é transcrito e o uso de Python.

| Ideia | Opinião | Motivo |
|---|---|---|
| Monorepo com front-end e back-end | Manter | Um só repositório para entregar e um só README |
| Vue, TypeScript, Vite e Axios | Manter | Suficiente para uma tela simples |
| PostgreSQL com Docker Compose | Manter, no lugar do H2 | Os dados persistem e o ambiente sobe com um comando |
| Transcrever o áudio no frontend | Mudar para o backend | O desafio pede que a API receba o arquivo de áudio e o transforme em texto |
| Backend sem interpretar o texto | Mudar | Interpretar o comando com `ChatClient` e Tool Calling é o centro do desafio |
| Python para os gráficos | Retirar | O Chart.js faz os gráficos no próprio Vue, sem criar um terceiro serviço |
| Vite ou Nginx | Usar os dois | Vite no desenvolvimento e no build; Nginx para servir os arquivos prontos no Docker |

**Sobre a transcrição no frontend**

A ideia é válida e poderia ser mais rápida, mas o reconhecimento de voz do navegador não funciona igual em todos eles. Além disso, o texto transcrito ainda precisaria ser interpretado por uma IA, e essa chamada deve ficar no backend para não expor a chave da API.

O frontend continua simples: grava o áudio, envia para a API e mostra o resultado, sem interpretar nada.

**Sobre a resposta em voz**

O comando `say` só existe no macOS e não funciona dentro de um container Docker, que roda Linux. Com um frontend, o próprio navegador pode ler a resposta em voz alta (`speechSynthesis`), de graça e sem depender do Mac. Assim, `/transactions/ai` passa a devolver JSON em vez de áudio. A contrapartida é que a geração de voz, um dos temas do curso, fica fora do Spring AI; vale explicar essa escolha no README.

**Fluxo ajustado**

1. O Vue grava o áudio e o envia para `POST /transactions/ai`.
2. O backend transcreve o áudio com o Whisper, na Groq.
3. O `ChatClient` interpreta o texto e chama a ferramenta certa.
4. O serviço Java valida os dados e acessa o PostgreSQL.
5. O backend devolve um JSON com a transcrição e a resposta em texto.
6. O Vue mostra a resposta, lê o texto em voz alta e atualiza a lista e o gráfico.

**Estrutura do repositório**

```text
budget-ai-project/
├── backend/             Spring Boot e Spring AI
├── frontend/            Vue, TypeScript e Nginx
├── docker-compose.yml   backend, frontend e PostgreSQL
├── .env.example         variáveis necessárias, sem a chave real
└── README.md
```

**Ordem de construção**

1. Backend com PostgreSQL: criar, listar e resumir transações via JSON.
2. IA: transcrição e Tool Calling, testados com um arquivo de áudio.
3. Testes dos fluxos principais e README.
4. Frontend: gravação, lista de transações e um gráfico por categoria.
5. Docker Compose com todos os serviços.

Ao final da etapa 3 o projeto já pode ser entregue como API. O frontend é um extra e não deve atrasar essa parte.

[CHECKLIST DE DESENVOLVIMENTO]

A checklist está em [checklist.md](checklist.md).
