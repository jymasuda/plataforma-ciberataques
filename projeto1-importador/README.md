# Projeto 1: Importador de CSV para PostgreSQL

Aplicação Java de linha de comando que lê o arquivo `cybersecurity_attacks.csv` ([Kaggle](https://www.kaggle.com/datasets/teamincribo/cyber-security-attacks?select=cybersecurity_attacks.csv)), valida e converte cada registro em um objeto `AtaqueCibernetico` e o grava no PostgreSQL. Os registros rejeitados vão para um relatório de erros em CSV, e a importação pode ser repetida sem duplicar dados.

Projeto da disciplina **Eletiva - Linguagem de Programação III - Linguagem Java**. Os dados gravados aqui são a base do Projeto 2 (API REST e aplicação Web).

## Sumário

1. [Fluxo da aplicação](#fluxo-da-aplicação)
2. [Tecnologias e versões](#tecnologias-e-versões)
3. [Pré-requisitos](#pré-requisitos)
4. [O arquivo CSV](#o-arquivo-csv)
5. [Configuração do banco](#configuração-do-banco)
6. [Compilar e executar](#compilar-e-executar)
7. [Interpretar o resumo e o relatório de erros](#interpretar-o-resumo-e-o-relatório-de-erros)
8. [Testes](#testes)
9. [Estrutura do código](#estrutura-do-código)
10. [Decisões de projeto](#decisões-de-projeto)
11. [Tabela de mapeamento CSV → classe → coluna](#tabela-de-mapeamento-ataquecibernético)
12. [Integrantes e divisão de tarefas](#integrantes-e-divisão-de-tarefas)

## Fluxo da aplicação

```
                                   (rejeitado)
CSV --> LeitorCsv --> ProcessadorRegistro ----------> relatório de erros (CSV) + log
                      (valida + converte
                       + calcula o hash)
                              |
                              | (aceito)
                              v
                  hash já existe no banco ou no arquivo?
                       |                      |
                      sim                    não
                       |                      |
                  DUPLICADO               lote de 500
                  (só conta)                  |
                                              v
                                  transação por lote --> PostgreSQL
                                              |
                                      (banco recusou o lote)
                                              v
                                  regrava um a um e isola o culpado
                                  --> relatório de erros (etapa GRAVACAO)
```

Cada registro lido termina em **exatamente um** destino, o que gera a igualdade de conferência:

```
lidos = rejeitados + duplicados + falhasDeGravacao + inseridos
```

## Tecnologias e versões

| Tecnologia | Versão |
|---|---|
| Java | 25 |
| Spring Boot | 4.2.0 |
| Spring Data JPA / Hibernate | gerenciado pelo Spring Boot |
| PostgreSQL | 16 ou superior |
| Apache Commons CSV | 1.14.1 |
| Maven (via Maven Wrapper) | 3.10.2 |
| JUnit 5, AssertJ, Mockito | gerenciados pelo `spring-boot-starter-test` |

## Pré-requisitos

- JDK 25, com `JAVA_HOME` apontando para ele (`java -version` deve mostrar `25.x`)
- PostgreSQL 16 ou superior em execução (`psql --version`)
- Git
- O arquivo `cybersecurity_attacks.csv` (veja a próxima seção)

Não é preciso instalar o Maven: o projeto usa o Maven Wrapper (`mvnw.cmd` no Windows, `mvnw` em Linux/macOS).

## O arquivo CSV

O CSV é um dado de terceiros e **não é versionado**. Para executar:

1. Baixe `cybersecurity_attacks.csv` na [página do dataset no Kaggle](https://www.kaggle.com/datasets/teamincribo/cyber-security-attacks) (requer conta gratuita).
2. Coloque-o na pasta `data/` na raiz do repositório (`data/cybersecurity_attacks.csv`).

O arquivo tem 25 colunas e aproximadamente 40.000 registros.

## Configuração do banco

No `psql` ou no pgAdmin, crie o banco da aplicação e o banco usado pelos testes:

```sql
CREATE DATABASE ciberataques;
CREATE DATABASE ciberataques_test;
```

A tabela `ataque_cibernetico` é criada automaticamente pelo Hibernate (`spring.jpa.hibernate.ddl-auto=update`) na primeira execução.

### Credenciais

A aplicação lê o usuário e a senha das variáveis de ambiente `DB_USER` e `DB_PASSWORD`. Se não existirem, usa `postgres` / `postgres`. Para outro usuário, no PowerShell:

```powershell
$env:DB_USER = "meu_usuario"
$env:DB_PASSWORD = "minha_senha"
```

Nunca coloque senhas no repositório.

## Compilar e executar

Na pasta `projeto1-importador`:

```powershell
.\mvnw.cmd clean package -DskipTests
java -jar target\importador-0.0.1-SNAPSHOT.jar --arquivo=data\cybersecurity_attacks.csv
```

> O `-DskipTests` pula os testes, que exigem o banco `ciberataques_test` (veja [Testes](#testes)). Sem essa opção, o `package` também roda os testes.

O parâmetro `--arquivo` é obrigatório. Sem ele, ou com um arquivo inexistente, o programa mostra uma mensagem e termina com código de saída `1`.

### Arquivos gerados

| Caminho | Conteúdo |
|---|---|
| `logs/importador.log` | Histórico da execução (início, fim, lotes que falharam, erros graves) |
| `relatorios/erros-AAAAMMDD-HHmmss.csv` | Relatório de erros, um arquivo por execução |

As duas pastas são criadas automaticamente e estão no `.gitignore`.

## Interpretar o resumo e o relatório de erros

### Resumo no console

```
===== RESUMO DA IMPORTAÇÃO =====
Registros lidos ........ 40000
Rejeitados ............. 0
Duplicados ignorados ... 0
Falhas de gravação ..... 0
Inseridos .............. 40000
Relatório de erros ..... nenhum erro
Duração ................ 12 s
```

| Linha | Significado |
|---|---|
| Registros lidos | Registros de dados do CSV (o cabeçalho não conta) |
| Rejeitados | Não passaram na validação ou na conversão |
| Duplicados ignorados | O hash já existia no banco ou em um registro anterior do mesmo arquivo |
| Falhas de gravação | Eram válidos, mas o banco os recusou |
| Inseridos | Gravados com sucesso |
| Relatório de erros | Caminho do arquivo, ou "nenhum erro" (nesse caso nenhum arquivo é criado) |

### Relatório de erros

CSV com separador `;`, em UTF-8 (para abrir no Excel, use *Dados > De Texto/CSV* e escolha UTF-8):

```
registro;etapa;coluna;valor_recebido;motivo
2;VALIDACAO;Source IP Address;999.1.1.1;IPv4 inválido
2;VALIDACAO;Source Port;70000;deve estar entre 0 e 65535
3;CONVERSAO;(linha inteira);;número de colunas diferente do cabeçalho
```

| Coluna | Descrição |
|---|---|
| `registro` | Número do registro de dados (1 é a primeira linha depois do cabeçalho) |
| `etapa` | `VALIDACAO`, `CONVERSAO`, `GRAVACAO` ou `OUTRO` |
| `coluna` | Coluna do CSV com problema |
| `valor_recebido` | Valor encontrado |
| `motivo` | Explicação do problema |

Um registro com vários problemas gera **várias linhas** no relatório (uma por regra violada).

### Código de saída

| Código | Situação |
|---|---|
| `0` | Importação concluída (mesmo com registros rejeitados ou duplicados) |
| `1` | Importação não realizada: argumento ausente, arquivo inexistente, cabeçalho inválido ou falha de leitura/escrita |

Para conferir no PowerShell, logo após a execução:

```powershell
echo $LASTEXITCODE
```

## Testes

```powershell
.\mvnw.cmd clean verify
```

**Antes de rodar:** o PostgreSQL precisa estar ligado e o banco `ciberataques_test` precisa existir (veja [Configuração do banco](#configuração-do-banco)). Os testes de integração usam esse banco por meio do perfil `test` (`src/test/resources/application-test.properties`) e **nunca** tocam o banco `ciberataques`. Como proteção extra, cada teste de integração confere que a URL termina em `_test` antes de limpar a tabela.

| Tipo | O que cobre |
|---|---|
| Unitários | Conversor, hash, validadores (rede e composto), processador, leitor de CSV, relatório de erros e código de saída do runner |
| Integração | Importação completa no PostgreSQL: arquivo válido, reimportação sem duplicar, arquivo com erros gerando relatório, linha repetida no próprio arquivo, importação parcial e cabeçalho inválido |

Os testes usam arquivos CSV pequenos gerados em tempo de execução (classe `CsvDeTeste`), nunca o arquivo de 40 mil linhas.

## Estrutura do código

Pacote base: `com.masuda.importador`

| Pacote | Responsabilidade |
|---|---|
| `cli` | `ImportadorRunner`: lê os argumentos, mostra o resumo e define o código de saída |
| `config` | `ImportadorConfig`: monta os beans (leitor, conversor, validadores, processador) |
| `csv` | `LeitorCsv`, `ConversorAtaque` e `HashRegistro` |
| `validacao` | Interface `Validador`, classe abstrata `ValidadorBase`, validadores concretos e `ValidadorComposto` |
| `excecao` | Hierarquia de exceções da importação |
| `model` | Entidade `AtaqueCibernetico`, *value objects* (`EnderecoIp`, `Porta`), enums e conversores JPA |
| `repository` | `AtaqueRepository` (Spring Data JPA) |
| `service` | `ImportacaoService`, `ProcessadorRegistro` e `ResumoImportacao` |
| `relatorio` | `RelatorioErros`: escrita do CSV de erros |

## Decisões de projeto

### Orientação a objetos

- **Interface + classe abstrata (Template Method):** `Validador<T>` define o contrato; `ValidadorBase<T>` implementa `validar` como método `final` e obriga as filhas a implementar `validarCampos`, além de oferecer métodos auxiliares. Os validadores concretos são `ValidadorDeRede`, `ValidadorDeDominio`, `ValidadorDeMetricas` e `ValidadorDeTextos`.
- **Composição:** `ValidadorComposto` recebe a lista de validadores e junta os erros de todos. Assim, um registro com três problemas gera três erros, e não apenas o primeiro.
- **Value objects:** `EnderecoIp` e `Porta` são `record`s que só existem em estado válido, e são gravados no banco por `AttributeConverter`.
- **Enums com conversão do CSV:** `Protocolo`, `TipoPacote`, `TipoTrafego`, `TipoAtaque`, `AcaoTomada` e `NivelSeveridade` têm o método `deCsv`, que aceita o texto do arquivo sem diferenciar maiúsculas e minúsculas.
- **Sem Lombok:** construtores, getters, `equals`/`hashCode` e `toString` foram escritos à mão. O `equals`/`hashCode` da entidade usa `hashRegistro`, e não o `id`.

### Exceções

- Todas herdam de `ImportacaoException`, que estende `RuntimeException` (**unchecked**). Para erros de dados de uma linha, isso deixa o código mais limpo, sem `throws` em cada método da cadeia de processamento.
- `ArquivoInvalidoException`: cabeçalho diferente de 25 colunas. **Aborta** a importação (código de saída 1).
- `ConversaoException` (expõe `coluna`, `valor` e `motivo`) e `RegistroInvalidoException` (carrega a lista de erros): **descartam só o registro**, que vai para o relatório.
- A validação roda **antes** da conversão. Assim, uma porta `abc` é reportada pelo validador, com todos os outros problemas do registro, em vez de estourar uma exceção de conversão.

### Transação por lote e isolamento de falhas

- Os registros são gravados em lotes de 500, cada lote em **sua própria transação** (`TransactionTemplate`). Com uma transação única, um erro do banco no lote 37 desfaria também os 36 anteriores, e não seria possível continuar.
- Se um lote é recusado, ele é regravado **registro a registro**, com objetos reconstruídos a partir do `CSVRecord` original (o Hibernate já atribuiu `id` aos objetos do lote que falhou, e reutilizá-los causaria erro de `merge`). Os bons entram, e o culpado vai para o relatório com a etapa `GRAVACAO`.
- **Consequência:** uma importação interrompida pode deixar o banco parcialmente preenchido. Isso é aceitável porque a reexecução é segura (veja a seção seguinte).

### Idempotência (sem duplicidades)

- **Definição de "mesmo registro":** hash SHA-256 dos 25 valores **originais** (texto cru do CSV), unidos por um separador improvável (`\u001F`). Usar o texto cru mantém o hash estável mesmo que a lógica de conversão mude. Linhas 100% idênticas contam como um único registro.
- **Defesa em duas camadas:**
    1. *Aplicação:* antes de ler o arquivo, todos os hashes do banco são carregados em um `Set`. Cada registro válido passa por `set.add(hash)`; se devolve `false`, é duplicado. Isso detecta duplicatas **contra o banco** e **dentro do próprio arquivo** no mesmo passo.
    2. *Banco:* índice `UNIQUE` em `hash_registro`, como garantia final.
- **Duplicados não são erros:** são contados no resumo e registrados só em nível `DEBUG`, sem entrar no relatório de erros. Reimportar o mesmo arquivo é um uso normal.
- **Rejeitados repetem:** um registro inválido nunca entra no banco, então é rejeitado de novo (e reaparece no novo relatório) a cada execução.
- **Detalhe conhecido:** o hash entra no `Set` quando o registro é aceito para o lote, e não quando é gravado. Se a gravação falhar, uma cópia idêntica mais adiante no mesmo arquivo será contada como duplicada, em vez de falhar de novo pelo mesmo motivo.
- **Ligação com o Projeto 2:** a exclusão lógica da API mantém o `hash_registro`, então reimportar o CSV não "ressuscita" registros excluídos.

### Relatório de erros × log

| | Relatório de erros | Log (`logs/importador.log`) |
|---|---|---|
| Para quem | Quem fornece ou corrige os dados | Quem opera ou depura o programa |
| Conteúdo | Cada registro rejeitado, com coluna, valor e motivo | O que o programa fez: início, fim, lote que falhou, erros graves |
| Escrita | Durante a leitura, sem guardar os erros em memória | Contínua |

Níveis de log: `INFO` (início e resumo final), `WARN` (lote que falhou e será regravado um a um), `ERROR` (importação abortada), `DEBUG` (detalhe de cada rejeitado e duplicado, desligado por padrão). Para ver o detalhe, altere `logging.level.com.masuda.importador` para `DEBUG` no `application.properties`.

### Banco de dados e desempenho

- **`SEQUENCE` em vez de `IDENTITY`:** com `IDENTITY`, o Hibernate desativa a gravação em lote. A sequência usa `allocationSize = 50`, e o `application.properties` define `hibernate.jdbc.batch_size=500` e `order_inserts=true`.
- **Campos longos** (`payload`, `informacao_dispositivo`, `geolocalizacao`, `alertas`) usam `TEXT`.
- **Índices** em `tipo_ataque`, `nivel_severidade` e `timestamp`, pensando nos filtros do Projeto 2.
- **`ddl-auto=update`** é suficiente para este trabalho. Em um sistema real, seria usada uma ferramenta de migração (Flyway ou Liquibase).

## Tabela de mapeamento AtaqueCibernético

| # | Coluna no CSV | Atributo Java | Tipo Java | Pode ser vazio? | Observações |
|---|---|---|---|---|---|
| 1 | Timestamp | `timestamp` | `LocalDateTime` | Não | Formato `yyyy-MM-dd HH:mm:ss` |
| 2 | Source IP Address | `ipOrigem` | `EnderecoIp` (record) | Não | Validar IPv4 |
| 3 | Destination IP Address | `ipDestino` | `EnderecoIp` (record) | Não | Validar IPv4 |
| 4 | Source Port | `portaOrigem` | `Porta` (record) | Não | 0 a 65535 |
| 5 | Destination Port | `portaDestino` | `Porta` (record) | Não | 0 a 65535 |
| 6 | Protocol | `protocolo` | `Protocolo` (enum) | Não | TCP, UDP, ICMP |
| 7 | Packet Length | `tamanhoPacote` | `Integer` | Não | Maior que 0 |
| 8 | Packet Type | `tipoPacote` | `TipoPacote` (enum) | Não | Data, Control |
| 9 | Traffic Type | `tipoTrafego` | `TipoTrafego` (enum) | Não | HTTP, DNS, FTP |
| 10 | Payload Data | `payload` | `String` | Não | **Texto longo** (`TEXT`) |
| 11 | Malware Indicators | `indicadoresMalware` | `String` | **Sim** | Vazio = sem indicador |
| 12 | Anomaly Scores | `pontuacaoAnomalia` | `Double` | Não | Faixa 0 a 100 |
| 13 | Alerts/Warnings | `alertas` | `String` | **Sim** | Vazio = sem alerta |
| 14 | Attack Type | `tipoAtaque` | `TipoAtaque` (enum) | Não | Malware, DDoS, Intrusion |
| 15 | Attack Signature | `assinaturaAtaque` | `String` | Não | |
| 16 | Action Taken | `acaoTomada` | `AcaoTomada` (enum) | Não | Logged, Blocked, Ignored |
| 17 | Severity Level | `nivelSeveridade` | `NivelSeveridade` (enum) | Não | Low, Medium, High |
| 18 | User Information | `informacaoUsuario` | `String` | Não | |
| 19 | Device Information | `informacaoDispositivo` | `String` | Não | **Texto longo** (user-agent) |
| 20 | Network Segment | `segmentoRede` | `String` | Não | |
| 21 | Geo-location Data | `geolocalizacao` | `String` | Não | Formato "Cidade, Estado" |
| 22 | Proxy Information | `informacaoProxy` | `String` | **Sim** | |
| 23 | Firewall Logs | `logsFirewall` | `String` | **Sim** | |
| 24 | IDS/IPS Alerts | `alertasIdsIps` | `String` | **Sim** | |
| 25 | Log Source | `fonteLog` | `String` | Não | |

Além das 25 colunas, a classe tem:

- `id` (`Long`): chave primária gerada pelo banco;
- `hashRegistro` (`String`): identificador de unicidade (SHA-256, 64 caracteres, índice `UNIQUE`).

A tabela `ataque_cibernetico` tem, portanto, 27 colunas.

## Integrantes e divisão de tarefas

| Integrante               | Responsabilidades                                      |
|--------------------------|--------------------------------------------------------|
| Jade Yume Camargo Masuda | Todos os critérios do Projeto 1 + Suporte no projeto 2 |
| Gabriel Barros Silva     | Suporte no projeto 1 + Todos os critérios do Projeto 2 |