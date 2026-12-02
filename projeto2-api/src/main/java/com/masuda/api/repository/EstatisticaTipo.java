package com.masuda.api.repository;

import com.masuda.api.model.TipoAtaque;

public interface EstatisticaTipo {
    TipoAtaque getTipoAtaque();
    Long getTotal();
    Double getMediaAnomalia();
}