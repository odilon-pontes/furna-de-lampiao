package com.furnadelampiao.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.furnadelampiao.model.Usuario;
import com.furnadelampiao.repository.UsuarioRepository;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SegurancaApiTest {

    private static final String SENHA = "senha1234";
    private static final String ADMIN = "t26-admin";
    private static final String PESQUISADOR = "t26-pesquisador";
    private static final String CONSULTA = "t26-consulta";
    private static final String INATIVO = "t26-inativo";
    private static final List<String> USUARIOS = List.of(ADMIN, PESQUISADOR, CONSULTA, INATIVO);
    private static final String CAVERNA_VALIDA = """
            {
              "nomeOficial": "Caverna Teste TUR-26",
              "codCadastroAmbiental": "T26-CAV-001",
              "municipio": "Iporanga",
              "uf": "SP",
              "coordenadas": {
                "latitude": -24.5167,
                "longitude": -48.6992,
                "datumGeodesico": "SIRGAS2000"
              },
              "acessoAtualmentePermitido": true
            }
            """;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtEncoder jwtEncoder;
    @Autowired
    private JwtDecoder jwtDecoder;
    @Autowired
    private ObjectMapper objectMapper;

    private String senhaHash;

    @BeforeEach
    void prepararUsuarios() {
        limparUsuarios();
        if (senhaHash == null) {
            senhaHash = passwordEncoder.encode(SENHA);
        }
        criarUsuario(ADMIN, Perfil.ADMINISTRADOR, true);
        criarUsuario(PESQUISADOR, Perfil.PESQUISADOR, true);
        criarUsuario(CONSULTA, Perfil.CONSULTA, true);
        criarUsuario(INATIVO, Perfil.CONSULTA, false);
    }

    @AfterEach
    void limparUsuarios() {
        USUARIOS.forEach(nome -> usuarioRepository.findByUsername(nome).ifPresent(usuarioRepository::delete));
    }

    private void criarUsuario(String username, Perfil perfil, boolean ativo) {
        usuarioRepository.save(Usuario.builder()
                .username(username)
                .senhaHash(senhaHash)
                .ativo(ativo)
                .perfis(new HashSet<>(Set.of(perfil)))
                .build());
    }

    private String loginJson(String username, String senha) throws Exception {
        return objectMapper.writeValueAsString(Map.of("username", username, "senha", senha));
    }

    private String obterToken(String username) throws Exception {
        String resposta = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson(username, SENHA)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(resposta).get("accessToken").asText();
    }

    private String tokenAssinadoPor(JwtEncoder encoder, Instant emitidoEm, Instant expiraEm) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("furna-de-lampiao")
                .subject(ADMIN)
                .issuedAt(emitidoEm)
                .expiresAt(expiraEm)
                .claim("perfis", List.of("ADMINISTRADOR"))
                .build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }

    // login

    @Test
    @DisplayName("Login válido devolve 200 com accessToken, tokenType e expiresIn")
    void loginValido() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson(ADMIN, SENHA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").isNumber());
    }

    @Test
    @DisplayName("O token emitido traz sub, iss, exp e o claim perfis")
    void tokenTemClaimsEsperadas() throws Exception {
        Jwt jwt = jwtDecoder.decode(obterToken(ADMIN));

        assertEquals(ADMIN, jwt.getSubject());
        assertEquals("furna-de-lampiao", jwt.getClaimAsString("iss"));
        assertTrue(jwt.getExpiresAt().isAfter(jwt.getIssuedAt()));
        assertTrue(jwt.getClaimAsStringList("perfis").contains("ADMINISTRADOR"));
    }

    @Test
    @DisplayName("Senha errada devolve 401 padronizado")
    void loginSenhaErrada() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson(ADMIN, "senha-errada")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.path").value("/api/auth/login"));
    }

    @Test
    @DisplayName("Usuário inexistente devolve 401")
    void loginUsuarioInexistente() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson("nao-existe", SENHA)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Usuário inativo não consegue logar, mesmo com a senha correta")
    void loginUsuarioInativo() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson(INATIVO, SENHA)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Login com campos em branco devolve 400 com fieldErrors")
    void loginCorpoInvalido() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"\",\"senha\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors").isNotEmpty());
    }

    // 401: autenticação

    @ParameterizedTest(name = "sem token em {0} devolve 401")
    @ValueSource(strings = { "/api/usuarios", "/api/cavernas" })
    @DisplayName("Endpoint protegido sem token devolve 401 padronizado")
    void semTokenDevolve401(String caminho) throws Exception {
        mockMvc.perform(get(caminho))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", containsString("Bearer")))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.path").value(caminho))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    @DisplayName("Token malformado devolve 401")
    void tokenMalformado() throws Exception {
        mockMvc.perform(get("/api/cavernas").header("Authorization", "Bearer lixo"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("Token expirado devolve 401")
    void tokenExpirado() throws Exception {
        Instant agora = Instant.now();
        String expirado = tokenAssinadoPor(jwtEncoder,
                agora.minus(3, ChronoUnit.HOURS), agora.minus(2, ChronoUnit.HOURS));

        mockMvc.perform(get("/api/cavernas").header("Authorization", "Bearer " + expirado))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("Token assinado com outra chave devolve 401")
    void tokenComAssinaturaInvalida() throws Exception {
        SecretKeySpec outraChave = new SecretKeySpec(
                "outra-chave-secreta-com-mais-de-32-bytes-ok".getBytes(StandardCharsets.UTF_8),
                MacAlgorithm.HS256.getName());
        JwtEncoder outroEncoder = new NimbusJwtEncoder(new ImmutableSecret<>(outraChave));
        Instant agora = Instant.now();
        String falso = tokenAssinadoPor(outroEncoder, agora, agora.plus(1, ChronoUnit.HOURS));

        mockMvc.perform(get("/api/usuarios").header("Authorization", "Bearer " + falso))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Documentação OpenAPI é pública")
    void documentacaoPublica() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk());
    }

    //  403 / matriz de perfis

    @ParameterizedTest(name = "{0} {1} {2} -> {3}")
    @CsvSource({
            // usuários: somente ADMINISTRADOR
            "t26-admin,       GET,    /api/usuarios,         200",
            "t26-pesquisador, GET,    /api/usuarios,         403",
            "t26-consulta,    GET,    /api/usuarios,         403",
            "t26-pesquisador, POST,   /api/usuarios,         403",
            "t26-consulta,    POST,   /api/usuarios,         403",
            "t26-admin,       POST,   /api/usuarios,         400",
            // leitura: qualquer perfil autenticado
            "t26-consulta,    GET,    /api/cavernas,         200",
            "t26-pesquisador, GET,    /api/cavernas,         200",
            "t26-admin,       GET,    /api/cavernas,         200",
            "t26-consulta,    GET,    /api/cavernas/999999,  404",
            // escrita: PESQUISADOR ou ADMINISTRADOR (400 = autorizado, corpo inválido)
            "t26-consulta,    POST,   /api/cavernas,         403",
            "t26-pesquisador, POST,   /api/cavernas,         400",
            "t26-admin,       POST,   /api/cavernas,         400",
            "t26-consulta,    PUT,    /api/cavernas/999999,  403",
            "t26-pesquisador, PUT,    /api/cavernas/999999,  400",
            // exclusão (404 = autorizado, recurso inexistente)
            "t26-consulta,    DELETE, /api/cavernas/999999,  403",
            "t26-pesquisador, DELETE, /api/cavernas/999999,  404",
            "t26-admin,       DELETE, /api/cavernas/999999,  404"
    })
    @DisplayName("Matriz de autorização por perfil")
    void matrizDeAutorizacao(String usuario, String metodo, String caminho, int esperado) throws Exception {
        String token = obterToken(usuario);

        var resultado = mockMvc.perform(request(HttpMethod.valueOf(metodo), caminho)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().is(esperado));

        if (esperado == 403) {
            resultado.andExpect(jsonPath("$.status").value(403))
                    .andExpect(jsonPath("$.path").value(caminho))
                    .andExpect(jsonPath("$.message").isNotEmpty());
        }
    }

    @Test
    @DisplayName("A listagem de usuários nunca expõe a senha nem o hash")
    void listagemNaoExpoeSenha() throws Exception {
        mockMvc.perform(get("/api/usuarios").header("Authorization", "Bearer " + obterToken(ADMIN)))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("senhaHash"))))
                .andExpect(content().string(not(containsString("$2a$"))));
    }

    @Test
    @DisplayName("PESQUISADOR cria caverna válida e recebe 201 com Location")
    void pesquisadorCriaCavernaComSucesso() throws Exception {
        String tokenPesquisador = obterToken(PESQUISADOR);
        String tokenAdmin = obterToken(ADMIN);

        MvcResult resultado = mockMvc.perform(post("/api/cavernas")
                        .header("Authorization", "Bearer " + tokenPesquisador)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CAVERNA_VALIDA))
                .andReturn();

        int statusRecebido = resultado.getResponse().getStatus();
        String corpo = resultado.getResponse().getContentAsString();
        try {
            assertEquals(201, statusRecebido, "corpo recebido: " + corpo);
            String location = resultado.getResponse().getHeader("Location");
            assertNotNull(location);
            assertTrue(location.contains("/api/cavernas/"));
            assertEquals("T26-CAV-001", objectMapper.readTree(corpo).get("codCadastroAmbiental").asText());
        } finally {
            // limpeza: remove a caverna criada, mesmo que alguma asserção falhe
            if (statusRecebido == 201) {
                long id = objectMapper.readTree(corpo).get("id").asLong();
                mockMvc.perform(delete("/api/cavernas/" + id)
                                .header("Authorization", "Bearer " + tokenAdmin))
                        .andExpect(status().isNoContent());
            }
        }
    }

    @Test
    @DisplayName("CONSULTA não cria caverna nem com corpo válido (403)")
    void consultaNaoCriaCavernaMesmoComCorpoValido() throws Exception {
        mockMvc.perform(post("/api/cavernas")
                        .header("Authorization", "Bearer " + obterToken(CONSULTA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CAVERNA_VALIDA))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }
}
