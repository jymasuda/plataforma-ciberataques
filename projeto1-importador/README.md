## Tabela de Mapeamento AtaqueCibernético

| #  | Coluna no CSV          | Atributo Java           | Tipo Java                | Pode ser vazio? | Observações                   |
|----|------------------------|-------------------------|--------------------------|-----------------|-------------------------------|
| 1  | Timestamp              | `timestamp`             | `LocalDateTime`          | Não             | Formato `yyyy-MM-dd HH:mm:ss` |
| 2  | Source IP Address      | `ipOrigem`              | `EnderecoIp` (record)    | Não             | Validar IPv4                  |
| 3  | Destination IP Address | `ipDestino`             | `EnderecoIp` (record)    | Não             | Validar IPv4                  |
| 4  | Source Port            | `portaOrigem`           | `Porta` (record)         | Não             | 0 a 65535                     |
| 5  | Destination Port       | `portaDestino`          | `Porta` (record)         | Não             | 0 a 65535                     |
| 6  | Protocol               | `protocolo`             | `Protocolo` (enum)       | Não             | TCP, UDP, ICMP                |
| 7  | Packet Length          | `tamanhoPacote`         | `Integer`                | Não             | Maior que 0                   |
| 8  | Packet Type            | `tipoPacote`            | `TipoPacote`(enum)       | Não             | Data, Control                 |
| 9  | Traffic Type           | `tipoTrafego`           | `TipoTrafego` (enum)     | Não             | HTTP, DNS FTP                 |
| 10 | Payload Data           | `payload`               | `String`                 | Não             | **Texto longo** (`TEXT`)      |
| 11 | Malware Indicators     | `indicadoresMalware`    | `String`                 | **Sim**         | Vazio = sem indicador         |
| 12 | Anomaly Scores         | `pontuacaoAnomalia`     | `Double`                 | Não             | Faixa 0 a 100                 |
| 13 | Alerts/Warnings        | `alertas`               | `String`                 | **Sim**         | Vazio = sem alerta            |
| 14 | Attack Type            | `tipoAtaque`            | `TipoAtaque` (enum)      | Não             | Malware, DDoS, Intrusion      |
| 15 | Attack Signature       | `assinaturaAtaque`      | `String`                 | Não             |                               |
| 16 | Action Taken           | `acaoTomada`            | `AcaoTomada` (enum)      | Não             | Logged, Blocked, Ignored      |
| 17 | Severity Level         | `nivelSeveridade`       | `NivelSeveridade` (enum) | Não             | 	Low, Medium, High            |
| 18 | User Information       | `informacaoUsuario`     | `String`                 | Não             |                               |
| 19 | Device Information     | `informacaoDispositivo` | `String`                 | Não             | **Texto longo** (user-agent)  |
| 20 | Network Segment        | `segmentoRede`          | `String`                 | Não             |                               |
| 21 | Geo-location Data      | `geolocalizacao`        | `String`                 | Não             | Formato "Cidade, Estado"      |
| 22 | Proxy Information      | `informacaoProxy`       | `String`                 | **Sim**         |                               |
| 23 | Firewall Logs          | `logsFirewall`          | `String`                 | **Sim**         |                               |
| 24 | IDS/IPS Alerts         | `alertasIdsIps`         | `String`                 | **Sim**         |                               |
| 25 | Log Source             | `fonteLog`              | `String`                 | Não             |                               |

Além das 25 colunas, a classe tem:

- `id` (`Long`) — chave primária gerada pelo banco;
- `hashRegistro` (`String`) — identificador de unicidade.