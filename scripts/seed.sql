\set ON_ERROR_STOP on
BEGIN;

-- ---------------------------------------------------------------------
-- Pessoa
-- ---------------------------------------------------------------------
INSERT INTO tb_pessoa (nome, cpf, data_nascimento, email, telefone, situacao_ativa,
                       logradouro, numero, complemento, bairro, cidade, uf, cep)
VALUES
('Maria Amorim',     '10293847561', DATE '1990-03-12', 'maria.amorim@example.com',     '83998999900', true, 'Av. Dom Pedro II',            '3',   NULL,       'Torre',         'João Pessoa',    'PB', '58040-020'),
('Rafael Nogueira',  '22233344450', DATE '1988-11-02', 'rafael.nogueira@example.com',  '83988776655', true, 'Rua das Trincheiras',         '120', 'apto 302', 'Trincheiras',   'Campina Grande', 'PB', '58400-365'),
('Lucas Ferreira',   '34567890122', DATE '1995-06-18', 'lucas.ferreira@example.com',   '83991234567', true, 'Rua Epitácio Pessoa',         '250', NULL,       'Centro',        'João Pessoa',    'PB', '58013-420'),
('Ana Beatriz Lima', '45678901233', DATE '1993-08-27', 'ana.lima@example.com',         '83992345678', true, 'Rua José Américo',            '88',  NULL,       'Bancários',     'João Pessoa',    'PB', '58051-110'),
('Pedro Henrique',   '56789012344', DATE '1987-02-14', 'pedro.henrique@example.com',   '83993456789', true, 'Av. Floriano Peixoto',        '410', NULL,       'Centro',        'Campina Grande', 'PB', '58400-165'),
('Juliana Martins',  '67890123455', DATE '1991-10-09', 'juliana.martins@example.com',  '83994567890', true, 'Rua Manoel Deodato',          '155', 'casa 2',   'Torre',         'João Pessoa',    'PB', '58040-180'),
('André Oliveira',   '78901234566', DATE '1984-12-22', 'andre.oliveira@example.com',   '83995678901', true, 'Rua João Machado',            '90',  NULL,       'Centro',        'João Pessoa',    'PB', '58010-250'),
('Camila Rodrigues', '89012345677', DATE '1996-05-03', 'camila.rodrigues@example.com', '83996789012', true, 'Rua Bancário Sérgio Guerra', '320', NULL,       'Bancários',     'João Pessoa',    'PB', '58051-520'),
('Thiago Almeida',   '90123456788', DATE '1989-09-16', 'thiago.almeida@example.com',   '83997890123', true, 'Rua Aprígio Veloso',          '600', NULL,       'Universitário', 'Campina Grande', 'PB', '58429-900'),
('Larissa Santos',   '01234567899', DATE '1997-01-25', 'larissa.santos@example.com',   '83998901234', true, 'Rua Duque de Caxias',         '175', NULL,       'Centro',        'João Pessoa',    'PB', '58010-821')
ON CONFLICT (cpf) DO NOTHING;

-- ---------------------------------------------------------------------
-- Pesquisador (heranca JOINED: tb_pessoa + tb_pesquisador, mesmo id)
-- ---------------------------------------------------------------------
WITH v (nome, cpf, dn, email, tel, logr, num, comp, bairro, cidade, uf, cep, reg, area, tit, bolsa) AS (
VALUES
('João Silva',      '12345678900', DATE '1985-07-21', 'joao.silva@example.com',      '83998999999', 'Rua João Pessoa',      '45',  NULL,      'Centro',             'João Pessoa',    'PB', '58010-040', 'PES-001', 'Espeleologia',          'DOUTORADO',      250.00),
('Beatriz Lins',    '33344455566', DATE '1992-04-09', 'beatriz.lins@example.com',    '83997665544', 'Rua Maciel Pinheiro',  '210', NULL,      'Varadouro',          'João Pessoa',    'PB', '58010-490', 'PES-002', 'Biologia de cavernas',  'MESTRADO',       180.00),
('Eduardo Farias',  '44455566677', DATE '1979-01-30', 'eduardo.farias@example.com',  '83996655443', 'Av. Epitácio Pessoa',  '800', 'bloco B', 'Bairro dos Estados', 'João Pessoa',    'PB', '58030-000', 'PES-003', 'Geologia',              'POS_DOUTORADO',  320.00),
('Mariana Costa',   '55667788990', DATE '1988-05-14', 'mariana.costa@example.com',   '83991112233', 'Rua das Acácias',      '120', NULL,      'Manaíra',            'João Pessoa',    'PB', '58038-170', 'PES-004', 'Arqueologia',           'DOUTORADO',      290.00),
('Felipe Andrade',  '66778899001', DATE '1990-03-28', 'felipe.andrade@example.com',  '83992223344', 'Rua Almeida Barreto',  '75',  NULL,      'Centro',             'Campina Grande', 'PB', '58400-250', 'PES-005', 'Geografia',             'MESTRADO',       210.00),
('Patrícia Gomes',  '77889900112', DATE '1994-11-06', 'patricia.gomes@example.com',  '83993334455', 'Rua João Cabral',      '190', NULL,      'Tambauzinho',        'João Pessoa',    'PB', '58042-180', 'PES-006', 'Paleontologia',         'MESTRADO',       195.00),
('Ricardo Martins', '88990011223', DATE '1982-08-19', 'ricardo.martins@example.com', '83994445566', 'Av. Getúlio Vargas',   '350', NULL,      'Centro',             'Campina Grande', 'PB', '58400-052', 'PES-007', 'Geologia ambiental',    'DOUTORADO',      275.00),
('Renata Alves',    '99001122334', DATE '1993-02-11', 'renata.alves@example.com',    '83995556677', 'Rua Professora Alice', '64',  NULL,      'Bancários',          'João Pessoa',    'PB', '58051-400', 'PES-008', 'Ecologia',              'MESTRADO',       185.00),
('Gustavo Ribeiro', '10112233445', DATE '1986-06-24', 'gustavo.ribeiro@example.com', '83996667788', 'Rua Floriano Peixoto', '280', NULL,      'Centro',             'João Pessoa',    'PB', '58010-090', 'PES-009', 'Cartografia',           'POS_DOUTORADO',  350.00),
('Aline Carvalho',  '21223344556', DATE '1991-12-07', 'aline.carvalho@example.com',  '83997778899', 'Rua Monsenhor Walfredo','110', NULL,     'Centro',             'João Pessoa',    'PB', '58010-480', 'PES-010', 'Conservação ambiental', 'DOUTORADO',      300.00)
),
p AS (
  INSERT INTO tb_pessoa (nome, cpf, data_nascimento, email, telefone, situacao_ativa,
                         logradouro, numero, complemento, bairro, cidade, uf, cep)
  SELECT nome, cpf, dn, email, tel, true, logr, num, comp, bairro, cidade, uf, cep FROM v
  ON CONFLICT (cpf) DO NOTHING
  RETURNING id, cpf
)
INSERT INTO tb_pesquisador (id, num_registro_institucional, area_principal_pesquisa, titulacao, valor_diario_bolsa)
SELECT p.id, v.reg, v.area, v.tit, v.bolsa FROM p JOIN v ON v.cpf = p.cpf;

