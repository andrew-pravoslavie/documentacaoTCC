---
aliases: [Início, MOC, Home, Dashboard]
tags: [dashboard, tcc, moc]
---

# TCC: Framework de Cibersegurança para Pequenos Parques de TI em PMEs

> [!abstract] Resumo do Projeto
> **Tema:** Segurança Digital: framework de cibersegurança para pequenos parques de equipamentos de tecnologia da informação em pequenas e médias empresas.
> **Instituição:** Faculdade de Tecnologia Zona Leste (Fatec-ZL) — Curso: Análise e Desenvolvimento de Sistemas (ADS).
> **Orientador:** Prof. Wellington Pinto de Oliveira.
> **Grupo:** [[Equipe & Atribuições|Bruno Calvacante de Lira, Gabriel Andrew Borges Gomes, Lucas Oliveira Gusmão Florencio dos Santos, Rafael Melo da Silva]].

---

## Mapa de Conteúdo (MOC)

### 1. Planejamento & Gestão
- [[Cronograma & Entregas TG1]] — Linha do tempo, prazos e entregáveis da Fatec.
- [[Plano de Escrita da Monografia]] — O que escrever em cada capítulo, com fontes, responsáveis e sequência de trabalho.
- [[Levantamento de Fontes (nov-2026)]] — Fontes pesquisadas (normas, dados, artigos e trabalhos correlatos) a fichar.
- [[Dados e Evidências para Citar]] — Números e afirmações já conferidos na fonte, e o que ainda falta localizar.
- [[Trabalhos Correlatos (Quadro Comparativo)]] · [[Modelos de Maturidade e Baselines para PMEs (Comparativo)]] — Estado da arte e posicionamento do nosso modelo.
- [[Design Science Research e Construção de Modelos de Maturidade]] · [[LGPD e Regulação para Agentes de Pequeno Porte]] · [[Normas de Apoio às Práticas do Instrumento]] — Notas temáticas de apoio.
- [[LEIA-ME - Índice das Fontes]] — PDFs das fontes públicas salvos no vault; pré-fichamentos em `02 - Referencial Teórico/Fichamentos`.
- [[Equipe & Atribuições]] — Divisão de papéis e responsabilidades dos 4 integrantes.
- [[Atas de Reuniões/Template - Ata de Reunião|Template de Ata de Reunião]] | [[Atas de Reuniões/2026-09-XX - Alinhamento com Orientador|Reunião de Alinhamento]]

### 2. Escopo & Definições do Pré-Projeto
- [[Problema e Objetivos]] — A questão de pesquisa e os objetivos gerais/específicos.
- [[Delimitação do Pequeno Parque ate 100 ativos]] — Critério de porte, endpoints, servidores, rede e nuvem.
- [[Justificativa & Cenário PMEs]] — Assimetria de recursos, riscos e relevância socioeconômica.
- [[Metodologia de Pesquisa]] — Abordagem qualitativa, pesquisa bibliográfica e documental.

### 3. Referencial Teórico & Normas
- [[NIST CSF 2.0]] — As 6 funções: Governar, Identificar, Proteger, Detectar, Responder e Recuperar.
- [[C2M2 (Maturity Model)]] — Níveis de Maturidade Indicadores (MIL 0 a MIL 3).
- [[ABNT NBR ISO-IEC 27001 e 27002]] — Alinhamento de controles essenciais e boas práticas.
- [[Panorama de Cibersegurança em PMEs Brasileiras]] — Dados estatísticos, cenários de ameaça e impactos.
- [[Fichamentos/Template - Fichamento Bibliográfico|Fichamentos de Artigos e Leituras]]

### 4. Base de Conhecimento (Wiki do Parque de TI)
- [[Pilares da Cibersegurança]] — CID (Confidencialidade, Integridade, Disponibilidade) e pilares complementares.
- **Ativos do Parque:**
  - [[Ativos de TI/Endpoints e Estações de Trabalho|Endpoints & Estações]]
  - [[Ativos de TI/Servidores Locais e Armazenamento|Servidores & Armazenamento]]
  - [[Ativos de TI/Ativos de Rede e Perímetro|Rede & Perímetro (Roteadores, Firewalls, Wi-Fi)]]
  - [[Ativos de TI/Dispositivos Móveis e Serviços em Nuvem|Dispositivos Móveis & Nuvem (M365, Workspace)]]
- **Vulnerabilidades & Vetores de Ataque:**
  - [[Ameaças e Vulnerabilidades/Ransomware e Extorsão|Ransomware & Sequestro de Dados]]
  - [[Ameaças e Vulnerabilidades/Engenharia Social e Phishing|Engenharia Social & Phishing]]
  - [[Ameaças e Vulnerabilidades/Gestão Frágil de Credenciais e Falta de MFA|Credenciais Fracas & Falta de MFA]]
  - [[Ameaças e Vulnerabilidades/Desatualização de Sistemas e Falhas de Backup|Patch Management & Falhas de Backup]]

### 5. O Framework & Modelo Híbrido (Proposta Central)
- [[Arquitetura do Modelo Híbrido (NIST x C2M2)]] — Como as funções do NIST se cruzam com a escala MIL do C2M2.
- [[Patamar Alvo Recomendado (MIL 2)]] — Por que o MIL 2 é a meta pragmática para parques de até 100 ativos.
- **Controles por Função do NIST CSF 2.0:**
  - [[Funções NIST CSF 2.0/01 - Governar (GV) em Pequenos Parques|1. Governar (GV)]]
  - [[Funções NIST CSF 2.0/02 - Identificar (ID) em Pequenos Parques|2. Identificar (ID)]]
  - [[Funções NIST CSF 2.0/03 - Proteger (PR) em Pequenos Parques|3. Proteger (PR)]]
  - [[Funções NIST CSF 2.0/04 - Detectar (DE) em Pequenos Parques|4. Detectar (DE)]]
  - [[Funções NIST CSF 2.0/05 - Responder (RS) em Pequenos Parques|5. Responder (RS)]]
  - [[Funções NIST CSF 2.0/06 - Recuperar (RC) em Pequenos Parques|6. Recuperar (RC)]]

### 6. Redação da Monografia
- [[00 - Estrutura Geral do Trabalho (ABNT)]] — Sumário provisório da monografia.
- [[01 - Introdução (Rascunho Consolidado)]] — Texto atual da introdução estruturado.
- [[02 - Fundamentação Teórica]]
- [[03 - Metodologia]]
- [[04 - Desenvolvimento do Framework]]
- [[05 - Conclusão e Trabalhos Futuros]]

---

## Próximas Ações Imediatas
- [ ] Validar a delimitação do pequeno parque com o orientador Prof. Wellington.
- [ ] Iniciar fichamento sistemático do documento oficial do **NIST CSF 2.0**.
- [ ] Mapear as tabelas de maturidade do **C2M2 v2.1** para seleção das práticas essenciais de MIL 1 e MIL 2.
- [ ] Estruturar a revisão bibliográfica sobre vetores de ataque a PMEs no Brasil.
