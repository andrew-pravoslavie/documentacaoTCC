---
aliases: [Versão Inicial do TG1, Início do TCC]
tags: [redacao, tcc, rascunho]
---

# Versão Inicial do TG1 — Sumário, Introdução e Tópicos

> [!WARNING] Rascunho de trabalho (16/11/2026)
> A Introdução abaixo reorganiza o [[01 - Introdução (Rascunho Consolidado)]] nas subseções da [[00 - Estrutura Geral do Trabalho (ABNT)]] e acrescenta contexto e a descrição do protótipo. O rascunho original foi preservado.
> - Trechos marcados com **[CONFERIR]** dependem de abrir a fonte e confirmar o dado e a página antes de entregar. As fontes estão em [[Levantamento de Fontes (nov-2026)]].
> - Trechos marcados com **[DECIDIR]** dependem de decisão com o orientador ([[Plano de Escrita da Monografia]], seção 2).
> - Nenhum número estatístico foi inserido: os dados entram quando forem localizados na fonte primária.

**Título provisório:** Framework simplificado de cibersegurança para pequenos parques tecnológicos: um modelo de maturidade híbrido baseado no NIST CSF 2.0 e no C2M2 para pequenas e médias empresas brasileiras

---

## SUMÁRIO (provisório)

1. **INTRODUÇÃO**
   - 1.1 Contextualização e delimitação do pequeno parque
   - 1.2 Problema de pesquisa
   - 1.3 Objetivos
     - 1.3.1 Objetivo geral
     - 1.3.2 Objetivos específicos
   - 1.4 Justificativa e relevância
   - 1.5 Metodologia
   - 1.6 Estrutura do trabalho
2. **FUNDAMENTAÇÃO TEÓRICA**
   - 2.1 Segurança da informação e cibersegurança
   - 2.2 Pequenas e médias empresas e o pequeno parque tecnológico
   - 2.3 Cenário de ameaças às PMEs
   - 2.4 NIST Cybersecurity Framework 2.0
   - 2.5 Cybersecurity Capability Maturity Model (C2M2)
   - 2.6 ABNT NBR ISO/IEC 27001 e 27002 e a LGPD
   - 2.7 Modelos de maturidade em segurança da informação
   - 2.8 Trabalhos correlatos
3. **METODOLOGIA**
   - 3.1 Classificação da pesquisa
   - 3.2 Etapas da pesquisa **[DECIDIR: Design Science Research]**
   - 3.3 Critérios de construção do modelo híbrido
   - 3.4 Plano de avaliação (TG2)
4. **FRAMEWORK PROPOSTO E PROTÓTIPO**
   - 4.1 Arquitetura do modelo híbrido (NIST CSF 2.0 × MIL)
   - 4.2 Matriz de práticas e o patamar MIL 2
   - 4.3 Regra de pontuação e priorização de lacunas
   - 4.4 Protótipo SecureDesk **[DECIDIR: corpo do texto ou apêndice]**
   - 4.5 Segurança e proteção de dados no protótipo
   - 4.6 Verificação
5. **CONSIDERAÇÕES PARCIAIS E PRÓXIMOS PASSOS**
- **REFERÊNCIAS**
- **APÊNDICE A** — Instrumento de diagnóstico (30 questões)
- **APÊNDICE B** — Modelos de políticas
- **APÊNDICE C** — Casos de teste do motor de pontuação

---

# 1 INTRODUÇÃO

## 1.1 Contextualização e delimitação do pequeno parque

A transformação digital consolidou-se como um fenômeno irreversível na dinâmica econômica contemporânea, alterando profundamente a forma como organizações de todos os portes operam, comunicam-se e armazenam suas informações. Nesse contexto, as pequenas e médias empresas (doravante PMEs) passaram a depender de forma crescente de sistemas informatizados, plataformas em nuvem e serviços digitais para a condução de suas atividades cotidianas. Essa dependência materializa-se em um parque de equipamentos de tecnologia da informação — estações de trabalho, servidores, ativos de rede e dispositivos móveis — que concentra os dados, as credenciais e os processos essenciais ao negócio.

No Brasil, os pequenos negócios constituem a maior parte das empresas em atividade e respondem por parcela expressiva da produção e do emprego **[CONFERIR: SEBRAE — percentual de empresas, participação no PIB e ano-base]**. Ao mesmo tempo, levantamentos nacionais sobre o uso de tecnologias nas empresas indicam que a adoção de práticas de gestão de riscos de segurança digital varia conforme o porte, sendo menos frequente entre as empresas menores **[CONFERIR: CETIC.br, TIC Empresas 2025 — indicadores de segurança digital por porte]**.