-- ---------------------------------------------------------------------
-- Guia espeleologico (heranca JOINED)
-- ---------------------------------------------------------------------
WITH v (nome, cpf, dn, email, tel, logr, num, comp, bairro, cidade, uf, cep, cred, nivel, validade, qtd) AS (
VALUES
('Carlos Eduardo',   '12345678990', DATE '1985-07-20', 'carlos.eduardo@example.com',   '83999999999', 'Rua Diogo Velho',          '58',  NULL, 'Cruz das Armas', 'João Pessoa',    'PB', '58085-020', 'GUIA-001', 'NIVEL_II',  DATE '2027-12-31', 15),
('Fernanda Costa',   '55566677788', DATE '1994-09-05', 'fernanda.costa@example.com',   '83995544332', 'Rua Peregrino de Carvalho','77',  NULL, 'Jaguaribe',      'João Pessoa',    'PB', '58015-430', 'GUIA-002', 'NIVEL_III', DATE '2026-06-15', 32),
('Marcelo Santos',   '66677788899', DATE '1987-04-17', 'marcelo.santos@example.com',   '83991122334', 'Rua da Aurora',            '145', NULL, 'Centro',         'João Pessoa',    'PB', '58010-190', 'GUIA-003', 'NIVEL_I',   DATE '2027-08-20', 9),
('Juliana Freire',   '77788899900', DATE '1991-01-29', 'juliana.freire@example.com',   '83992233445', 'Rua Beira Rio',            '220', NULL, 'Altiplano',      'João Pessoa',    'PB', '58046-180', 'GUIA-004', 'NIVEL_II',  DATE '2028-02-10', 21),
('Roberto Lima',     '88899900011', DATE '1983-10-12', 'roberto.lima@example.com',     '83993344556', 'Rua Carlos Gomes',         '310', NULL, 'Centro',         'Campina Grande', 'PB', '58400-230', 'GUIA-005', 'NIVEL_III', DATE '2028-05-18', 45),
('Camila Duarte',    '99900011122', DATE '1996-07-08', 'camila.duarte@example.com',    '83994455667', 'Rua das Palmeiras',        '90',  NULL, 'Manaíra',        'João Pessoa',    'PB', '58038-300', 'GUIA-006', 'NIVEL_I',   DATE '2027-11-05', 7),
('Daniel Barbosa',   '00011122233', DATE '1989-05-23', 'daniel.barbosa@example.com',   '83995566778', 'Rua São Miguel',           '170', NULL, 'Torre',          'João Pessoa',    'PB', '58040-300', 'GUIA-007', 'NIVEL_II',  DATE '2028-01-15', 27),
('Priscila Moura',   '11122233344', DATE '1992-11-30', 'priscila.moura@example.com',   '83996677889', 'Rua do Sol',               '210', NULL, 'Centro',         'João Pessoa',    'PB', '58010-100', 'GUIA-008', 'NIVEL_III', DATE '2029-03-12', 38),
('Henrique Ramos',   '22233344455', DATE '1986-03-15', 'henrique.ramos@example.com',   '83997788990', 'Rua das Flores',           '130', NULL, 'Centro',         'Iporanga',       'SP', '18330-000', 'GUIA-009', 'NIVEL_II',  DATE '2028-09-30', 29),
('Vanessa Oliveira', '33344455560', DATE '1995-08-21', 'vanessa.oliveira@example.com', '83998899001', 'Rua Principal',           '55',  NULL, 'Centro',         'Eldorado',       'SP', '11960-000', 'GUIA-010', 'NIVEL_I',   DATE '2027-10-22', 12)
),
p AS (
  INSERT INTO tb_pessoa (nome, cpf, data_nascimento, email, telefone, situacao_ativa,
                         logradouro, numero, complemento, bairro, cidade, uf, cep)
  SELECT nome, cpf, dn, email, tel, true, logr, num, comp, bairro, cidade, uf, cep FROM v
  ON CONFLICT (cpf) DO NOTHING
  RETURNING id, cpf
)
INSERT INTO tb_guia_espeleologico (id, num_credenciamento, nivel_certificacao, data_validade_certificacao, qtd_expedicoes_concluidas)
SELECT p.id, v.cred, v.nivel, v.validade, v.qtd FROM p JOIN v ON v.cpf = p.cpf;

-- ---------------------------------------------------------------------
-- Caverna
-- ---------------------------------------------------------------------
INSERT INTO tb_caverna (nome_oficial, cod_cadastro_ambiental, municipio, uf,
                        latitude, longitude, datum_geodesico,
                        altitude, extensao, data_ultima_inspecao, acesso_atualmente_permitido)
VALUES
('Caverna do Diabo',     'CAV-001', 'Eldorado', 'SP', -24.5278, -48.6986, 'SIRGAS2000', 540.00, 6320.50, DATE '2026-03-10', true),
('Caverna Santana',      'CAV-002', 'Iporanga', 'SP', -24.5167, -48.6992, 'SIRGAS2000', 680.00, 5040.75, DATE '2026-05-20', true),
('Gruta da Pratinha',    'CAV-003', 'Iraquara', 'BA', -12.3833, -41.5667, 'SIRGAS2000', 620.00, 1200.30, DATE '2026-04-08', false),
('Gruta Azul',           'CAV-004', 'Bonito',   'MS', -21.1261, -56.4828, 'SIRGAS2000', 350.00,  890.40, DATE '2026-02-17', true),
('Caverna do Lago Azul', 'CAV-005', 'Bonito',   'MS', -21.1378, -56.5792, 'SIRGAS2000', 340.00,  720.80, DATE '2026-01-25', true),
('Gruta da Torrinha',    'CAV-006', 'Iraquara', 'BA', -12.3167, -41.6167, 'SIRGAS2000', 690.00, 4100.25, DATE '2026-06-12', true),
('Gruta Lapa Doce',      'CAV-007', 'Iraquara', 'BA', -12.3500, -41.5667, 'SIRGAS2000', 640.00, 8500.00, DATE '2026-05-03', true),
('Caverna da Onça',      'CAV-008', 'Pains',    'MG', -20.3700, -45.6700, 'SIRGAS2000', 720.00, 2750.60, DATE '2026-07-09', false),
('Gruta do Janelão',     'CAV-009', 'Januária', 'MG', -15.4700, -44.3600, 'SIRGAS2000', 510.00, 4600.90, DATE '2026-06-28', true),
('Gruta da Mangabeira',  'CAV-010', 'Ituaçu',   'BA', -13.8100, -41.3000, 'SIRGAS2000', 580.00, 3900.45, DATE '2026-07-20', true)
ON CONFLICT (cod_cadastro_ambiental) DO NOTHING;

-- ---------------------------------------------------------------------
-- Setor (um por caverna; denominacoes sao unicas neste seed)
-- ---------------------------------------------------------------------
INSERT INTO tb_setor (denominacao, nivel_estimado_dificuldade, profundidade_maxima, extensao_aproximada,
                      descricao, risco_inundacao, condicao_corrente, caverna_id)
