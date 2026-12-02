package com.masuda.api.service;

import com.masuda.api.dto.AtaqueRequest;
import com.masuda.api.dto.AtaqueResponse;
import com.masuda.api.dto.FiltroAtaque;
import com.masuda.api.exception.ConflitoException;
import com.masuda.api.exception.RecursoNaoEncontradoException;
import com.masuda.api.model.AtaqueCibernetico;
import com.masuda.api.model.EnderecoIp;
import com.masuda.api.model.HashRegistro;
import com.masuda.api.model.Porta;
import com.masuda.api.repository.AtaqueRepository;
import com.masuda.api.repository.AtaqueSpecs;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AtaqueService {

    private final AtaqueRepository repository;

    public AtaqueService(AtaqueRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public AtaqueResponse buscarPorId(Long id) {
        return repository.findById(id)
                .map(AtaqueResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Ataque com ID " + id + " não encontrado."));
    }

    private AtaqueCibernetico buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Ataque com ID " + id + " não encontrado."));
    }

    @Transactional(readOnly = true)
    public List<AtaqueResponse> listar(FiltroAtaque filtro) {
        Pageable primeiros20 = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "timestamp"));

        return repository.findAll(AtaqueSpecs.comFiltros(filtro), primeiros20)
                .map(AtaqueResponse::de)
                .getContent();
    }

    @Transactional
    public AtaqueResponse criar(AtaqueRequest r) {
        String hash = HashRegistro.calcular(r);

        if (repository.existsByHashRegistro(hash)) {
            throw new ConflitoException("Já existe um registro com os mesmos dados.");
        }

        AtaqueCibernetico novo = new AtaqueCibernetico(
                hash, r.timestamp(), new EnderecoIp(r.ipOrigem()), new EnderecoIp(r.ipDestino()),
                new Porta(r.portaOrigem()), new Porta(r.portaDestino()), r.protocolo(), r.tamanhoPacote(),
                r.tipoPacote(), r.tipoTrafego(), r.payload(), r.indicadoresMalware(),
                r.pontuacaoAnomalia(), r.alertas(), r.tipoAtaque(), r.assinaturaAtaque(),
                r.acaoTomada(), r.nivelSeveridade(), r.informacaoUsuario(),
                r.informacaoDispositivo(), r.segmentoRede(), r.geolocalizacao(),
                r.informacaoProxy(), r.logsFirewall(), r.alertasIdsIps(), r.fonteLog());

        try {
            return AtaqueResponse.de(repository.saveAndFlush(novo));
        } catch (DataIntegrityViolationException e) {
            throw new ConflitoException("Já existe um registro com os mesmos dados.");
        }
    }

    @Transactional
    public AtaqueResponse atualizar(Long id, AtaqueRequest r) {
        AtaqueCibernetico ataque = buscarEntidade(id);
        ataque.atualizarDados(r);
        return AtaqueResponse.de(repository.save(ataque));
    }

    @Transactional
    public void excluir(Long id){
        AtaqueCibernetico ataque = buscarEntidade(id);
        ataque.excluirLogicamente();

        repository.save(ataque);
    }
}