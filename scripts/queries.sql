-- =====================================================================
-- GABARITO — Exercícios de revisão BD2 (domínio: expedições espeleológicas)
-- Muitas questões admitem mais de uma solução correta e equivalente.
-- =====================================================================


-- =====================================================================
-- PARTE 1 — BÁSICO
-- =====================================================================

-- 1. Pessoas e títulos de expedições com presença confirmada
select p.nome, e.titulo
from pessoa p
         join participacao pa on pa.pessoa_id = p.id
         join expedicao e on e.id = pa.expedicao_id
where pa.presenca_confirmada = true;


-- 2. Cavernas da PB com expedição planejada
-- (interpretação: "planejada" = situacao do enum SituacaoExpedicao = 'PLANEJADA';
--  se a intenção fosse só "já teve qualquer expedição", basta remover o filtro de situacao)
select c.nome_oficial, e.codigo
from caverna c
         join expedicao e on e.caverna_id = c.id
where c.uf = 'PB'
  and e.situacao = 'PLANEJADA';


-- 3. Quantidade de equipamentos por tipo
select tipo, count(*) as quantidade
from equipamento
group by tipo;


-- 4. Valor médio de aquisição por situação operacional
select situacao_operacional, round(avg(valor_aquisicao), 2) as valor_medio_aquisicao
from equipamento
group by situacao_operacional;


-- 5. Guias espeleológicos e expedições em que participaram como GUIA
select p.nome, g.num_credenciamento, e.titulo
from pessoa p
         join guia_espeleologico g on g.id = p.id
         join participacao pa on pa.pessoa_id = p.id
         join expedicao e on e.id = pa.expedicao_id
where pa.papel = 'GUIA';


-- =====================================================================
-- PARTE 2 — INTERMEDIÁRIO
-- =====================================================================

-- 6. Setores com risco de inundação acima da média
select s.denominacao, c.nome_oficial, s.risco_inundacao
from setor s
         join caverna c on c.id = s.caverna_id
where s.risco_inundacao > (select avg(risco_inundacao) from setor);


-- 7. Expedições com mais de R$5.000 em diárias confirmadas
select e.codigo,
       count(pa.id)        as total_participantes,
       sum(pa.valor_diaria) as valor_total_pago
from expedicao e
         join participacao pa on pa.expedicao_id = e.id
where pa.presenca_confirmada = true
group by e.id, e.codigo
having sum(pa.valor_diaria) > 5000.00;


-- 8. Pesquisadores com pelo menos uma coleta PENDENTE
-- (EXISTS evita duplicar o pesquisador caso ele tenha mais de uma coleta pendente)
select p.nome, pe.area_principal_pesquisa
from pessoa p
         join pesquisador pe on pe.id = p.id
where exists (
    select 1
    from coleta_cientifica cc
    where cc.pesquisador_id = pe.id
      and cc.situacao_validacao = 'PENDENTE'
);


-- 9. Expedições sem nenhuma autorização ambiental
select e.codigo, e.objetivo
from expedicao e
where not exists (
    select 1
    from autorizacao_ambiental aa
    where aa.expedicao_id = e.id
);


-- 10. Cavernas com acesso permitido: qtd de setores e profundidade máxima
-- (LEFT JOIN garante que cavernas sem setor apareçam com contagem 0)
select c.id, c.nome_oficial,
       count(s.id)               as quantidade_setores,
       max(s.profundidade_maxima) as profundidade_maxima_setor
from caverna c
         left join setor s on s.caverna_id = c.id
where c.acesso_atualmente_permitido = true
group by c.id, c.nome_oficial;


-- 11. Equipamentos retirados em expedições com orçamento acima da média
select distinct eq.nome, e.codigo
from equipamento eq
         join movimentacao m on m.equipamento_id = eq.id
         join expedicao e on e.id = m.expedicao_id
where e.orcamento_aprovado > (select avg(orcamento_aprovado) from expedicao);