SELECT v.den, v.nivel, v.prof, v.ext, v.descr, v.risco, v.cond, c.id
FROM (VALUES
('CAV-001', 'Galeria Principal',        'MODERADO', 12.00, 150.00, 'Trecho de entrada, com passagem alta e piso irregular',                       10.00, 'DISPONIVEL'),
('CAV-002', 'Galeria das Águas',        'ALTO',     28.50, 320.00, 'Galeria com trechos estreitos e presença de fluxo de água',                   35.00, 'DISPONIVEL'),
('CAV-003', 'Salão dos Cristais',       'BAIXO',     8.00, 210.00, 'Salão amplo com formações minerais e acesso facilitado',                       5.00, 'DISPONIVEL'),
('CAV-004', 'Galeria Azul',             'MODERADO', 18.00, 275.00, 'Galeria com formações calcárias e trechos parcialmente alagados',             20.00, 'DISPONIVEL'),
('CAV-005', 'Salão Subterrâneo',        'BAIXO',    10.50, 190.00, 'Área ampla utilizada para observação e estudos ambientais',                    8.00, 'DISPONIVEL'),
('CAV-006', 'Galeria Profunda',         'ALTO',     42.00, 480.00, 'Trecho profundo com passagens estreitas e terreno acidentado',                40.00, 'DISPONIVEL'),
('CAV-007', 'Galeria das Estalactites', 'MODERADO', 22.00, 360.00, 'Galeria com grande concentração de formações minerais',                      15.00, 'DISPONIVEL'),
('CAV-008', 'Galeria da Onça',          'ALTO',     35.00, 410.00, 'Trecho de difícil acesso com piso irregular e baixa iluminação natural',      30.00, 'DISPONIVEL'),
('CAV-009', 'Salão do Janelão',         'BAIXO',    15.00, 520.00, 'Grande salão com abertura natural e boa circulação de ar',                     7.00, 'DISPONIVEL'),
('CAV-010', 'Galeria da Mangabeira',    'MODERADO', 25.00, 390.00, 'Galeria com trechos inclinados e formações minerais preservadas',              18.00, 'DISPONIVEL'),
('CAV-001', 'Salão das Colunas',        'MODERADO', 14.00, 180.00, 'Salão com colunas de calcita e piso regular',                                12.00, 'DISPONIVEL'),
('CAV-001', 'Rio Subterrâneo',          'EXTREMO',  30.00, 260.00, 'Trecho com rio permanente e risco elevado de cheia',                       60.00, 'EM_MONITORAMENTO')
) AS v (cav, den, nivel, prof, ext, descr, risco, cond)
JOIN tb_caverna c ON c.cod_cadastro_ambiental = v.cav
WHERE NOT EXISTS (SELECT 1 FROM tb_setor s WHERE s.caverna_id = c.id AND s.denominacao = v.den);

-- ---------------------------------------------------------------------
-- Plano de seguranca + Expedicao (o plano nao tem chave natural: so e
-- criado junto com a expedicao, que e identificada pelo codigo)
-- ---------------------------------------------------------------------
CREATE TEMP TABLE _seed_exp (
    codigo text, titulo text, objetivo text, inicio timestamp, termino timestamp,
    orcamento numeric, custo numeric, qtd_max int, cav text, setor text,
    procs text[], lat numeric, lon numeric, tmax int, medica boolean
) ON COMMIT DROP;

INSERT INTO _seed_exp VALUES
('EXP-2026-001', 'Mapeamento inicial da Furna de Lampião',  'Levantamento topográfico e coleta de amostras minerais',
 '2026-10-01 08:00', '2026-10-03 18:00', 15000.00, 15000.00, 6,  'CAV-001', 'Galeria Principal',
 ARRAY['Evacuar pela entrada principal da caverna.','Manter o grupo reunido durante a evacuação.','Comunicar a equipe de apoio.'],
 -7.1195, -34.8450, 30, false),
('EXP-2026-002', 'Exploração da Caverna Santana',           'Exploração espeleológica e levantamento de novas galerias',
 '2026-11-10 07:30', '2026-11-12 17:00', 12000.00, 10000.00, 8,  'CAV-002', 'Galeria das Águas',
 ARRAY['Retornar pela rota previamente mapeada.','Realizar conferência dos participantes.','Acionar equipe de emergência se necessário.'],
 -7.2300, -35.8800, 20, true),
('EXP-2026-003', 'Inspeção da Gruta da Pratinha',           'Avaliação das condições de acesso e levantamento ambiental',
 '2026-12-05 09:00', '2026-12-05 16:00', 7500.00, 7000.00, 5,    'CAV-003', 'Salão dos Cristais',
 ARRAY['Interromper imediatamente a atividade.','Retornar pelo acesso sinalizado.','Informar qualquer ocorrência ao responsável.'],
 -12.3830, -41.5660, 30, false),
('EXP-2026-004', 'Estudo da Gruta Azul',                    'Análise geológica e registro fotográfico das formações',
 '2026-10-15 08:00', '2026-10-16 17:00', 9000.00, 8000.00, 7,    'CAV-004', 'Galeria Azul',
 ARRAY['Abandonar a área de pesquisa.','Seguir a rota de saída indicada.','Reunir todos os participantes no ponto externo.'],
 -21.1260, -56.4820, 15, true),
('EXP-2026-005', 'Monitoramento do Lago Azul',              'Monitoramento ambiental e análise da qualidade da água',
 '2026-10-22 09:00', '2026-10-23 16:00', 6800.00, 5000.00, 5,    'CAV-005', 'Salão Subterrâneo',
 ARRAY['Suspender a atividade.','Retornar pela rota de acesso.','Realizar conferência da equipe.'],
 -21.1370, -56.5790, 20, false),
('EXP-2026-006', 'Levantamento topográfico da Torrinha',    'Mapeamento das galerias e identificação de novos acessos',
 '2026-11-03 07:00', '2026-11-06 18:00', 18000.00, 18000.00, 10, 'CAV-006', 'Galeria Profunda',
 ARRAY['Retornar imediatamente pela galeria principal.','Manter comunicação entre os integrantes.','Acionar equipe externa em caso de emergência.'],
 -12.3160, -41.6160, 15, true),
('EXP-2026-007', 'Exploração da Lapa Doce',                 'Estudo das formações minerais e levantamento espeleológico',
 '2026-11-18 08:00', '2026-11-20 17:00', 13500.00, 13000.00, 8,  'CAV-007', 'Galeria das Estalactites',
 ARRAY['Interromper o levantamento.','Seguir a sinalização de saída.','Reunir a equipe no ponto externo.'],
 -12.3500, -41.5660, 25, false),
('EXP-2026-008', 'Inspeção da Caverna da Onça',             'Avaliação estrutural e análise das condições de segurança',
 '2026-12-01 08:30', '2026-12-02 17:00', 8200.00, 7500.00, 6,    'CAV-008', 'Galeria da Onça',
 ARRAY['Suspender imediatamente a atividade.','Retornar pela rota segura.','Solicitar apoio da equipe de emergência.'],
 -20.3700, -45.6700, 15, true),