Diferentemente das grandes corporações, que dispõem de equipes especializadas, orçamentos robustos e estruturas dedicadas à proteção de seus ativos digitais, as PMEs frequentemente operam sob severas restrições de recursos humanos, financeiros e técnicos. Em parques de pequeno porte, a administração dos equipamentos costuma recair sobre um único profissional, sobre um prestador de serviços terceirizado ou sobre o próprio responsável pelo negócio, sem processos formalizados de inventário, atualização e resposta a incidentes. Essa assimetria torna tais empresas alvos frequentes de ataques como sequestro de dados (*ransomware*), fraudes eletrônicas, furto de credenciais e vazamento de informações **[CONFERIR: Verizon, DBIR 2026 — recorte de pequenas e médias empresas]**. As consequências desses incidentes ultrapassam os prejuízos financeiros imediatos, podendo comprometer a reputação, a continuidade operacional e a própria existência da organização.

O ambiente regulatório reforça essa preocupação. A Lei Geral de Proteção de Dados Pessoais (Lei nº 13.709/2018) aplica-se a organizações de qualquer porte e exige a adoção de medidas de segurança aptas a proteger os dados pessoais (BRASIL, 2018). A regulamentação específica para agentes de tratamento de pequeno porte flexibilizou determinadas obrigações, mas não os dispensou do dever de segurança **[CONFERIR: Resolução CD/ANPD nº 2/2022, artigos]**, e a Autoridade Nacional de Proteção de Dados publicou orientações de medidas administrativas e técnicas voltadas a esse público **[CONFERIR: ANPD, 2021 — Guia de Segurança da Informação para Agentes de Tratamento de Pequeno Porte]**.

Diante da heterogeneidade que caracteriza o universo das PMEs, adota-se neste trabalho o parque de equipamentos de tecnologia da informação como unidade de análise, em substituição a critérios exclusivamente econômicos, como faturamento anual ou número de empregados. Entende-se por pequeno parque de equipamentos o conjunto de até 100 dispositivos gerenciados por uma mesma organização, compreendendo: (i) *endpoints*, isto é, estações de trabalho, notebooks e periféricos corporativos; (ii) servidores locais, tais como servidores de arquivos, controladores de domínio e sistemas de armazenamento em rede; (iii) ativos de rede, incluindo roteadores, *switches*, *firewalls* e pontos de acesso sem fio; e (iv) dispositivos móveis corporativos e serviços em nuvem contratados. Essa delimitação justifica-se porque são a dimensão e a composição do parque — e não o porte econômico da empresa — que determinam a superfície de ataque exposta, o esforço técnico exigido para protegê-la e a viabilidade prática de implantação dos controles propostos.

## 1.2 Problema de pesquisa

Grande parte dos referenciais de cibersegurança disponíveis foi concebida tendo em vista organizações de grande porte ou setores de infraestrutura crítica, pressupondo parques com centenas ou milhares de ativos, equipes segregadas por função e monitoramento contínuo — condições ausentes em ambientes de até 100 dispositivos. A extensão dos controles, a linguagem técnica e o custo de implementação afastam as PMEs da adoção de medidas protetivas adequadas.

Diante desse panorama, formula-se o seguinte problema de pesquisa: **quais práticas de segurança básica podem reduzir a vulnerabilidade a ataques cibernéticos em pequenos parques de equipamentos de tecnologia da informação, com até 100 dispositivos gerenciados, mantidos por pequenas e médias empresas brasileiras?**

## 1.3 Objetivos

### 1.3.1 Objetivo geral

Identificar e propor práticas de segurança básicas aplicáveis a pequenos parques de equipamentos de tecnologia da informação mantidos por PMEs brasileiras, por meio de um *framework* simplificado fundamentado nas funções do NIST Cybersecurity Framework 2.0 e graduado pela escala de níveis indicadores de maturidade (MIL 0 a MIL 3) do C2M2, de modo a evidenciar as vulnerabilidades presentes nesse tipo de parque e os passos necessários para mitigá-las.

### 1.3.2 Objetivos específicos

a) conceituar a cibersegurança e seus pilares fundamentais;
b) caracterizar e delimitar o pequeno parque de equipamentos de tecnologia da informação, estabelecendo seu critério de porte e sua composição típica;
c) explicar o contexto de vulnerabilidade enfrentado pelas PMEs brasileiras que operam parques dessa dimensão;
d) investigar as principais brechas de segurança exploradas nesses parques, relacionando-as às categorias de ativos que os compõem;
e) analisar os *frameworks* de cibersegurança existentes, com ênfase no NIST CSF 2.0 e no C2M2, verificando sua aplicabilidade a parques de pequeno porte;
f) construir um modelo de maturidade híbrido que combine as seis funções do NIST CSF 2.0 com os níveis MIL 0 a MIL 3 do C2M2, tendo o MIL 2 como patamar mínimo recomendado;
g) desenvolver um protótipo de ferramenta de autoavaliação que operacionalize o modelo proposto **[DECIDIR: incluir este objetivo no TG1]**.

