package com.cardosos.integrations.sync;

public interface SyncJob {

    SyncSource source();

    /**
     * false quando a fonte esta por configurar (sem chave, por exemplo). O orquestrador e o
     * agendador nao lhe tocam, e nada fica no sync_log — antes a WakaTime sem chave gravava
     * SUCCESS com 0 itens de 2 em 2 horas, e o estado do sistema dizia "live".
     */
    default boolean isEnabled() {
        return true;
    }

    /** Corre a sincronização e devolve o número de itens sincronizados. Lança exceção em falha. */
    int run();
}