('EXP-2026-009', 'Mapeamento da Gruta do Janelão',          'Levantamento cartográfico e registro das galerias',
 '2026-12-08 07:30', '2026-12-10 18:00', 16000.00, 15000.00, 9,  'CAV-009', 'Salão do Janelão',
 ARRAY['Retornar pela rota principal.','Verificar a presença de todos os participantes.','Comunicar o encerramento da atividade.'],
 -15.4700, -44.3600, 30, false),
('EXP-2026-010', 'Avaliação da Gruta da Mangabeira',        'Inventário ambiental e avaliação das condições de conservação',
 '2026-12-15 08:00', '2026-12-17 17:00', 11000.00, 10000.00, 7,  'CAV-010', 'Galeria da Mangabeira',
 ARRAY['Interromper a atividade.','Seguir a rota de saída indicada.','Comunicar qualquer ocorrência à coordenação.'],
 -13.8100, -41.3000, 25, false),
('EXP-2026-011', 'Segunda campanha na Caverna do Diabo', 'Mapeamento complementar de galerias laterais e monitoramento de umidade',
 '2026-11-30 08:00', '2026-12-03 17:00', 9500.00, 2500.00, 6, 'CAV-001', 'Galeria Principal',
 ARRAY['Evacuar pela entrada principal.','Manter o grupo reunido.','Comunicar a equipe de apoio.'],
 -24.5278, -48.6986, 30, false),
('EXP-2026-012', 'Levantamento hidrológico do Rio Subterrâneo', 'Medição de vazão e coleta de amostras de água ao longo do curso subterrâneo',
 '2027-01-12 07:30', '2027-01-14 18:00', 22000.00, 0.00, 8, 'CAV-001', 'Galeria Principal',
 ARRAY['Interromper a medição imediatamente.','Retornar pela rota elevada.','Acionar a equipe externa.'],
 -24.5280, -48.6990, 20, true),
('EXP-2026-013', 'Prospecção de novas galerias em Santana', 'Prospecção espeleológica de trechos ainda não mapeados',
 '2027-02-02 08:00', '2027-02-04 17:00', 30000.00, 0.00, 10, 'CAV-002', NULL,
 ARRAY['Retornar pela rota mapeada.','Realizar conferência dos participantes.','Acionar a equipe de emergência.'],
 -24.5167, -48.6992, 15, true),
('EXP-2026-014', 'Registro fotográfico da Gruta Azul', 'Documentação fotográfica das formações calcárias para catálogo',
 '2026-12-20 09:00', '2026-12-21 16:00', 5000.00, 0.00, 5, 'CAV-004', 'Galeria Azul',
 ARRAY['Suspender o registro.','Seguir a rota de saída indicada.','Reunir todos no ponto externo.'],
 -21.1261, -56.4828, 30, false),
('EXP-2026-015', 'Reavaliação geológica da Torrinha', 'Análise comparativa das formações com o levantamento anterior',
 '2026-09-14 07:00', '2026-09-16 18:00', 20000.00, 21500.00, 7, 'CAV-006', 'Galeria Profunda',
 ARRAY['Retornar pela galeria principal.','Manter comunicação entre os integrantes.','Acionar a equipe externa.'],
 -12.3167, -41.6167, 25, false);

DO $$
DECLARE
    r        _seed_exp%ROWTYPE;
    v_cav    bigint;
    v_plano  bigint;
BEGIN
    FOR r IN SELECT * FROM _seed_exp ORDER BY codigo LOOP
        CONTINUE WHEN EXISTS (SELECT 1 FROM tb_expedicao WHERE codigo = r.codigo);

        SELECT id INTO v_cav FROM tb_caverna WHERE cod_cadastro_ambiental = r.cav;
        IF v_cav IS NULL THEN
            RAISE EXCEPTION 'Caverna % nao encontrada para a expedicao %', r.cav, r.codigo;
        END IF;

        INSERT INTO tb_plano_seguranca (latitude, longitude, datum_geodesico,
                                        tempo_max_sem_comunicacao_min, telefone_emergencia,
                                        necessidade_equipe_medica)
        VALUES (r.lat, r.lon, 'SIRGAS2000', r.tmax, '193', r.medica)
        RETURNING id INTO v_plano;

        INSERT INTO tb_plano_seguranca_procedimento_evacuacao (plano_seguranca_id, ordem, procedimento)
        SELECT v_plano, (t.ord - 1)::int, t.proc
        FROM unnest(r.procs) WITH ORDINALITY AS t (proc, ord);

        INSERT INTO tb_expedicao (codigo, titulo, objetivo, inicio_previsto, termino_previsto,
                                  orcamento_aprovado, custo_realizado, qtd_max_participantes,
                                  situacao, cancelamento_emergencial, caverna_id, plano_seguranca_id)
        VALUES (r.codigo, r.titulo, r.objetivo, r.inicio, r.termino,
                r.orcamento, r.custo, r.qtd_max,
                'PLANEJADA', false, v_cav, v_plano);
    END LOOP;
END $$;

-- Expedicao <-> Setor (tb_expedicao_setor)
INSERT INTO tb_expedicao_setor (expedicao_id, setor_id)
SELECT e.id, s.id
FROM _seed_exp x
JOIN tb_expedicao e ON e.codigo = x.codigo
JOIN tb_setor s     ON s.denominacao = x.setor
WHERE NOT EXISTS (SELECT 1 FROM tb_expedicao_setor es WHERE es.expedicao_id = e.id AND es.setor_id = s.id);

-- Setores adicionais (expedicoes com mais de um setor)
INSERT INTO tb_expedicao_setor (expedicao_id, setor_id)
SELECT e.id, s.id
FROM (VALUES
('EXP-2026-001', 'Rio Subterrâneo'),
('EXP-2026-011', 'Salão das Colunas'),
('EXP-2026-012', 'Salão das Colunas'),
('EXP-2026-012', 'Rio Subterrâneo')
) AS v (exp_cod, setor_den)
JOIN tb_expedicao e ON e.codigo = v.exp_cod
JOIN tb_setor s     ON s.denominacao = v.setor_den
WHERE NOT EXISTS (SELECT 1 FROM tb_expedicao_setor es WHERE es.expedicao_id = e.id AND es.setor_id = s.id);

-- Situacao, cancelamento e custo realizado por expedicao (cenarios para os filtros).
-- Reaplicar o seed redefine estes tres campos para as expedicoes do seed.
UPDATE tb_expedicao e
SET situacao = v.situacao,
    cancelamento_emergencial = v.cancel,
    custo_realizado = v.custo
