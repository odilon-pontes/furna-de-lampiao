package com.furnadelampiao.repository.expedicao;


import java.util.List;

import org.springframework.stereotype.Repository;

import com.furnadelampiao.dto.expedicao.filtro.ExpedicaoFiltro;
import com.furnadelampiao.model.Caverna;
import com.furnadelampiao.model.Expedicao;
import com.furnadelampiao.model.Participacao;
import com.furnadelampiao.model.Setor;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;


@Repository 
public class ExpedicaoRepositoryImpl implements ExpedicaoRepositoryCustom {

    @PersistenceContext 
    private EntityManager em;

    public List<Expedicao> buscaExpedicaoFiltro(ExpedicaoFiltro filtro) {
        CriteriaBuilder cb = this.em.getCriteriaBuilder();
        CriteriaQuery<Expedicao> query = cb.createQuery(Expedicao.class);
        Root<Expedicao> root = query.from(Expedicao.class);
        Predicate predicate = cb.conjunction();

        if (filtro.situacao() != null) {
            predicate = cb.and(
                predicate,
                cb.equal(root.get("situacao"), filtro.situacao())
            );
        }

        if (filtro.inicio() != null) {
            predicate = cb.and(
                predicate,
                cb.greaterThan(root.get("inicioPrevisto"), filtro.inicio())
            );
        }

        if (filtro.termino() != null) {
            predicate = cb.and(
                predicate,
                cb.lessThan(root.get("terminoPrevisto"), filtro.termino())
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
            Join<Expedicao, Caverna> cavernaJoin = root.join("caverna");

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

        query.where(predicate);
        TypedQuery<Expedicao> typedQuery = em.createQuery(query);

        return typedQuery.getResultList();
    }
}