## 1.4 Justificativa e relevância

A relevância do trabalho decorre de três constatações. A primeira é econômica e social: as PMEs sustentam parcela significativa da atividade produtiva nacional, e a interrupção de suas operações por incidentes de segurança tem efeitos que se estendem a clientes, fornecedores e empregados. A segunda é técnica: os referenciais consagrados não foram dimensionados para o pequeno parque, de modo que a sua aplicação direta é pouco viável para organizações sem equipe dedicada. A terceira é acadêmica: a literatura aponta que a pesquisa sobre cibersegurança em pequenas e médias empresas é escassa e concentra-se nas funções de identificação e proteção, com pouca atenção à detecção, à resposta e à recuperação **[CONFERIR: CHIDUKWANI; ZANDER; KOUTSAKIS, 2022]**.

Existem iniciativas de simplificação — como o guia de início rápido do próprio NIST para pequenas empresas **[CONFERIR: NIST SP 1300, 2024]** — e ferramentas de autoavaliação baseadas no NIST CSF voltadas a esse público **[CONFERIR: BENZ; CHATTERJEE, 2020; BISTARELLI et al., 2025; monografia USP, 2024]**. Este trabalho diferencia-se por articular as funções do NIST CSF 2.0 com a escala cumulativa de maturidade do C2M2, por adotar o parque de até 100 dispositivos como unidade de análise e por propor um patamar-alvo explícito (MIL 2), aproximando a organização dos controles das normas ABNT NBR ISO/IEC 27001 e 27002. **[CONFERIR: a busca dirigida não localizou trabalhos que combinem NIST CSF e C2M2 para PMEs; confirmar antes de afirmar como contribuição.]**

## 1.5 Metodologia

A pesquisa é de natureza aplicada e abordagem qualitativa, classificando-se, quanto aos objetivos, como exploratória e descritiva. **[DECIDIR: enquadrar o conjunto como *Design Science Research*, em que a pesquisa bibliográfica e documental fundamenta a construção de um artefato a ser posteriormente avaliado.]**

O desenvolvimento apoia-se em pesquisa bibliográfica e documental sobre normas e referenciais de segurança da informação: o NIST Cybersecurity Framework 2.0, que organiza os resultados de segurança em seis funções — Governar, Identificar, Proteger, Detectar, Responder e Recuperar (NIST, 2024); o Cybersecurity Capability Maturity Model, que associa a cada prática um nível indicador de maturidade (DOE, 2022); e as normas ABNT NBR ISO/IEC 27001 e 27002 (ABNT, 2022a, 2022b).

A partir desse levantamento, constrói-se um modelo de maturidade híbrido em que as seis funções do NIST CSF 2.0 formam o eixo temático e os níveis MIL do C2M2 formam a escala de progressão. O modelo é operacionalizado por um instrumento de diagnóstico com 30 questões fechadas — cinco por função —, cada uma com quatro alternativas correspondentes aos níveis MIL 0 a MIL 3. O nível de cada função segue a regra cumulativa do C2M2: uma função só atinge determinado nível quando todas as suas práticas o atingem. Respostas abaixo do MIL 2 são tratadas como lacunas e priorizadas segundo o impacto no negócio e o custo de mitigação.

O instrumento foi implementado em um protótipo de aplicação web, denominado SecureDesk, que reúne o diagnóstico, a visualização dos resultados por função, o inventário de ativos limitado a 100 dispositivos, o acompanhamento das ações de remediação e modelos de políticas de segurança. A avaliação do modelo e do protótipo em uma empresa parceira está prevista para a etapa seguinte do trabalho (TG2).

## 1.6 Estrutura do trabalho

Além desta Introdução, o trabalho está organizado em mais quatro capítulos. O Capítulo 2 apresenta a fundamentação teórica: conceitos de cibersegurança, caracterização das PMEs e do pequeno parque, cenário de ameaças, referenciais normativos, modelos de maturidade e trabalhos correlatos. O Capítulo 3 descreve a metodologia e os critérios de construção do modelo. O Capítulo 4 apresenta o *framework* proposto, o instrumento de diagnóstico, a regra de pontuação e o protótipo. O Capítulo 5 traz as considerações parciais, as limitações e os próximos passos.

---

# TÓPICOS DOS DEMAIS CAPÍTULOS

Roteiro do que cada seção deve conter. Responsáveis sugeridos conforme [[Equipe & Atribuições]].

## 2 FUNDAMENTAÇÃO TEÓRICA