FROM (VALUES
('EXP-2026-001', 'CONCLUIDA',    false, 15000.00::numeric),
('EXP-2026-002', 'CONCLUIDA',    false, 10000.00::numeric),
('EXP-2026-003', 'CANCELADA',    true,   1200.00::numeric),
('EXP-2026-004', 'CANCELADA',    false,     0.00::numeric),
('EXP-2026-005', 'PLANEJADA',    false, NULL::numeric),
('EXP-2026-006', 'CONCLUIDA',    false, 18000.00::numeric),
('EXP-2026-007', 'PLANEJADA',    false, NULL::numeric),
('EXP-2026-008', 'EM_ANDAMENTO', false,  3000.00::numeric),
('EXP-2026-009', 'AUTORIZADA',   false, NULL::numeric),
('EXP-2026-010', 'AUTORIZADA',   false, NULL::numeric),
('EXP-2026-011', 'EM_ANDAMENTO', false,  2500.00::numeric),
('EXP-2026-012', 'PLANEJADA',    false, NULL::numeric),
('EXP-2026-013', 'PLANEJADA',    false, NULL::numeric),
('EXP-2026-014', 'AUTORIZADA',   false, NULL::numeric),
('EXP-2026-015', 'CONCLUIDA',    false, 21500.00::numeric)
) AS v (codigo, situacao, cancel, custo)
WHERE e.codigo = v.codigo;

-- ---------------------------------------------------------------------
-- Autorizacao ambiental
-- ---------------------------------------------------------------------
INSERT INTO tb_autorizacao_ambiental (num, orgao_emissor, data_emissao, validade, situacao, observacoes, expedicao_id)
SELECT v.num, v.orgao, v.emissao, v.validade, v.situacao, v.obs, e.id
FROM (VALUES
(1001, 'IBAMA',  DATE '2026-09-01', DATE '2027-09-01', 'VIGENTE',  'Autorização ambiental vigente.',                    'EXP-2026-001'),
(1002, 'ICMBio', DATE '2026-08-15', DATE '2027-08-15', 'VIGENTE',  'Autorização para pesquisa espeleológica.',          'EXP-2026-002'),
(1003, 'IBAMA',  DATE '2026-07-10', DATE '2026-12-31', 'EXPIRADA', 'Autorização encerrada por término da validade.',     'EXP-2026-003'),
(1004, 'ICMBio', DATE '2026-06-20', DATE '2026-12-20', 'NEGADA',   'Solicitação não aprovada pelo órgão ambiental.',    'EXP-2026-004'),
(1005, 'IBAMA',  DATE '2026-09-10', DATE '2027-09-10', 'PENDENTE', 'Aguardando análise do órgão ambiental.',            'EXP-2026-005'),
(1006, 'ICMBio', DATE '2026-09-12', DATE '2027-09-12', 'VIGENTE',  'Autorização ambiental vigente.',                    'EXP-2026-006'),
(1007, 'ICMBio', DATE '2026-11-15', DATE '2027-11-15', 'VIGENTE',  'Autorização vigente para inspeção estrutural.',        'EXP-2026-008'),
(1008, 'IBAMA',  DATE '2026-11-20', DATE '2027-11-20', 'VIGENTE',  'Autorização vigente para levantamento cartográfico.',  'EXP-2026-009'),
(1009, 'ICMBio', DATE '2026-11-22', DATE '2027-11-22', 'VIGENTE',  'Autorização vigente para inventário ambiental.',       'EXP-2026-010'),
(1010, 'IBAMA',  DATE '2026-11-10', DATE '2027-11-10', 'VIGENTE',  'Autorização vigente para campanha complementar.',      'EXP-2026-011'),
(1013, 'ICMBio', DATE '2026-11-12', DATE '2027-01-31', 'PENDENTE', 'Renovação em análise pelo órgão ambiental.',           'EXP-2026-011'),
(1011, 'ICMBio', DATE '2026-11-25', DATE '2027-11-25', 'VIGENTE',  'Autorização vigente para registro fotográfico.',       'EXP-2026-014'),
(1012, 'IBAMA',  DATE '2026-08-01', DATE '2026-10-31', 'EXPIRADA', 'Autorização expirada após a conclusão da expedição.', 'EXP-2026-015')
) AS v (num, orgao, emissao, validade, situacao, obs, exp_cod)
JOIN tb_expedicao e ON e.codigo = v.exp_cod
WHERE NOT EXISTS (SELECT 1 FROM tb_autorizacao_ambiental a WHERE a.num = v.num AND a.expedicao_id = e.id);

-- ---------------------------------------------------------------------
-- Relatorio (1 por expedicao)
-- arquivo_completo: coluna bytea (TUR-07: @Lob -> bytea).
-- FIXME(dados): datas de submissao anteriores as datas das expedicoes
-- (herdado do seed Java).
-- ---------------------------------------------------------------------
INSERT INTO tb_relatorio (titulo, resumo, dt_submissao, numero_paginas, situacao,
                          arquivo_completo, publicacao_autorizada, expedicao_id)
SELECT v.titulo, v.resumo, v.dt, v.paginas, v.situacao,
       convert_to('Relatório fictício da Expedição ' || v.n, 'UTF8'),
       v.publicar, e.id
FROM (VALUES
(1,  'Relatório da Expedição Caverna do Diabo',     'Relatório final contendo os resultados da exploração e levantamento da caverna.',          TIMESTAMP '2026-01-20 14:30', 25, 'APROVADO',      true,  'EXP-2026-001'),
(2,  'Relatório da Expedição Gruta Azul',           'Descrição das atividades realizadas durante a exploração da Gruta Azul.',                  TIMESTAMP '2026-02-05 10:15', 18, 'SUBMETIDO',     false, 'EXP-2026-002'),
(3,  'Relatório da Expedição Serra Branca',         'Resultados do levantamento topográfico e ambiental realizado na região.',                  TIMESTAMP '2026-02-18 16:00', 32, 'APROVADO',      true,  'EXP-2026-003'),
(4,  'Relatório da Expedição Pedra Furada',         'Registro das atividades de campo e dos dados coletados durante a expedição.',              TIMESTAMP '2026-03-03 09:45', 21, 'REJEITADO',     false, 'EXP-2026-004'),
(5,  'Relatório da Expedição Caverna Encantada',    'Relatório contendo observações ambientais e registros fotográficos da expedição.',         TIMESTAMP '2026-03-17 11:20', 40, 'APROVADO',      true,  'EXP-2026-005'),
(6,  'Relatório da Expedição Gruta das Pedras',     'Resultados da exploração e análise das formações geológicas encontradas.',                 TIMESTAMP '2026-04-02 13:10', 27, 'SUBMETIDO',     false, 'EXP-2026-006'),
(7,  'Relatório da Expedição Vale Profundo',        'Documentação das atividades realizadas e dos resultados obtidos em campo.',                TIMESTAMP '2026-04-21 15:30', 35, 'EM_ANALISE',    true,  'EXP-2026-007'),
(8,  'Relatório da Expedição Caverna Escura',       'Relatório técnico sobre a exploração e caracterização da caverna.',                        TIMESTAMP '2026-05-08 08:50', 22, 'EM_ANALISE',    false, 'EXP-2026-008'),
(9,  'Relatório da Expedição Serra do Cruzeiro',    'Resultados do estudo geológico e ambiental realizado durante a expedição.',                TIMESTAMP '2026-05-26 10:40', 31, 'EM_ELABORACAO', true,  'EXP-2026-009'),
(10, 'Relatório da Expedição Gruta do Lampião',     'Relatório final com os resultados da exploração e das análises realizadas.',               TIMESTAMP '2026-06-12 17:15', 45, 'APROVADO',      true,  'EXP-2026-010')
) AS v (n, titulo, resumo, dt, paginas, situacao, publicar, exp_cod)
JOIN tb_expedicao e ON e.codigo = v.exp_cod
WHERE NOT EXISTS (SELECT 1 FROM tb_relatorio r WHERE r.expedicao_id = e.id);

