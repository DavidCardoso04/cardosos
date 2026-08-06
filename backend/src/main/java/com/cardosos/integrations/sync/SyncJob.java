package com.cardosos.integrations.sync;

public interface SyncJob {

    SyncSource source();

    /** Corre a sincronização e devolve o número de itens sincronizados. Lança exceção em falha. */
    int run();
}