**2.1 Segurança da informação e cibersegurança** — Lucas
- Diferença entre segurança da informação e cibersegurança.
- Confidencialidade, integridade e disponibilidade.
- Ativo, ameaça, vulnerabilidade, risco e controle.

**2.2 PMEs e o pequeno parque tecnológico** — Lucas
- Critérios de porte no Brasil (Sebrae, legislação, CETIC.br, ANPD).
- Por que usar o parque, e não o faturamento, como unidade de análise.
- As quatro categorias de ativos e a justificativa do limite de 100 dispositivos.

**2.3 Cenário de ameaças às PMEs** — Rafael
- Engenharia social e *phishing*.
- *Ransomware* e extorsão.
- Credenciais fracas e ausência de autenticação multifator.
- Sistemas desatualizados e falhas de *backup*.
- Quadro relacionando cada ameaça às categorias de ativos.

**2.4 NIST Cybersecurity Framework 2.0** — Bruno
- Histórico e mudanças da versão 2.0 (inclusão da função Governar).
- As seis funções e suas categorias.
- Perfis e níveis de implementação (*tiers*); por que não são um modelo de maturidade.
- O guia de início rápido para pequenas empresas.

**2.5 C2M2** — Gabriel
- Origem, domínios e estrutura.
- Níveis MIL 0 a MIL 3 e o que caracteriza cada um.
- Caráter cumulativo dos níveis.

**2.6 ISO/IEC 27001 e 27002 e a LGPD** — Lucas e Rafael
- Sistema de gestão (27001) e catálogo de controles (27002:2022).
- Dever de segurança na LGPD e regras para agentes de pequeno porte.
- Comunicação de incidentes.

**2.7 Modelos de maturidade em segurança da informação** — Gabriel
- Conceito e finalidade de um modelo de maturidade.
- Panorama dos modelos existentes e críticas quanto à aplicação em PMEs.
- Alternativas de "controles essenciais" (CIS IG1).

**2.8 Trabalhos correlatos** — Bruno e Gabriel
- Quadro comparativo: referencial usado, escala de maturidade, público, ferramenta, forma de validação.
- Síntese: o que este trabalho acrescenta.

## 3 METODOLOGIA

- **3.1 Classificação da pesquisa:** natureza, abordagem, objetivos e procedimentos.
- **3.2 Etapas da pesquisa:** levantamento, definição da unidade de análise, seleção de práticas, articulação do modelo, definição do patamar, construção do protótipo, avaliação (TG2).
- **3.3 Critérios de construção do modelo:** como as 30 práticas foram escolhidas (5 por função) e como cada uma foi graduada em quatro níveis; por que MIL 2.
- **3.4 Plano de avaliação (TG2):** empresa parceira, procedimentos, instrumentos e critérios de sucesso.

## 4 FRAMEWORK PROPOSTO E PROTÓTIPO

- **4.1 Arquitetura do modelo híbrido:** figura da matriz funções × níveis; papel de cada referencial.
- **4.2 Matriz de práticas e o patamar MIL 2:** um quadro por função com as cinco práticas e o que caracteriza o MIL 2 em cada uma; texto completo no Apêndice A.
- **4.3 Regra de pontuação e priorização:** nível por função (regra cumulativa), percentual de progresso, indicadores globais, matriz Impacto × Custo; exemplo do "buraco cumulativo" (quatro práticas em MIL 3 e uma em MIL 0 resultam em MIL 0 com 80% de progresso).
- **4.4 Protótipo SecureDesk:** requisitos, arquitetura em camadas, modelo de dados e telas principais (diagnóstico, radar, inventário, quadro de remediação, políticas).
- **4.5 Segurança e proteção de dados no protótipo:** autenticação, perfis de acesso, separação por empresa, registro de consentimento.
- **4.6 Verificação:** casos de teste determinísticos do motor de pontuação e testes automatizados.

## 5 CONSIDERAÇÕES PARCIAIS E PRÓXIMOS PASSOS

- O que foi entregue no TG1 em relação a cada objetivo específico.
- Limitações: modelo ainda não avaliado em campo; pesos de impacto e custo definidos pelos autores; recorte de 100 dispositivos.
- Plano do TG2: aplicação na empresa parceira, coleta e análise dos resultados, ajustes no modelo.

---

## Referências já citadas neste rascunho (completar no formato ABNT)

- ABNT (2022a, 2022b); DOE (2022); NIST (2024) — já em [[Referências Bibliográficas (ABNT)]].
- BRASIL. Lei nº 13.709, de 14 de agosto de 2018 — **acrescentar**.
- Demais fontes marcadas com [CONFERIR] — ver [[Levantamento de Fontes (nov-2026)]].