-- ---------------------------------------------------------------------
-- Participacao (pessoa por CPF, expedicao por codigo)
-- ---------------------------------------------------------------------
INSERT INTO tb_participacao (pessoa_id, expedicao_id, papel_participante, data_confirmacao,
                             valor_diaria, qtd_prevista_dias, presenca_confirmada, observacoes)
SELECT p.id, e.id, v.papel, v.dt, v.diaria, v.dias, v.presenca, v.obs
FROM (VALUES
('10293847561', 'EXP-2026-001', 'PESQUISADOR',        DATE '2026-10-01', 350.00, 3, true,  'Participação confirmada para levantamento ambiental.'),
('22233344450', 'EXP-2026-001', 'GUIA_ESPELEOLOGICO', DATE '2026-10-02', 280.00, 3, true,  'Guia responsável pelo acesso à caverna.'),
('34567890122', 'EXP-2026-002', 'PESQUISADOR',        DATE '2026-10-05', 400.00, 4, true,  'Responsável pela análise geológica.'),
('45678901233', 'EXP-2026-002', 'GUIA_ESPELEOLOGICO', DATE '2026-10-06', 300.00, 4, false, 'Aguardando confirmação da presença.'),
('56789012344', 'EXP-2026-003', 'PESQUISADOR',        DATE '2026-10-10', 375.00, 5, true,  'Pesquisador responsável pelo inventário da fauna.'),
('67890123455', 'EXP-2026-004', 'AUXILIAR',           DATE '2026-10-12', 275.00, 2, true,  'Experiência prévia na região da expedição.'),
('78901234566', 'EXP-2026-005', 'COORDENADOR',        DATE '2026-10-15', 420.00, 6, false, 'Participação condicionada à confirmação do cronograma.'),
('89012345677', 'EXP-2026-006', 'FOTOGRAFO',          DATE '2026-10-18', 290.00, 3, true,  'Responsável pela orientação durante a exploração.'),
('90123456788', 'EXP-2026-007', 'TECNICO',            DATE '2026-10-20', 390.00, 4, true,  'Responsável pela coleta de amostras.'),
('01234567899', 'EXP-2026-008', 'TECNICO',            DATE '2026-10-22', 310.00, 5, false, 'Participante aguardando confirmação logística.'),
('10293847561', 'EXP-2026-011', 'PESQUISADOR',        DATE '2026-11-20', 350.00, 4, true,  'Responsável pelo mapeamento complementar.'),
('22233344450', 'EXP-2026-011', 'GUIA_ESPELEOLOGICO', DATE '2026-11-21', 280.00, 4, true,  'Guia do acesso às galerias laterais.'),
('34567890122', 'EXP-2026-011', 'TECNICO',            DATE '2026-11-22', 310.00, 4, false, 'Aguardando confirmação logística.'),
('45678901233', 'EXP-2026-014', 'COORDENADOR',        DATE '2026-12-05', 420.00, 2, true,  'Coordenação do registro fotográfico.'),
('56789012344', 'EXP-2026-014', 'FOTOGRAFO',          DATE '2026-12-06', 290.00, 2, true,  'Fotógrafo responsável pelo catálogo.'),
('67890123455', 'EXP-2026-015', 'PESQUISADOR',        DATE '2026-09-01', 400.00, 3, true,  'Análise geológica comparativa.'),
('78901234566', 'EXP-2026-015', 'AUXILIAR',           DATE '2026-09-02', 275.00, 3, true,  'Apoio de campo durante a reavaliação.')
) AS v (cpf, exp_cod, papel, dt, diaria, dias, presenca, obs)
JOIN tb_pessoa p    ON p.cpf = v.cpf
JOIN tb_expedicao e ON e.codigo = v.exp_cod
ON CONFLICT (pessoa_id, expedicao_id) DO NOTHING;

-- ---------------------------------------------------------------------
-- Coleta cientifica (pesquisador por num_registro, expedicao por codigo,
-- setor por denominacao)
-- FIXME(dados): as datas (ago/set 2026) sao anteriores as expedicoes
-- (out/dez 2026) e alguns setores nao pertencem a expedicao da coleta
-- (herdado do seed Java).
-- ---------------------------------------------------------------------
INSERT INTO tb_coleta_cientifica (data_hora_coleta, metodo_empregado, descricao_ponto, temperatura,
                                  umidade_relativa, profundidade, observacoes, situacao_validacao,
                                  pesquisador_id, expedicao_id, setor_id)
SELECT v.dh, v.metodo, v.descr, v.temp, v.umid, v.prof, v.obs, v.situacao, pq.id, e.id, s.id
FROM (VALUES
(TIMESTAMP '2026-08-10 09:30', 'COLETA_MANUAL',        'Entrada principal da caverna, próximo à área de vegetação.',        22.50, 78.50,  5.20, 'Presença de sedimentos e pequenas espécies de invertebrados.',              'VALIDADA',  'PES-001', 'EXP-2026-001', 'Galeria Principal'),
(TIMESTAMP '2026-08-10 11:15', 'ARMADILHA',            'Galeria lateral com baixa luminosidade e solo úmido.',              19.80, 86.20, 18.75, 'Armadilha instalada para monitoramento da fauna cavernícola.',              'PENDENTE',  'PES-002', 'EXP-2026-001', 'Galeria das Águas'),
(TIMESTAMP '2026-08-15 08:45', 'AMOSTRAGEM_DE_SOLO',   'Salão principal com presença de formações calcárias.',              18.30, 91.40, 32.10, 'Foram observadas formações de estalactites e estalagmites.',                'VALIDADA',  'PES-003', 'EXP-2026-002', 'Salão dos Cristais'),
(TIMESTAMP '2026-08-15 14:20', 'AMOSTRAGEM_DE_AGUA',   'Pequeno curso de água localizado no interior da caverna.',          17.90, 94.75, 41.60, 'Água com aspecto transparente e fluxo moderado.',                           'PENDENTE',  'PES-004', 'EXP-2026-002', 'Galeria Azul'),
(TIMESTAMP '2026-08-22 10:00', 'ARMADILHA_FOTOGRAFICA','Área de deposição de sedimentos próxima ao curso de água.',          18.75, 89.30, 27.40, 'Amostra coletada para análise granulométrica.',                             'VALIDADA',  'PES-005', 'EXP-2026-003', 'Salão Subterrâneo'),
(TIMESTAMP '2026-08-22 15:35', 'ARMADILHA_FOTOGRAFICA','Galeria estreita com evidências de atividade de morcegos.',          16.40, 96.10, 53.80, 'Registros fotográficos realizados sem interferência no ambiente.',          'VALIDADA',  'PES-006', 'EXP-2026-003', 'Galeria Profunda'),
(TIMESTAMP '2026-08-29 09:10', 'REDE_DE_NEVOA',        'Área próxima ao teto da galeria, utilizada para captura de fauna.', 20.10, 83.60, 14.25, 'Captura realizada temporariamente para identificação da espécie.',           'REJEITADA', 'PES-007', 'EXP-2026-004', 'Galeria das Estalactites'),
(TIMESTAMP '2026-08-29 13:50', 'COLETA_MANUAL',        'Trecho profundo da galeria com solo argiloso.',                     15.85, 97.20, 67.50, 'Amostra de material orgânico coletada para análise laboratorial.',          'PENDENTE',  'PES-008', 'EXP-2026-004', 'Galeria da Onça'),
(TIMESTAMP '2026-09-05 08:25', 'AMOSTRAGEM_DE_SOLO',   'Área de solo compacto localizada em uma galeria secundária.',       17.25, 92.80, 38.90, 'Coleta realizada em três pontos distintos para comparação.',                'VALIDADA',  'PES-009', 'EXP-2026-005', 'Salão do Janelão'),
(TIMESTAMP '2026-09-05 16:40', 'OBSERVACAO_DIRETA',    'Câmara subterrânea com elevada umidade e ausência de iluminação natural.', 14.60, 98.45, 82.30, 'Ambiente apresenta condições favoráveis à ocorrência de organismos troglóbios.', 'PENDENTE',  'PES-010', 'EXP-2026-005', 'Galeria da Mangabeira')
) AS v (dh, metodo, descr, temp, umid, prof, obs, situacao, reg, exp_cod, setor_den)
JOIN tb_pesquisador pq ON pq.num_registro_institucional = v.reg
JOIN tb_expedicao e    ON e.codigo = v.exp_cod
JOIN tb_setor s        ON s.denominacao = v.setor_den
WHERE NOT EXISTS (SELECT 1 FROM tb_coleta_cientifica c WHERE c.data_hora_coleta = v.dh AND c.pesquisador_id = pq.id);