-- 12. Guias por nível de certificação (só níveis com mais de 2 guias)
select g.nivel_certificacao,
       count(g.id)                        as quantidade_guias,
       sum(g.qtd_expedicoes_concluidas)   as total_expedicoes_concluidas
from guia_espeleologico g
group by g.nivel_certificacao
having count(g.id) > 2;


-- =====================================================================
-- PARTE 3 — AVANÇADO
-- =====================================================================

-- 13. Expedições com mais de 1 plano de segurança e pelo menos um exigindo equipe médica
select e.id, e.codigo, count(ps.id) as qtd_planos
from expedicao e
         join plano_seguranca ps on ps.expedicao_id = e.id
group by e.id, e.codigo
having count(ps.id) > 1
   and count(*) filter (where ps.necessidade_equipe_medica = true) > 0;


-- 14. Pesquisadores acima da média de coletas, só considerando quem participou
--     de expedição CONCLUIDA
-- (a "média de uma contagem" exige agrupar primeiro numa CTE, depois tirar avg())
with coletas_por_pesquisador as (
    select pesquisador_id, count(*) as qtd_coletas
    from coleta_cientifica
    group by pesquisador_id
)
select p.nome, cp.qtd_coletas
from coletas_por_pesquisador cp
         join pessoa p on p.id = cp.pesquisador_id
where cp.pesquisador_id in (
    select pa.pessoa_id
    from participacao pa
             join expedicao e on e.id = pa.expedicao_id
    where e.situacao = 'CONCLUIDA'
)
  and cp.qtd_coletas > (select avg(qtd_coletas) from coletas_por_pesquisador);


-- 15. Setores visitados por expedições com relatório aprovado + qtd de amostras
select s.id, s.denominacao, c.nome_oficial,
       count(am.id) as qtd_amostras
from setor s
         join caverna c on c.id = s.caverna_id
         join expedicao_setor es on es.setor_id = s.id
         join expedicao e on e.id = es.expedicao_id
         join relatorio r on r.expedicao_id = e.id and r.situacao_aprovacao = 'APROVADO'
         left join coleta_cientifica cc on cc.setor_id = s.id
         left join amostra am on am.coleta_cientifica_id = cc.id
group by s.id, s.denominacao, c.nome_oficial
order by qtd_amostras desc;


-- 16. Cavernas em que TODAS as expedições estão CONCLUIDA (divisão relacional)
select c.nome_oficial
from caverna c
where exists (
    select 1 from expedicao e where e.caverna_id = c.id
)
  and not exists (
    select 1 from expedicao e
    where e.caverna_id = c.id
      and e.situacao <> 'CONCLUIDA'
);

-- Alternativa equivalente com COUNT/CASE (a que você usou na correção anterior):
-- select c.id, c.nome_oficial
-- from caverna c
-- join expedicao e on e.caverna_id = c.id
-- group by c.id, c.nome_oficial
-- having count(case when e.situacao = 'CONCLUIDA' then 1 end) = count(e.situacao);


-- 17. Equipamentos sem NENHUMA avaria, usados em >= 3 expedições diferentes
select eq.id, eq.nome
from equipamento eq
         join movimentacao m on m.equipamento_id = eq.id
group by eq.id, eq.nome
having count(distinct m.expedicao_id) >= 3
   and bool_and(m.custo_avaria is null or m.custo_avaria = 0);


-- 18. Diárias pagas x custo de avarias, por expedição (lado a lado, com zero quando não houver)
select e.codigo,
       coalesce(pa_totais.total_diarias, 0) as total_diarias,
       coalesce(mov_totais.total_avarias, 0) as total_avarias
from expedicao e
         left join (
    select expedicao_id, sum(valor_diaria) as total_diarias
    from participacao
    where presenca_confirmada = true
    group by expedicao_id
) pa_totais on pa_totais.expedicao_id = e.id
         left join (
    select expedicao_id, sum(custo_avaria) as total_avarias
    from movimentacao
    group by expedicao_id
) mov_totais on mov_totais.expedicao_id = e.id;


