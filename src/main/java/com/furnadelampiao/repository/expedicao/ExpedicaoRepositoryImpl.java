package com.furnadelampiao.repository.expedicao;


import java.util.List;

import org.springframework.stereotype.Repository;

import com.furnadelampiao.dto.expedicao.ExpedicaoResumoResponse;
import com.furnadelampiao.dto.expedicao.filtro.ExpedicaoFiltro;
import com.furnadelampiao.model.Caverna;
import com.furnadelampiao.model.Expedicao;
import com.furnadelampiao.model.Participacao;
import com.furnadelampiao.model.Setor;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.Map;

@Repository
public class ExpedicaoRepositoryImpl implements ExpedicaoRepositoryCustom {

    @PersistenceContext
    private EntityManager em;

    private static final Map<String, String> CAMPOS_ORDENACAO_PERMITIDOS = Map.of(
        "id", "id",
        "situacao", "situacao",
        "inicioPrevisto", "inicioPrevisto",
        "terminoPrevisto", "terminoPrevisto",
        "orcamentoAprovado", "orcamentoAprovado"
    );

    @Override
    public Page<ExpedicaoResumoResponse> buscaExpedicaoFiltro(ExpedicaoFiltro filtro, Pageable pageable) {
        CriteriaBuilder cb = this.em.getCriteriaBuilder();

        CriteriaQuery<ExpedicaoResumoResponse> query = cb.createQuery(ExpedicaoResumoResponse.class);
        Root<Expedicao> root = query.from(Expedicao.class);
        Join<Expedicao, Caverna> cavernaJoin = root.join("caverna");

        query.select(cb.construct(
            ExpedicaoResumoResponse.class,
            root.get("codigo"),
            root.get("titulo"),
            cavernaJoin.get("nomeOficial"),
            root.get("inicioPrevisto"),
            root.get("terminoPrevisto"),
            root.get("situacao")
        ));

        Predicate predicate = construirPredicates(filtro, cb, query, root, cavernaJoin);
        query.where(predicate);

        List<Order> orders = construirOrdenacao(pageable.getSort(), cb, root);
        if (!orders.isEmpty()) {
            query.orderBy(orders);
        }

        TypedQuery<ExpedicaoResumoResponse> typedQuery = em.createQuery(query);
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());

        List<ExpedicaoResumoResponse> resultados = typedQuery.getResultList();

        long total = executarContagem(filtro, cb, cavernaJoin);

        return new PageImpl<>(resultados, pageable, total);
    }

    private long executarContagem(ExpedicaoFiltro filtro, CriteriaBuilder cb, Join<Expedicao, Caverna> cavernaJoin) {
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Expedicao> countRoot = countQuery.from(Expedicao.class);

        Predicate countPredicate = construirPredicates(filtro, cb, countQuery, countRoot, cavernaJoin);

        countQuery.select(cb.count(countRoot));
        countQuery.where(countPredicate);

        return em.createQuery(countQuery).getSingleResult();
    }

    private Predicate construirPredicates(
            ExpedicaoFiltro filtro,
            CriteriaBuilder cb,
            AbstractQuery<?> query,
            Root<Expedicao> root,
            Join<Expedicao, Caverna> cavernaJoin) {

        Predicate predicate = cb.conjunction();

        if (filtro == null) {
            return predicate;
        }

        if (filtro.situacao() != null) {
            predicate = cb.and(
                predicate,
                cb.equal(root.get("situacao"), filtro.situacao())
            );
        }

        if (filtro.inicio() != null) {
            predicate = cb.and(
                predicate,
                cb.greaterThanOrEqualTo(root.get("inicioPrevisto"), filtro.inicio())
            );
        }

        if (filtro.termino() != null) {
            predicate = cb.and(
                predicate,
                cb.lessThanOrEqualTo(root.get("terminoPrevisto"), filtro.termino())
            );
        }

        if (filtro.orcamentoMinimo() != null) {
            predicate = cb.and(
                predicate,
                cb.greaterThanOrEqualTo(root.get("orcamentoAprovado"), filtro.orcamentoMinimo())
            );
        }

        if (filtro.orcamentoMaximo() != null) {
            predicate = cb.and(
                predicate,
                cb.lessThanOrEqualTo(root.get("orcamentoAprovado"), filtro.orcamentoMaximo())
            );
        }

        if (filtro.caverna() != null) {
            if (filtro.caverna().id() != null) {
                predicate = cb.and(
                    predicate,
                    cb.equal(cavernaJoin.get("id"), filtro.caverna().id())
                );
            }

            if (filtro.caverna().nome() != null) {
                predicate = cb.and(
                    predicate,
                    cb.like(
                        cb.lower(cavernaJoin.get("nomeOficial")),
                        "%" + filtro.caverna().nome().toLowerCase() + "%"
                    )
                );
            }

            if (filtro.caverna().uf() != null) {
                predicate = cb.and(
                    predicate,
                    cb.equal(cavernaJoin.get("uf"), filtro.caverna().uf())
                );
            }
        }

        if (filtro.participacoes() != null && !filtro.participacoes().isEmpty()) {
            Subquery<Long> subqueryParticipacao = query.subquery(Long.class);
            Root<Participacao> rootSubqueryParticipacao = subqueryParticipacao.from(Participacao.class);

            subqueryParticipacao.select(rootSubqueryParticipacao.get("id"))
                .where(cb.and(
                    cb.equal(
                        rootSubqueryParticipacao.get("expedicao").get("id"),
                        root.get("id")
                    ),
                    rootSubqueryParticipacao.get("id").in(filtro.participacoes())
                ));

            predicate = cb.and(
                predicate,
                cb.exists(subqueryParticipacao)
            );
        }

        if (filtro.setores() != null && !filtro.setores().isEmpty()) {
            Subquery<Long> subquerySetor = query.subquery(Long.class);
            Root<Setor> rootSubquerySetor = subquerySetor.from(Setor.class);

            subquerySetor.select(rootSubquerySetor.get("id"))
                .where(cb.and(
                    rootSubquerySetor.get("id").in(root.get("setoresVisitados")),
                    rootSubquerySetor.get("id").in(filtro.setores())
                ));

            predicate = cb.and(
                predicate,
                cb.exists(subquerySetor)
            );
        }

        return predicate;
    }

    private List<Order> construirOrdenacao(Sort sort, CriteriaBuilder cb, Root<Expedicao> root) {
        List<Order> orders = new ArrayList<>();

        if (sort.isUnsorted()) {
            return orders;
        }

        for (Sort.Order sortOrder : sort) {
            String propriedade = sortOrder.getProperty();

            if (CAMPOS_ORDENACAO_PERMITIDOS.containsKey(propriedade)) {
                String atributoEntidade = CAMPOS_ORDENACAO_PERMITIDOS.get(propriedade);
                Path<?> path = root.get(atributoEntidade);
                orders.add(sortOrder.isAscending() ? cb.asc(path) : cb.desc(path));
            }
        }

        return orders;
    }
}