-- ---------------------------------------------------------------------
-- Equipamento
-- FIXME(dados): EQP-010 se chama "Capacete de protecao" mas tem tipo GPS
-- (herdado do seed Java).
-- ---------------------------------------------------------------------
INSERT INTO tb_equipamento (cod_patrimonial, nome, tipo, fabricante, valor_aquisicao, data_compra,
                            data_ultima_manutencao, situacao_operacional, indicacao_calibracao)
VALUES
('EQP-001', 'Capacete com luz frontal',        'CAPACETE',          'Petzl',        450.00, DATE '2024-03-10', DATE '2026-06-01', 'DISPONIVEL',    false),
('EQP-002', 'Corda estática 60m',              'CORDA',             'Singing Rock', 890.00, DATE '2023-11-05', DATE '2026-05-20', 'EM_USO',        false),
('EQP-003', 'Detector de gases portátil',      'DETECTOR_DE_GASES', 'Dräger',      3200.00, DATE '2025-01-15', DATE '2026-08-01', 'DISPONIVEL',    true),
('EQP-004', 'Câmera de ação subaquática',      'CAMERA',            'GoPro',       2100.00, DATE '2024-07-22', NULL,              'EM_MANUTENCAO', false),
('EQP-005', 'GPS de navegação',                'GPS',               'Garmin',      1350.00, DATE '2022-09-30', DATE '2026-04-10', 'DISPONIVEL',    true),
('EQP-006', 'Lanterna de mão reforçada',       'LANTERNA',          'Fenix',        280.00, DATE '2025-04-18', NULL,              'DANIFICADO',    false),
('EQP-007', 'Lanterna solar',                  'LANTERNA',          'Fenix',        280.00, DATE '2025-04-18', NULL,              'DANIFICADO',    false),
('EQP-008', 'Câmera de ação noturna',          'CAMERA',            'GoPro',       2800.00, DATE '2025-04-18', NULL,              'DISPONIVEL',    false),
('EQP-009', 'GPS de navegação subaquática',    'GPS',               'Garmin',      1350.00, DATE '2022-09-30', DATE '2026-04-10', 'DISPONIVEL',    true),
('EQP-010', 'Capacete de proteção',            'GPS',               'Garmin',      1350.00, DATE '2022-09-30', DATE '2026-04-10', 'DISPONIVEL',    true)
ON CONFLICT (cod_patrimonial) DO NOTHING;

-- ---------------------------------------------------------------------
-- Movimentacao
-- FIXME(dados): movimentacoes ja devolvidas estao com estado_retorno
-- PENDENTE e equipamentos DANIFICADO aparecem emprestados (herdado do
-- seed Java).
-- ---------------------------------------------------------------------
INSERT INTO tb_movimentacao (dt_hora_retirada, dt_previsao_devolucao, dt_devolucao, estado_saida,
                             estado_retorno, custo_avaria, expedicao_id, equipamento_id, pessoa_id)
SELECT v.retirada, v.previsao, v.devolucao, v.saida, v.retorno, v.avaria, e.id, q.id, p.id
FROM (VALUES
(TIMESTAMP '2026-08-01 08:30', DATE '2026-08-05', DATE '2026-08-05', 'PENDENTE', 'PENDENTE', 0.00,   'EXP-2026-001', 'EQP-001', '10293847561'),
(TIMESTAMP '2026-08-03 09:00', DATE '2026-08-08', DATE '2026-08-08', 'PENDENTE', 'PENDENTE', 150.00, 'EXP-2026-002', 'EQP-002', '22233344450'),
(TIMESTAMP '2026-08-10 07:45', DATE '2026-08-15', DATE '2026-08-14', 'PENDENTE', 'PENDENTE', 0.00,   'EXP-2026-003', 'EQP-003', '34567890122'),
(TIMESTAMP '2026-08-12 10:15', DATE '2026-08-18', DATE '2026-08-18', 'PENDENTE', 'PENDENTE', 75.50,  'EXP-2026-004', 'EQP-004', '45678901233'),
(TIMESTAMP '2026-08-20 08:00', DATE '2026-08-25', DATE '2026-08-24', 'PENDENTE', 'PENDENTE', 0.00,   'EXP-2026-005', 'EQP-005', '56789012344'),
(TIMESTAMP '2026-09-01 09:30', DATE '2026-09-07', NULL,              'PENDENTE', NULL,       NULL,   'EXP-2026-001', 'EQP-006', '67890123455'),
(TIMESTAMP '2026-09-03 08:45', DATE '2026-09-10', NULL,              'PENDENTE', NULL,       NULL,   'EXP-2026-002', 'EQP-007', '78901234566'),
(TIMESTAMP '2026-09-05 10:00', DATE '2026-09-12', NULL,              'PENDENTE', NULL,       NULL,   'EXP-2026-003', 'EQP-008', '89012345677'),
(TIMESTAMP '2026-09-08 07:30', DATE '2026-09-15', NULL,              'PENDENTE', NULL,       NULL,   'EXP-2026-004', 'EQP-009', '90123456788'),
(TIMESTAMP '2026-09-10 09:15', DATE '2026-09-17', NULL,              'PENDENTE', NULL,       NULL,   'EXP-2026-005', 'EQP-010', '01234567899')
) AS v (retirada, previsao, devolucao, saida, retorno, avaria, exp_cod, eqp, cpf)
JOIN tb_expedicao e   ON e.codigo = v.exp_cod
JOIN tb_equipamento q ON q.cod_patrimonial = v.eqp
JOIN tb_pessoa p      ON p.cpf = v.cpf
WHERE NOT EXISTS (SELECT 1 FROM tb_movimentacao m WHERE m.equipamento_id = q.id AND m.dt_hora_retirada = v.retirada);