-- 19. Setores com mais coletas VALIDADA do que PENDENTE+REJEITADA somadas
select s.id, s.denominacao,
       count(*) filter (where cc.situacao_validacao = 'VALIDADA') as qtd_validada,
    count(*) filter (where cc.situacao_validacao in ('PENDENTE', 'REJEITADA')) as qtd_pendente_rejeitada
from setor s
         join coleta_cientifica cc on cc.setor_id = s.id
group by s.id, s.denominacao
having count(*) filter (where cc.situacao_validacao = 'VALIDADA') >
       count(*) filter (where cc.situacao_validacao in ('PENDENTE', 'REJEITADA'));


-- 20. Expedições em cavernas de UF diferente da UF do coordenador
select e.codigo, p.nome as coordenador, p.uf as uf_coordenador, c.uf as uf_caverna
from expedicao e
         join caverna c on c.id = e.caverna_id
         join participacao pa on pa.expedicao_id = e.id and pa.papel = 'COORDENADOR'
         join pessoa p on p.id = pa.pessoa_id
where p.uf <> c.uf;


-- =====================================================================
-- PARTE 4 — VIEWS E CTEs
-- =====================================================================

-- 21. VIEW reutilizável de expedições + total de participantes confirmados
create view v_expedicao_participantes as
select e.id, e.codigo, e.titulo, c.nome_oficial as caverna,
       count(pa.id) filter (where pa.presenca_confirmada = true) as total_participantes_confirmados
from expedicao e
         join caverna c on c.id = e.caverna_id
         left join participacao pa on pa.expedicao_id = e.id
group by e.id, e.codigo, e.titulo, c.nome_oficial;

-- uso da view: expedições com mais de 5 confirmados
select *
from v_expedicao_participantes
where total_participantes_confirmados > 5;


-- 22. VIEW de carga de trabalho científica por pesquisador
-- (COUNT(DISTINCT cc.id) evita inflar a contagem de coletas pelo fan-out do JOIN com amostra)
create view v_carga_trabalho_cientifica as
select p.id as pesquisador_id, p.nome,
       count(distinct cc.id) as qtd_coletas,
       count(am.id)          as qtd_amostras
from pessoa p
         join pesquisador pe on pe.id = p.id
         left join coleta_cientifica cc on cc.pesquisador_id = pe.id
         left join amostra am on am.coleta_cientifica_id = cc.id
group by p.id, p.nome;

-- uso da view: os 3 pesquisadores com mais amostras
select *
from v_carga_trabalho_cientifica
order by qtd_amostras desc
    limit 3;


-- 23. Equipamentos com dias fora do almoxarifado acima da média geral
with dias_fora as (
    select equipamento_id,
           sum(data_devolucao - datahora_retirada::date) as total_dias
    from movimentacao
    where data_devolucao is not null
    group by equipamento_id
),
     media_geral as (
         select avg(total_dias) as media from dias_fora
     )
select eq.nome, df.total_dias
from dias_fora df
         join equipamento eq on eq.id = df.equipamento_id
         cross join media_geral mg
where df.total_dias > mg.media;


-- 24. Cavernas com os 3 maiores índices de risco médio + qtd de expedições
with risco_por_caverna as (
    select c.id, c.nome_oficial,
           round(avg(s.risco_inundacao), 2) as indice_risco_medio
    from caverna c
             join setor s on s.caverna_id = c.id
    group by c.id, c.nome_oficial
),
     expedicoes_por_caverna as (
         select caverna_id, count(distinct id) as qtd_expedicoes
         from expedicao
         group by caverna_id
     )
select r.nome_oficial, r.indice_risco_medio,
       coalesce(ep.qtd_expedicoes, 0) as qtd_expedicoes
from risco_por_caverna r
         left join expedicoes_por_caverna ep on ep.caverna_id = r.id
order by r.indice_risco_medio desc
    limit 3;


