package com.cardosos.integrations.spotify;

/** O que o cartao "AGORA" precisa de saber sobre o que esta a tocar. */
public record NowPlayingDto(String title, String artist, String album, String url,
                            int progressMs, int durationMs) {
}
