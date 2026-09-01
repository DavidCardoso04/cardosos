-- A seccao Stack eram trinta chips todos iguais: nada ali dizia o que a pessoa sabe
-- melhor. O destaque e editorial e nao derivado das percentagens do GitHub — o que se
-- domina nao e o mesmo que aquilo em que se escreveu mais linhas.
alter table portfolio_tech_stack
    add column is_featured boolean not null default false;