-- =====================================================================
-- PARTE 5 — PROVA DE SIMULAÇÃO
-- =====================================================================

-- 1. Pessoas ativas responsáveis por retirada de equipamento + quantas vezes
select p.nome, count(m.id) as qtd_retiradas
from pessoa p
         join movimentacao m on m.pessoa_id = p.id
where p.situacao_ativa = true
group by p.id, p.nome;


-- 2. Setores nunca visitados por nenhuma expedição
select s.denominacao, c.nome_oficial
from setor s
         join caverna c on c.id = s.caverna_id
where not exists (
    select 1 from expedicao_setor es where es.setor_id = s.id
);


-- 3. Expedições EM_ANDAMENTO: código, objetivo e qtd de amostras já coletadas
select e.id, e.codigo, e.objetivo,
       count(am.id) as qtd_amostras
from expedicao e
         left join coleta_cientifica cc on cc.expedicao_id = e.id
         left join amostra am on am.coleta_cientifica_id = cc.id
where e.situacao = 'EM_ANDAMENTO'
group by e.id, e.codigo, e.objetivo;


-- 4. Expedições com custo realizado acima do orçamento aprovado
select e.codigo, c.nome_oficial, count(pa.id) as total_participantes
from expedicao e
         join caverna c on c.id = e.caverna_id
         left join participacao pa on pa.expedicao_id = e.id
where e.custo_realizado > e.orcamento_aprovado
group by e.id, e.codigo, c.nome_oficial;


-- 5. Pesquisadores que participaram de expedições em >= 2 cavernas diferentes
select p.nome, count(distinct e.caverna_id) as qtd_cavernas
from pessoa p
         join participacao pa on pa.pessoa_id = p.id
         join expedicao e on e.id = pa.expedicao_id
group by p.id, p.nome
having count(distinct e.caverna_id) >= 2;


-- 6. % de amostras perigosas por categoria
select am.categoria,
       count(*) filter (where am.indicacao_material_perigoso = true) as qtd_perigosas,
    round(
            100.0 * count(*) filter (where am.indicacao_material_perigoso = true)
         / count(*), 2
    ) as percentual_perigosas
from amostra am
group by am.categoria;


-- 7. Relatórios aprovados cuja expedição teve cancelamento emergencial
select r.titulo, e.codigo
from relatorio r
         join expedicao e on e.id = r.expedicao_id
where r.situacao_aprovacao = 'APROVADO'
  and e.cancelamento_emergencial = true;


-- 8. Guias: participação efetiva (presença confirmada) x qtd_expedicoes_concluidas registrado
select g.id, p.nome,
       count(pa.id) filter (where pa.presenca_confirmada = true) as expedicoes_participadas,
    g.qtd_expedicoes_concluidas
from guia_espeleologico g
         join pessoa p on p.id = g.id
         left join participacao pa on pa.pessoa_id = g.id
group by g.id, p.nome, g.qtd_expedicoes_concluidas
having count(pa.id) filter (where pa.presenca_confirmada = true) <> g.qtd_expedicoes_concluidas;


-- 9. Cavernas com setor EXTREMO e expedição concluída nos últimos 2 anos
select distinct c.nome_oficial
from caverna c
         join setor s on s.caverna_id = c.id
         join expedicao e on e.caverna_id = c.id
where s.nivel_estimado_dificuldade = 'EXTREMO'
  and e.situacao = 'CONCLUIDA'
  and e.termino_previsto >= current_date - interval '2 years';


-- 10. Top 5 expedições por "aproveitamento" (amostras / orçamento aprovado)
select e.codigo,
       count(am.id) as total_amostras,
       e.orcamento_aprovado,
       round(count(am.id) / nullif(e.orcamento_aprovado, 0), 6) as aproveitamento
from expedicao e
         left join coleta_cientifica cc on cc.expedicao_id = e.id
         left join amostra am on am.coleta_cientifica_id = cc.id
group by e.id, e.codigo, e.orcamento_aprovado
order by aproveitamento desc
    limit 5;