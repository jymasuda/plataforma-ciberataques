package com.masuda.api.model;

import com.masuda.api.dto.AtaqueRequest;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "ataque_cibernetico", indexes = {
        @Index(name = "idx_ataque_tipo", columnList = "tipo_ataque"),
        @Index(name = "idx_ataque_severidade", columnList = "nivel_severidade"),
        @Index(name = "idx_ataque_timestamp", columnList = "timestamp")
})
@SQLRestriction("excluido = false")
public class AtaqueCibernetico {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "ataque_seq")
    @SequenceGenerator(name = "ataque_seq", sequenceName = "ataque_seq", allocationSize = 50)
    private Long id;

    @Column(name = "hash_registro", nullable = false, unique = true, length = 64)
    private String hashRegistro;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "ip_origem", nullable = false, length = 45)
    private EnderecoIp ipOrigem;

    @Column(name = "ip_destino", nullable = false, length = 45)
    private EnderecoIp ipDestino;

    @Column(name = "porta_origem", nullable = false)
    private Porta portaOrigem;

    @Column(name = "porta_destino", nullable = false)
    private Porta portaDestino;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Protocolo protocolo;

    @Column(name = "tamanho_pacote", nullable = false)
    private Integer tamanhoPacote;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_pacote", nullable = false, length = 10)
    private TipoPacote tipoPacote;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_trafego", nullable = false, length = 10)
    private TipoTrafego tipoTrafego;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String payload;

    @Column(name = "indicadores_malware")
    private String indicadoresMalware;

    @Column(name = "pontuacao_anomalia", nullable = false)
    private Double pontuacaoAnomalia;

    @Column(columnDefinition = "TEXT")
    private String alertas;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_ataque", nullable = false, length = 20)
    private TipoAtaque tipoAtaque;

    @Column(name = "assinatura_ataque", nullable = false)
    private String assinaturaAtaque;

    @Enumerated(EnumType.STRING)
    @Column(name = "acao_tomada", nullable = false, length = 10)
    private AcaoTomada acaoTomada;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_severidade", nullable = false, length = 10)
    private NivelSeveridade nivelSeveridade;

    @Column(name = "informacao_usuario", nullable = false)
    private String informacaoUsuario;

    @Column(columnDefinition = "TEXT", name = "informacao_dispositivo", nullable = false)
    private String informacaoDispositivo;

    @Column(name = "segmento_rede", nullable = false)
    private String segmentoRede;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String geolocalizacao;

    @Column(name = "informacao_proxy")
    private String informacaoProxy;

    @Column(name = "logs_firewall")
    private String logsFirewall;

    @Column(name = "alertas_ids_ips")
    private String alertasIdsIps;

    @Column(name = "fonte_log", nullable = false)
    private String fonteLog;

    @Column(nullable = false, columnDefinition = "boolean not null default false")
    private boolean excluido = false;

    @Column(name = "excluido_em")
    private LocalDateTime excluidoEm;

    public void excluirLogicamente() {
        this.excluido = true;
        this.excluidoEm = LocalDateTime.now();
    }

    protected AtaqueCibernetico() {
    }

    public AtaqueCibernetico(String hashRegistro, LocalDateTime timestamp, EnderecoIp ipOrigem, EnderecoIp ipDestino, Porta portaOrigem, Porta portaDestino, Protocolo protocolo, Integer tamanhoPacote, TipoPacote tipoPacote, TipoTrafego tipoTrafego, String payload, String indicadoresMalware, Double pontuacaoAnomalia, String alertas, TipoAtaque tipoAtaque, String assinaturaAtaque, AcaoTomada acaoTomada, NivelSeveridade nivelSeveridade, String informacaoUsuario, String informacaoDispositivo, String segmentoRede, String geolocalizacao, String informacaoProxy, String logsFirewall, String alertasIdsIps, String fonteLog) {
        this.hashRegistro = obrigatorio(hashRegistro, "hashRegistro");
        this.timestamp = obrigatorio(timestamp, "timestamp");
        this.ipOrigem = obrigatorio(ipOrigem, "ipOrigem");
        this.ipDestino = obrigatorio(ipDestino, "ipDestino");
        this.portaOrigem = obrigatorio(portaOrigem, "portaOrigem");
        this.portaDestino = obrigatorio(portaDestino, "portaDestino");
        this.protocolo = obrigatorio(protocolo, "protocolo");
        this.tamanhoPacote = obrigatorio(tamanhoPacote, "tamanhoPacote");
        if (this.tamanhoPacote <= 0) {
            throw new IllegalArgumentException(
                    "Tamanho do pacote deve ser maior que 0, obtido: " + tamanhoPacote);
        }
        this.tipoPacote = obrigatorio(tipoPacote, "tipoPacote");
        this.tipoTrafego = obrigatorio(tipoTrafego, "tipoTrafego");
        this.payload = obrigatorio(payload, "payload");
        this.indicadoresMalware = indicadoresMalware;
        this.pontuacaoAnomalia = obrigatorio(pontuacaoAnomalia, "pontuacaoAnomalia");
        if (this.pontuacaoAnomalia < 0 || this.pontuacaoAnomalia > 100) {
            throw new IllegalArgumentException(
                    "Pontuação de anomalia deve estar entre 0 e 100, obtido: " + pontuacaoAnomalia);
        }
        this.alertas = alertas;
        this.tipoAtaque = obrigatorio(tipoAtaque, "tipoAtaque");
        this.assinaturaAtaque = obrigatorio(assinaturaAtaque, "assinaturaAtaque");
        this.acaoTomada = obrigatorio(acaoTomada, "acaoTomada");
        this.nivelSeveridade = obrigatorio(nivelSeveridade, "nivelSeveridade");
        this.informacaoUsuario = obrigatorio(informacaoUsuario, "informacaoUsuario");
        this.informacaoDispositivo = obrigatorio(informacaoDispositivo, "informacaoDispositivo");
        this.segmentoRede = obrigatorio(segmentoRede, "segmentoRede");
        this.geolocalizacao = obrigatorio(geolocalizacao, "geolocalizacao");
        this.informacaoProxy = informacaoProxy;
        this.logsFirewall = logsFirewall;
        this.alertasIdsIps = alertasIdsIps;
        this.fonteLog = obrigatorio(fonteLog, "fonteLog");
    }

    private static <T> T obrigatorio(T valor, String campo) {
        if (valor == null)
            throw new IllegalArgumentException("Campo obrigatório ausente: " + campo);
        return valor;
    }

    private static String obrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank())
            throw new IllegalArgumentException("Campo obrigatório ausente: " + campo);
        return valor;
    }

    public Long getId() {
        return id;
    }

    public String getHashRegistro() {
        return hashRegistro;
    }

    public String getFonteLog() {
        return fonteLog;
    }

    public String getAlertasIdsIps() {
        return alertasIdsIps;
    }

    public String getLogsFirewall() {
        return logsFirewall;
    }

    public String getInformacaoProxy() {
        return informacaoProxy;
    }

    public String getGeolocalizacao() {
        return geolocalizacao;
    }

    public String getSegmentoRede() {
        return segmentoRede;
    }

    public String getInformacaoDispositivo() {
        return informacaoDispositivo;
    }

    public String getInformacaoUsuario() {
        return informacaoUsuario;
    }

    public NivelSeveridade getNivelSeveridade() {
        return nivelSeveridade;
    }

    public AcaoTomada getAcaoTomada() {
        return acaoTomada;
    }

    public String getAssinaturaAtaque() {
        return assinaturaAtaque;
    }

    public TipoAtaque getTipoAtaque() {
        return tipoAtaque;
    }

    public String getAlertas() {
        return alertas;
    }

    public Double getPontuacaoAnomalia() {
        return pontuacaoAnomalia;
    }

    public String getIndicadoresMalware() {
        return indicadoresMalware;
    }

    public String getPayload() {
        return payload;
    }

    public TipoTrafego getTipoTrafego() {
        return tipoTrafego;
    }

    public TipoPacote getTipoPacote() {
        return tipoPacote;
    }

    public Integer getTamanhoPacote() {
        return tamanhoPacote;
    }

    public Protocolo getProtocolo() {
        return protocolo;
    }

    public Porta getPortaDestino() {
        return portaDestino;
    }

    public Porta getPortaOrigem() {
        return portaOrigem;
    }

    public EnderecoIp getIpDestino() {
        return ipDestino;
    }

    public EnderecoIp getIpOrigem() {
        return ipOrigem;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }


    public void atualizarDados(AtaqueRequest r) {
        this.timestamp = r.timestamp();
        this.ipOrigem = new EnderecoIp(r.ipOrigem());
        this.ipDestino = new EnderecoIp(r.ipDestino());
        this.portaOrigem = new Porta(r.portaOrigem());
        this.portaDestino = new Porta(r.portaOrigem());
        this.protocolo = r.protocolo();
        this.tamanhoPacote = r.tamanhoPacote();
        this.tipoPacote = r.tipoPacote();
        this.tipoTrafego = r.tipoTrafego();
        this.payload = r.payload();
        this.indicadoresMalware = r.indicadoresMalware();
        this.pontuacaoAnomalia = r.pontuacaoAnomalia();
        this.alertas = r.alertas();
        this.tipoAtaque = r.tipoAtaque();
        this.assinaturaAtaque = r.assinaturaAtaque();
        this.acaoTomada = r.acaoTomada();
        this.nivelSeveridade = r.nivelSeveridade();
        this.informacaoUsuario = r.informacaoUsuario();
        this.informacaoDispositivo = r.informacaoDispositivo();
        this.segmentoRede = r.segmentoRede();
        this.geolocalizacao = r.geolocalizacao();
        this.informacaoProxy = r.informacaoProxy();
        this.logsFirewall = r.logsFirewall();
        this.alertasIdsIps = r.alertasIdsIps();
        this.fonteLog = r.fonteLog();
    }

    @Override
    public String toString() {
        return "AtaqueCibernetico{" +
                "id=" + id +
                ", hashRegistro='" + hashRegistro + '\'' +
                ", timestamp=" + timestamp +
                ", ipOrigem=" + ipOrigem +
                ", ipDestino=" + ipDestino +
                ", portaOrigem=" + portaOrigem +
                ", portaDestino=" + portaDestino +
                ", protocolo=" + protocolo +
                ", tamanhoPacote=" + tamanhoPacote +
                ", tipoPacote=" + tipoPacote +
                ", tipoTrafego=" + tipoTrafego +
                ", indicadoresMalware='" + indicadoresMalware + '\'' +
                ", pontuacaoAnomalia=" + pontuacaoAnomalia +
                ", alertas='" + alertas + '\'' +
                ", tipoAtaque=" + tipoAtaque +
                ", assinaturaAtaque='" + assinaturaAtaque + '\'' +
                ", acaoTomada=" + acaoTomada +
                ", nivelSeveridade=" + nivelSeveridade +
                ", informacaoUsuario='" + informacaoUsuario + '\'' +
                ", informacaoDispositivo='" + informacaoDispositivo + '\'' +
                ", segmentoRede='" + segmentoRede + '\'' +
                ", geolocalizacao='" + geolocalizacao + '\'' +
                ", informacaoProxy='" + informacaoProxy + '\'' +
                ", logsFirewall='" + logsFirewall + '\'' +
                ", alertasIdsIps='" + alertasIdsIps + '\'' +
                ", fonteLog='" + fonteLog + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AtaqueCibernetico that = (AtaqueCibernetico) o;
        return Objects.equals(hashRegistro, that.hashRegistro);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(hashRegistro);
    }
}
