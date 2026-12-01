package com.furnadelampiao.repository;

import com.furnadelampiao.dto.expedicao.ExpedicaoResumoResponse;
import com.furnadelampiao.dto.expedicao.filtro.CavernaCampos;
import com.furnadelampiao.dto.expedicao.filtro.ExpedicaoFiltro;
import com.furnadelampiao.dto.expedicao.filtro.ParticipanteCampos;
import com.furnadelampiao.dto.expedicao.filtro.SetorCampos;
import com.furnadelampiao.exception.RegraNegocioException;
import com.furnadelampiao.model.Caverna;
import com.furnadelampiao.model.Expedicao;
import com.furnadelampiao.model.Localizacao;
import com.furnadelampiao.model.Participacao;
import com.furnadelampiao.model.Pessoa;
import com.furnadelampiao.model.PlanoSeguranca;
import com.furnadelampiao.model.Setor;
import com.furnadelampiao.model.enums.CondicaoSetor;
import com.furnadelampiao.model.enums.NivelDificuldadeSetor;
import com.furnadelampiao.model.enums.PapelParticipante;
import com.furnadelampiao.model.enums.SituacaoExpedicao;
import com.furnadelampiao.model.enums.UnidadeFederativa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Testes do repositório customizado de expedições (TUR-13). Requerem o Postgres do
 * docker-compose no ar (banco furna_test_db). Cada teste é desfeito por rollback.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ExpedicaoRepositoryCustomTest {

    private static final String A = "T13-A";
    private static final String B = "T13-B";
    private static final String C = "T13-C";

    @Autowired
    private ExpedicaoRepository expedicaoRepository;
    @PersistenceContext
    private EntityManager em;

    private Caverna lampiao;
    private Setor setorBaixo;
    private Setor setorAlto;
    private Pessoa semExpedicao;
    private Pessoa maria;
    private Pessoa joao;

    @BeforeEach
    void prepararDados() {
        lampiao = caverna("T13 Gruta do Lampião", "T13-CAD-1", UnidadeFederativa.PB);
        Caverna azul = caverna("T13 Caverna Azul", "T13-CAD-2", UnidadeFederativa.RN);

        setorBaixo = setor("Entrada", NivelDificuldadeSetor.BAIXO, lampiao);
        setorAlto = setor("Abismo", NivelDificuldadeSetor.ALTO, lampiao);
        Setor outroAlto = setor("Fenda", NivelDificuldadeSetor.ALTO, lampiao);
        Setor moderado = setor("Salão", NivelDificuldadeSetor.MODERADO, azul);

        semExpedicao = pessoa("Carlos Lima", "90000000001");
        maria = pessoa("Maria Amorim", "90000000002");
        Pessoa mariana = pessoa("Mariana Souza", "90000000003");
        joao = pessoa("João Pereira", "90000000004");

        // A ordem de criação define os ids: C, depois B, depois A.
        expedicao(C, azul, data(4, 10), data(4, 20), "9000", SituacaoExpedicao.CONCLUIDA, moderado);
        Expedicao b = expedicao(B, lampiao, data(3, 15), data(3, 18), "5000", SituacaoExpedicao.PLANEJADA,
                setorBaixo, setorAlto);
        Expedicao a = expedicao(A, lampiao, data(3, 1), data(3, 12), "1000", SituacaoExpedicao.PLANEJADA,
                setorAlto, outroAlto);

        participacao(maria, a);
        participacao(mariana, a);
        participacao(joao, b);

        em.flush();
        em.clear();
    }

    // ------------------------------------------------------ filtros simples

    @Test
    @DisplayName("Sem filtro devolve tudo, ordenado por id, com os campos do resumo")
    void semFiltro() {
        Page<ExpedicaoResumoResponse> pagina = buscar(null, PageRequest.of(0, 10));

        assertEquals(List.of(C, B, A), codigos(pagina));
        assertEquals(3, pagina.getTotalElements());
        assertEquals("T13 Caverna Azul", pagina.getContent().get(0).nomeCaverna());
        assertEquals(data(4, 10), pagina.getContent().get(0).inicioPrevisto());
        assertEquals(SituacaoExpedicao.CONCLUIDA, pagina.getContent().get(0).situacao());
    }

    @Test
    @DisplayName("Pageable sem paginação também funciona")
    void semPaginacao() {
        assertEquals(List.of(C, B, A), codigos(buscar(null, Pageable.unpaged())));
    }

    @Test
    @DisplayName("Filtro por situação, inclusive sem resultados")
    void porSituacao() {
        assertResultado(filtro(SituacaoExpedicao.CONCLUIDA, null, null, null, null, null), C);
        assertResultado(filtro(SituacaoExpedicao.CANCELADA, null, null, null, null, null));
    }

    @Test
    @DisplayName("Filtro por orçamento mínimo e máximo")
    void porOrcamento() {
        assertResultado(new ExpedicaoFiltro(null, null, null, null,
                new BigDecimal("2000"), new BigDecimal("6000"), null, null), B);
    }

    @Test
    @DisplayName("Filtro por caverna: id, nome parcial e UF, com contagem correta")
    void porCaverna() {
        assertResultado(porCaverna(new CavernaCampos(lampiao.getId(), null, null)), B, A);
        assertResultado(porCaverna(new CavernaCampos(null, "  LAMPIÃO ", null)), B, A);
        assertResultado(porCaverna(new CavernaCampos(null, null, UnidadeFederativa.RN)), C);
    }

    @Test
    @DisplayName("Textos em branco são ignorados")
    void textoEmBranco() {
        assertResultado(porCaverna(new CavernaCampos(null, "   ", null)), C, B, A);
        assertResultado(porParticipante(null, "   "), C, B, A);
    }

    // ------------------------------------------------------ participante

    @Test
    @DisplayName("Participante filtrado pelo id da Pessoa")
    void participantePorId() {
        assertResultado(porParticipante(joao.getId(), null), B);
        assertResultado(porParticipante(semExpedicao.getId(), null));
    }

    @Test
    @DisplayName("Participante por nome parcial, sem duplicar a expedição")
    void participantePorNome() {
        assertResultado(porParticipante(null, "MARIA"), A);
        assertResultado(porParticipante(null, "pereira"), B);
    }

    @Test
    @DisplayName("Id e nome do participante precisam ser da mesma pessoa")
    void participantePorIdENome() {
        assertResultado(porParticipante(maria.getId(), "amorim"), A);
        assertResultado(porParticipante(maria.getId(), "mariana"));
    }

    // ------------------------------------------------------ setor

    @Test
    @DisplayName("Setor por id")
    void setorPorId() {
        assertResultado(porSetor(setorBaixo.getId(), null), B);
    }

    @Test
    @DisplayName("Setor por dificuldade, sem duplicar expedição com dois setores compatíveis")
    void setorPorDificuldade() {
        assertResultado(porSetor(null, NivelDificuldadeSetor.ALTO), B, A);
        assertResultado(porSetor(null, NivelDificuldadeSetor.EXTREMO));
    }

    @Test
    @DisplayName("Id e dificuldade precisam valer para o mesmo setor")
    void setorPorIdEDificuldade() {
        assertResultado(porSetor(setorAlto.getId(), NivelDificuldadeSetor.ALTO), B, A);
        assertResultado(porSetor(setorBaixo.getId(), NivelDificuldadeSetor.ALTO));
    }

    // ------------------------------------------------------ período

    @Test
    @DisplayName("Período inclui sobreposição parcial e exclui o que está fora")
    void periodoComSobreposicao() {
        assertResultado(porPeriodo(data(3, 10), data(3, 16)), B, A);
        assertResultado(porPeriodo(data(3, 5), data(3, 6)), A);
        assertResultado(porPeriodo(data(3, 13), data(3, 14)));
    }

    @Test
    @DisplayName("Os limites do período são inclusivos")
    void periodoNoLimite() {
        assertResultado(porPeriodo(data(3, 12), data(3, 15)), B, A);
    }

    @Test
    @DisplayName("Cada extremo do período funciona sozinho")
    void periodoAberto() {
        assertResultado(porPeriodo(data(3, 13), null), C, B);
        assertResultado(porPeriodo(null, data(3, 13)), A);
    }

    @Test
    @DisplayName("Período invertido é erro de regra de negócio")
    void periodoInvertido() {
        assertThrows(RegraNegocioException.class,
                () -> buscar(porPeriodo(data(3, 20), data(3, 10)), PageRequest.of(0, 10)));
    }

    // ------------------------------------------- combinação e paginação

    @Test
    @DisplayName("Filtros combinados são aplicados com AND")
    void filtrosCombinados() {
        ExpedicaoFiltro filtro = new ExpedicaoFiltro(
                SituacaoExpedicao.PLANEJADA, data(3, 1), data(3, 31),
                new CavernaCampos(null, "gruta", UnidadeFederativa.PB),
                new BigDecimal("500"), new BigDecimal("2000"),
                new ParticipanteCampos(null, "mariana"),
                new SetorCampos(null, NivelDificuldadeSetor.ALTO));

        assertResultado(filtro, A);
    }

    @Test
    @DisplayName("Empate na ordenação é desfeito por id, sem repetir nem perder itens entre páginas")
    void paginacaoEstavel() {
        List<String> percorridos = new ArrayList<>();
        for (int numero = 0; numero < 3; numero++) {
            Page<ExpedicaoResumoResponse> pagina =
                    buscar(null, PageRequest.of(numero, 1, Sort.by("situacao")));
            assertEquals(3, pagina.getTotalElements());
            percorridos.addAll(codigos(pagina));
        }

        assertEquals(List.of(C, B, A), percorridos);
    }

    @Test
    @DisplayName("Ordenação por campo permitido em ordem decrescente")
    void ordenacaoDecrescente() {
        assertEquals(List.of(C, B, A),
                codigos(buscar(null, PageRequest.of(0, 10, Sort.by("orcamentoAprovado").descending()))));
        assertEquals(List.of(A, B, C),
                codigos(buscar(null, PageRequest.of(0, 10, Sort.by("id").descending()))));
    }

    @Test
    @DisplayName("Ordenação por campo não permitido é erro de regra de negócio")
    void ordenacaoInvalida() {
        assertThrows(RegraNegocioException.class,
                () -> buscar(null, PageRequest.of(0, 10, Sort.by("titulo"))));
    }

    // ------------------------------------------------------ apoio

    private Page<ExpedicaoResumoResponse> buscar(ExpedicaoFiltro filtro, Pageable pageable) {
        return expedicaoRepository.buscaExpedicaoFiltro(filtro, pageable);
    }

    private void assertResultado(ExpedicaoFiltro filtro, String... esperados) {
        Page<ExpedicaoResumoResponse> pagina = buscar(filtro, PageRequest.of(0, 10));
        assertEquals(List.of(esperados), codigos(pagina));
        assertEquals(esperados.length, pagina.getTotalElements());
    }

    private static List<String> codigos(Page<ExpedicaoResumoResponse> pagina) {
        return pagina.getContent().stream().map(ExpedicaoResumoResponse::codigo).toList();
    }

    private static ExpedicaoFiltro filtro(SituacaoExpedicao situacao, LocalDateTime inicio, LocalDateTime termino,
                                          CavernaCampos caverna, ParticipanteCampos participante,
                                          SetorCampos setor) {
        return new ExpedicaoFiltro(situacao, inicio, termino, caverna, null, null, participante, setor);
    }

    private static ExpedicaoFiltro porCaverna(CavernaCampos caverna) {
        return filtro(null, null, null, caverna, null, null);
    }

    private static ExpedicaoFiltro porParticipante(Long id, String nome) {
        return filtro(null, null, null, null, new ParticipanteCampos(id, nome), null);
    }

    private static ExpedicaoFiltro porSetor(Long id, NivelDificuldadeSetor dificuldade) {
        return filtro(null, null, null, null, null, new SetorCampos(id, dificuldade));
    }

    private static ExpedicaoFiltro porPeriodo(LocalDateTime inicio, LocalDateTime termino) {
        return filtro(null, inicio, termino, null, null, null);
    }

    private static LocalDateTime data(int mes, int dia) {
        return LocalDateTime.of(2030, mes, dia, 8, 0);
    }

    private static Localizacao localizacao() {
        return Localizacao.builder()
                .latitude(BigDecimal.ZERO)
                .longitude(BigDecimal.ZERO)
                .datumGeodesico("WGS84")
                .build();
    }

    private Caverna caverna(String nome, String cadastro, UnidadeFederativa uf) {
        Caverna caverna = Caverna.builder()
                .nomeOficial(nome)
                .codCadastroAmbiental(cadastro)
                .municipio("Município")
                .uf(uf)
                .coordenadas(localizacao())
                .build();
        em.persist(caverna);
        return caverna;
    }

    private Setor setor(String denominacao, NivelDificuldadeSetor dificuldade, Caverna caverna) {
        Setor setor = Setor.builder()
                .denominacao(denominacao)
                .nivelEstimadoDificuldade(dificuldade)
                .condicaoCorrente(CondicaoSetor.DISPONIVEL)
                .caverna(caverna)
                .build();
        em.persist(setor);
        return setor;
    }

    private Pessoa pessoa(String nome, String cpf) {
        Pessoa pessoa = Pessoa.builder()
                .nome(nome)
                .cpf(cpf)
                .dataNasc(LocalDate.of(1990, 1, 1))
                .email("t13-" + cpf + "@example.com")
                .build();
        em.persist(pessoa);
        return pessoa;
    }

    private Expedicao expedicao(String codigo, Caverna caverna, LocalDateTime inicio, LocalDateTime termino,
                                String orcamento, SituacaoExpedicao situacao, Setor... setores) {
        PlanoSeguranca plano = PlanoSeguranca.builder()
                .pontoExternoEncontro(localizacao())
                .tempoMaxSemComunicacao(30)
                .telefoneEmergencia("193")
                .build();
        em.persist(plano);

        Expedicao expedicao = Expedicao.builder()
                .codigo(codigo)
                .titulo("Expedição " + codigo)
                .inicioPrevisto(inicio)
                .terminoPrevisto(termino)
                .orcamentoAprovado(new BigDecimal(orcamento))
                .qtdMaxParticipantes(10)
                .situacao(situacao)
                .caverna(caverna)
                .planoSeguranca(plano)
                .setoresVisitados(new ArrayList<>(List.of(setores)))
                .build();
        em.persist(expedicao);
        return expedicao;
    }

    private void participacao(Pessoa pessoa, Expedicao expedicao) {
        em.persist(Participacao.builder()
                .pessoa(pessoa)
                .expedicao(expedicao)
                .papelParticipante(PapelParticipante.AUXILIAR)
                .dataConfirmacao(LocalDate.of(2030, 1, 1))
                .valorDiaria(BigDecimal.TEN)
                .qtdPrevistaDias(1)
                .build());
    }
}
