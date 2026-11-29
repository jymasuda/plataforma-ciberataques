package com.masuda.importador.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class AtaqueCibernetico {
    private Long id;
    private String hashRegistro;
    private LocalDateTime timestamp; // yyyy-MM-dd HH:mm:ss
    private EnderecoIp ipOrigem;
    private EnderecoIp ipDestino;
    private Porta portaOrigem;
    private Porta portaDestino;
    private Protocolo protocolo;
    private Integer tamanhoPacote;
    private TipoPacote tipoPacote;
    private TipoTrafego tipoTrafego;
    private String payload;
    private String indicadoresMalware;
    private Double pontuacaoAnomalia;
    private String alertas;
    private TipoAtaque tipoAtaque;
    private String assinaturaAtaque;
    private AcaoTomada acaoTomada;
    private NivelSeveridade nivelSeveridade;
    private String informacaoUsuario;
    private String informacaoDispositivo;
    private String segmentoRede;
    private String geolocalizacao;
    private String informacaoProxy;
    private String logsFirewall;
    private String alertasIdsIps;
    private String fonteLog;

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