-- ---------------------------------------------------------------------
-- Amostra (coleta identificada por data/hora)
-- ---------------------------------------------------------------------
INSERT INTO tb_amostra (cod_campo, categoria_amostra, volume, unidade_medida, dt_acondicionamento,
                        condicao_conservacao, indicacao_material_perigoso, observacoes, coleta_cientifica_id)
SELECT v.cod, v.categoria, v.volume, v.unidade, v.dt, v.condicao, v.perigoso, v.obs, c.id
FROM (VALUES
('AM-001', 'GEOLOGICA',    250.00, 'MILILITRO',  TIMESTAMP '2026-08-01 09:00', 'EXCELENTE', false, 'Amostra de água coletada na entrada da caverna.',     TIMESTAMP '2026-08-10 09:30'),
('AM-002', 'MINERAL',      500.00, 'MILILITRO',  TIMESTAMP '2026-08-01 09:30', 'REGULAR',   false, 'Amostra de água coletada em região subterrânea.',     TIMESTAMP '2026-08-10 09:30'),
('AM-003', 'ARQUEOLOGICA', 150.00, 'UNIDADE',    TIMESTAMP '2026-08-02 10:00', 'DANIFICADA',false, 'Amostra de sedimento do interior da caverna.',        TIMESTAMP '2026-08-10 11:15'),
('AM-004', 'GEOLOGICA',     75.00, 'LITRO',      TIMESTAMP '2026-08-02 10:30', 'EXCELENTE', false, 'Amostra de solo para análise laboratorial.',          TIMESTAMP '2026-08-10 11:15'),
('AM-005', 'OUTRA',        100.00, 'MILILITRO',  TIMESTAMP '2026-08-03 08:00', 'REGULAR',   true,  'Amostra identificada com possível material perigoso.',TIMESTAMP '2026-08-15 08:45'),
('AM-006', 'BIOLOGICA',    300.00, 'MILILITRO',  TIMESTAMP '2026-08-03 08:30', 'BOA',       false, 'Amostra de água para análise química.',               TIMESTAMP '2026-08-15 08:45'),
('AM-007', 'OUTRA',        200.00, 'QUILOGRAMA', TIMESTAMP '2026-08-04 11:00', 'DANIFICADA',false, 'Amostra mineral coletada em formação rochosa.',       TIMESTAMP '2026-08-15 14:20'),
('AM-008', 'ARQUEOLOGICA',  50.00, 'MILILITRO',  TIMESTAMP '2026-08-04 11:30', 'EXCELENTE', false, 'Amostra líquida para avaliação microbiológica.',     TIMESTAMP '2026-08-15 14:20'),
('AM-009', 'MINERAL',      125.00, 'METRO',      TIMESTAMP '2026-08-05 13:00', 'RUIM',      false, 'Amostra de material orgânico.',                       TIMESTAMP '2026-08-22 10:00'),
('AM-010', 'BIOLOGICA',    400.00, 'MILILITRO',  TIMESTAMP '2026-08-05 13:30', 'BOA',       false, 'Amostra de água coletada para comparação.',           TIMESTAMP '2026-08-22 10:00')
) AS v (cod, categoria, volume, unidade, dt, condicao, perigoso, obs, coleta_dh)
JOIN tb_coleta_cientifica c ON c.data_hora_coleta = v.coleta_dh
ON CONFLICT (cod_campo) DO NOTHING;

-- ---------------------------------------------------------------------
-- Usuarios de demonstracao (um por perfil). Senha em BCrypt via pgcrypto.
-- Ao contrario das demais secoes, reaplicar o seed REDEFINE a senha e o
-- estado destes tres usuarios, para as credenciais do README sempre valerem.
-- ---------------------------------------------------------------------
CREATE EXTENSION IF NOT EXISTS pgcrypto;

INSERT INTO tb_usuario (username, senha_hash, ativo)
VALUES
('admin',       crypt('admin123',       gen_salt('bf', 10)), true),
('pesquisador', crypt('pesquisador123', gen_salt('bf', 10)), true),
('consulta',    crypt('consulta123',    gen_salt('bf', 10)), true)
ON CONFLICT (username) DO UPDATE
   SET senha_hash = EXCLUDED.senha_hash,
       ativo      = EXCLUDED.ativo;

INSERT INTO tb_usuario_perfil (usuario_id, perfil)
SELECT u.id, v.perfil
FROM (VALUES
        ('admin',       'ADMINISTRADOR'),
        ('pesquisador', 'PESQUISADOR'),
        ('consulta',    'CONSULTA')
     ) AS v (username, perfil)
JOIN tb_usuario u ON u.username = v.username
ON CONFLICT DO NOTHING;

COMMIT;

-- Resumo
SELECT 'tb_pessoa' AS tabela, count(*) FROM tb_pessoa
UNION ALL SELECT 'tb_pesquisador', count(*) FROM tb_pesquisador
UNION ALL SELECT 'tb_guia_espeleologico', count(*) FROM tb_guia_espeleologico
UNION ALL SELECT 'tb_caverna', count(*) FROM tb_caverna
UNION ALL SELECT 'tb_setor', count(*) FROM tb_setor
UNION ALL SELECT 'tb_plano_seguranca', count(*) FROM tb_plano_seguranca
UNION ALL SELECT 'tb_expedicao', count(*) FROM tb_expedicao
UNION ALL SELECT 'tb_expedicao_setor', count(*) FROM tb_expedicao_setor
UNION ALL SELECT 'tb_autorizacao_ambiental', count(*) FROM tb_autorizacao_ambiental
UNION ALL SELECT 'tb_relatorio', count(*) FROM tb_relatorio
UNION ALL SELECT 'tb_participacao', count(*) FROM tb_participacao
UNION ALL SELECT 'tb_coleta_cientifica', count(*) FROM tb_coleta_cientifica
UNION ALL SELECT 'tb_equipamento', count(*) FROM tb_equipamento
UNION ALL SELECT 'tb_movimentacao', count(*) FROM tb_movimentacao
UNION ALL SELECT 'tb_amostra', count(*) FROM tb_amostra
UNION ALL SELECT 'tb_usuario', count(*) FROM tb_usuario
UNION ALL SELECT 'tb_usuario_perfil', count(*) FROM tb_usuario_perfil;

-- Expedicoes por situacao
SELECT situacao, count(*) AS qtd FROM tb_expedicao GROUP BY situacao ORDER BY situacao;
