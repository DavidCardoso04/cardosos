-- Motivações (textarea, uma por linha) e uma linha "fora do código" na ficha da
-- página Sobre. Nullable de propósito: a secção some se estiver vazia, e o painel
-- tem de conseguir limpar o que já lá estava.
alter table portfolio_profile
    add column motivations_pt text,
    add column motivations_en text,
    add column beyond_code_pt varchar(160),
    add column beyond_code_en varchar(160);
