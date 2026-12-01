package com.furnadelampiao.repository.expedicao;

import com.furnadelampiao.dto.expedicao.ExpedicaoResumoResponse;
import com.furnadelampiao.dto.expedicao.filtro.CavernaCampos;
import com.furnadelampiao.dto.expedicao.filtro.ExpedicaoFiltro;
import com.furnadelampiao.dto.expedicao.filtro.ParticipanteCampos;
import com.furnadelampiao.dto.expedicao.filtro.SetorCampos;
import com.furnadelampiao.exception.RegraNegocioException;
import com.furnadelampiao.model.Caverna;
import com.furnadelampiao.model.Expedicao;
import com.furnadelampiao.model.Participacao;
import com.furnadelampiao.model.Pessoa;
import com.furnadelampiao.model.Setor;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Repository
public class ExpedicaoRepositoryImpl implements ExpedicaoRepositoryCustom {

    private static final Set<String> CAMPOS_ORDENAVEIS =
            Set.of("id", "situacao", "inicioPrevisto", "terminoPrevisto", "orcamentoAprovado");

    @PersistenceContext
    private EntityManager em;

    @Override
    public Page<ExpedicaoResumoResponse> buscaExpedicaoFiltro(ExpedicaoFiltro filtro, Pageable pageable) {
        validarPeriodo(filtro);

        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<ExpedicaoResumoResponse> query = cb.createQuery(ExpedicaoResumoResponse.class);
        Root<Expedicao> root = query.from(Expedicao.class);
        Join<Expedicao, Caverna> caverna = root.join("caverna");

        query.select(cb.construct(
                ExpedicaoResumoResponse.class,
                root.get("codigo"),
                root.get("titulo"),
                caverna.get("nomeOficial"),
                root.get("inicioPrevisto"),
                root.get("terminoPrevisto"),
                root.get("situacao")));
        query.where(construirPredicates(filtro, cb, query, root, caverna));
        query.orderBy(construirOrdenacao(pageable.getSort(), cb, root));

        TypedQuery<ExpedicaoResumoResponse> consulta = em.createQuery(query);
        if (pageable.isPaged()) {
            consulta.setFirstResult(Math.toIntExact(pageable.getOffset()));
            consulta.setMaxResults(pageable.getPageSize());
        }

        return new PageImpl<>(consulta.getResultList(), pageable, contar(filtro, cb));
    }

    /** A contagem tem Root e joins próprios: um join não pode ser compartilhado entre queries. */
    private long contar(ExpedicaoFiltro filtro, CriteriaBuilder cb) {
        CriteriaQuery<Long> query = cb.createQuery(Long.class);
        Root<Expedicao> root = query.from(Expedicao.class);
        Join<Expedicao, Caverna> caverna = root.join("caverna");

        query.select(cb.count(root));
        query.where(construirPredicates(filtro, cb, query, root, caverna));

        return em.createQuery(query).getSingleResult();
    }

    private Predicate[] construirPredicates(ExpedicaoFiltro filtro, CriteriaBuilder cb, CriteriaQuery<?> query,
                                            Root<Expedicao> root, Join<Expedicao, Caverna> caverna) {
        List<Predicate> predicates = new ArrayList<>();
        if (filtro == null) {
            return new Predicate[0];
        }

        if (filtro.situacao() != null) {
            predicates.add(cb.equal(root.get("situacao"), filtro.situacao()));
        }
        // Sobreposição: ainda não terminou no início do período e já começou no término dele.
        if (filtro.inicio() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.<LocalDateTime>get("terminoPrevisto"), filtro.inicio()));
        }
        if (filtro.termino() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.<LocalDateTime>get("inicioPrevisto"), filtro.termino()));
        }
        if (filtro.orcamentoMinimo() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("orcamentoAprovado"), filtro.orcamentoMinimo()));
        }
        if (filtro.orcamentoMaximo() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("orcamentoAprovado"), filtro.orcamentoMaximo()));
        }

        filtrarCaverna(filtro.caverna(), cb, caverna, predicates);
        filtrarParticipante(filtro.participante(), cb, query, root, predicates);
        filtrarSetor(filtro.setor(), cb, query, root, predicates);

        return predicates.toArray(Predicate[]::new);
    }

    private void filtrarCaverna(CavernaCampos filtro, CriteriaBuilder cb, Join<Expedicao, Caverna> caverna,
                                List<Predicate> predicates) {
        if (filtro == null) {
            return;
        }
        if (filtro.id() != null) {
            predicates.add(cb.equal(caverna.get("id"), filtro.id()));
        }
        if (temTexto(filtro.nome())) {
            predicates.add(cb.like(cb.lower(caverna.get("nomeOficial")), contendo(filtro.nome())));
        }
        if (filtro.uf() != null) {
            predicates.add(cb.equal(caverna.get("uf"), filtro.uf()));
        }
    }

    private void filtrarParticipante(ParticipanteCampos filtro, CriteriaBuilder cb, CriteriaQuery<?> query,
                                     Root<Expedicao> root, List<Predicate> predicates) {
        if (filtro == null || (filtro.id() == null && !temTexto(filtro.nome()))) {
            return;
        }
        Subquery<Long> subquery = query.subquery(Long.class);
        Root<Participacao> participacao = subquery.from(Participacao.class);
        Join<Participacao, Pessoa> pessoa = participacao.join("pessoa");

        List<Predicate> condicoes = new ArrayList<>();
        condicoes.add(cb.equal(participacao.get("expedicao").get("id"), root.get("id")));
        if (filtro.id() != null) {
            condicoes.add(cb.equal(pessoa.get("id"), filtro.id()));
        }
        if (temTexto(filtro.nome())) {
            condicoes.add(cb.like(cb.lower(pessoa.get("nome")), contendo(filtro.nome())));
        }

        subquery.select(participacao.get("id")).where(condicoes.toArray(Predicate[]::new));
        predicates.add(cb.exists(subquery));
    }

    private void filtrarSetor(SetorCampos filtro, CriteriaBuilder cb, CriteriaQuery<?> query,
                              Root<Expedicao> root, List<Predicate> predicates) {
        if (filtro == null || (filtro.id() == null && filtro.dificuldade() == null)) {
            return;
        }
        Subquery<Long> subquery = query.subquery(Long.class);
        Root<Expedicao> expedicaoExterna = subquery.correlate(root);
        Join<Expedicao, Setor> setor = expedicaoExterna.join("setoresVisitados");

        List<Predicate> condicoes = new ArrayList<>();
        if (filtro.id() != null) {
            condicoes.add(cb.equal(setor.get("id"), filtro.id()));
        }
        if (filtro.dificuldade() != null) {
            condicoes.add(cb.equal(setor.get("nivelEstimadoDificuldade"), filtro.dificuldade()));
        }

        subquery.select(setor.get("id")).where(condicoes.toArray(Predicate[]::new));
        predicates.add(cb.exists(subquery));
    }

    /** O id entra sempre como último critério, para a paginação ser estável. */
    private List<Order> construirOrdenacao(Sort sort, CriteriaBuilder cb, Root<Expedicao> root) {
        List<Order> ordens = new ArrayList<>();
        boolean ordenaPorId = false;

        for (Sort.Order pedido : sort) {
            String campo = pedido.getProperty();
            if (!CAMPOS_ORDENAVEIS.contains(campo)) {
                throw new RegraNegocioException("Campo de ordenação inválido: " + campo);
            }
            ordens.add(pedido.isAscending() ? cb.asc(root.get(campo)) : cb.desc(root.get(campo)));
            ordenaPorId |= "id".equals(campo);
        }
        if (!ordenaPorId) {
            ordens.add(cb.asc(root.get("id")));
        }
        return ordens;
    }

    private static void validarPeriodo(ExpedicaoFiltro filtro) {
        if (filtro != null && filtro.inicio() != null && filtro.termino() != null
                && filtro.termino().isBefore(filtro.inicio())) {
            throw new RegraNegocioException("O término do período não pode ser anterior ao início.");
        }
    }

    private static boolean temTexto(String valor) {
        return valor != null && !valor.isBlank();
    }

    private static String contendo(String valor) {
        return "%" + valor.trim().toLowerCase(Locale.ROOT) + "%";
    }
}
