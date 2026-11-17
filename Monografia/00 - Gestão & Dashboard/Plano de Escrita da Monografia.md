---
aliases: [Plano de Escrita, Plano da Monografia]
tags: [gestao, redacao, plano]
---

# Plano de Escrita da Monografia (TG1)

> Elaborado em 16/11/2026, a partir do estado do vault, do sistema em `Desenvolvimento/Site` e do [[Levantamento de Fontes (nov-2026)]]. É uma proposta para o grupo discutir com o orientador — as datas e a divisão abaixo são sugestões.

## 1. Onde estamos

| Parte | Situação hoje | O que falta |
|---|---|---|
| Cap. 1 — Introdução | Rascunho consolidado (~9 mil caracteres) | Trocar afirmações sem fonte por dados citáveis; alinhar objetivos e metodologia ao que foi construído |
| Cap. 2 — Fundamentação | Só o esqueleto; notas-base curtas no vault | **Maior volume de trabalho**: fichamentos e redação |
| Cap. 3 — Metodologia | Esqueleto | Reescrever (ver item 2.1) |
| Cap. 4 — Framework | Esqueleto de títulos | O conteúdo **já existe** em `Desenvolvimento/Site/docs` — é converter documentação em texto acadêmico |
| Cap. 5 — Considerações | Esqueleto | Para o TG1: resultados parciais e plano do TG2 |
| Referências | 4 itens | Chegar a ~25–30 (ver levantamento) |
| Sistema (SecureDesk) | Funcionando: diagnóstico, radar, inventário, kanban, políticas, login, perfis | Entra no texto como artefato; validação com empresa fica para o TG2 |

A situação é incomum: **o artefato está mais adiantado que o texto**. Isso é bom — o Cap. 4 pode descrever algo que existe e foi testado —, mas a banca do TG1 avalia o documento.

## 2. Três ajustes a decidir com o orientador antes de escrever

### 2.1 Enquadramento metodológico

A nota [[Metodologia de Pesquisa]] classifica o trabalho como pesquisa **bibliográfica e documental**. Isso descreve o levantamento teórico, mas não a parte principal: o grupo **constrói um artefato** (modelo híbrido + instrumento de 30 questões + sistema) e pretende **avaliá-lo** em uma empresa. O enquadramento que cobre isso é a ***Design Science Research* (DSR)**, com a pesquisa bibliográfica e documental como etapa de fundamentação. Proposta de mapeamento (Peffers et al., 2007):

| Etapa da DSR | No nosso trabalho | Fase |
|---|---|---|
| 1. Identificar o problema | PMEs com pequenos parques sem referencial aplicável | TG1 — Cap. 1 |
| 2. Definir objetivos da solução | Framework simplificado, patamar MIL 2, até 100 ativos | TG1 — Cap. 1 e 3 |
| 3. Projetar e desenvolver | Matriz NIST × MIL, questionário, regra de score, sistema | TG1 — Cap. 4 |
| 4. Demonstrar | Aplicação na empresa parceira | TG2 |
| 5. Avaliar | Estudo de caso, usabilidade (SUS), antes × depois | TG2 |
| 6. Comunicar | Monografia e apresentação | TG1 e TG2 |

### 2.2 O sistema precisa aparecer na estrutura

A [[00 - Estrutura Geral do Trabalho (ABNT)]] prevê "4.2 Instrumento Prático de Autoavaliação", mas não menciona o software. Sugestão: acrescentar **4.3 Protótipo SecureDesk** (requisitos, arquitetura, telas) e, na metodologia, uma seção sobre o plano de avaliação do TG2.

### 2.3 Escopo do TG1 × TG2

Confirmar com o orientador o que a Fatec exige no TG1 (o [[Cronograma & Entregas TG1]] cita "relatório parcial de qualificação" e "versão final do documento textual TG1"). Proposta de corte:

- **TG1:** Cap. 1, 2 e 3 completos; Cap. 4 com o modelo, o instrumento e o protótipo; Cap. 5 como "resultados parciais e próximos passos".
- **TG2:** aplicação na empresa, resultados, discussão e conclusão final.

## 3. Estrutura proposta e o que escrever em cada parte

Tamanhos são estimativas para orientar o esforço; ajustar ao manual da Fatec.

### Cap. 1 — Introdução (≈ 5–6 páginas) — todos, revisão final única

Partir do [[01 - Introdução (Rascunho Consolidado)]].

- **1.1 Contextualização:** peso econômico das PMEs (Sebrae, com ano-base) → exposição a incidentes por porte (**TIC Empresas 2025**) → vetores atuais (**DBIR 2026**) → contexto nacional (LGPD, Resolução ANPD nº 2/2022, E-Ciber 2025).
- **1.2 Problema** e **1.3 Objetivos:** já definidos em [[Problema e Objetivos]]. Acrescentar um objetivo específico sobre o protótipo e sua avaliação, se o orientador concordar com o item 2.1.
- **1.4 Justificativa:** usar o argumento de [[Justificativa & Cenário PMEs]], apoiado em Chidukwani et al. (2022) e no relatório da ENISA (2021); os frameworks existem, mas não na medida do pequeno parque.
- **1.5 Metodologia (resumo) e estrutura do trabalho.**

Regra: **nenhum número sem citação**. Retirar o "mais de 60%" da nota de panorama (está sem fonte).

### Cap. 2 — Fundamentação Teórica (≈ 18–22 páginas)

| Seção | Conteúdo | Fontes principais | Responsável sugerido |
|---|---|---|---|
| 2.1 Segurança da informação e cibersegurança | Conceitos, tríade CID, ativo, ameaça, vulnerabilidade, risco, controle | ISO/IEC 27001/27002; nota [[Pilares da Cibersegurança]] | Lucas |
| 2.2 PMEs e o pequeno parque tecnológico | Definições de porte (Sebrae, ANPD, CETIC), composição do parque, justificativa do limite de 100 dispositivos | [[Delimitação do Pequeno Parque ate 100 ativos]]; TIC Empresas 2025; Res. ANPD nº 2/2022 | Lucas |
| 2.3 Cenário de ameaças às PMEs | Ransomware, phishing, credenciais, falhas de atualização e backup, por categoria de ativo | DBIR 2026; CERT.br; notas de [[Engenharia Social e Phishing]] e demais ameaças | Rafael |
| 2.4 NIST CSF 2.0 | Histórico, as 6 funções, categorias, perfis e *tiers*; guia para pequenas empresas | CSWP 29; SP 1300 (tem versão em português) | Bruno |
| 2.5 C2M2 | Domínios, MIL 0–3, **caráter cumulativo** dos níveis | C2M2 v2.1 | Gabriel |
| 2.6 ISO/IEC 27001 e 27002 e LGPD | Estrutura dos controles de 2022; obrigações de segurança da LGPD; guia da ANPD para pequeno porte | ABNT; ANPD (guia de 2021, Res. nº 2/2022 e nº 15/2024) | Lucas e Rafael |
| 2.7 Modelos de maturidade em segurança | O que é um modelo de maturidade; panorama dos existentes; limitações para PMEs | Brezavšček e Baggia (2025); Büyüközkan e Güler (2025); CIS IG1 | Gabriel |
| 2.8 Trabalhos correlatos | **Tabela comparativa** com Benz e Chatterjee (2020), Bistarelli et al. (2025), monografia da USP (2024), ferramentas da ENISA, SECProject | Seção 4.2 do levantamento | Bruno e Gabriel |

A seção 2.8 é a que mais pesa para a banca: mostra que o grupo conhece o que já existe e deixa explícita a contribuição — combinar as funções do NIST CSF 2.0 com a escala cumulativa do C2M2, com recorte de até 100 ativos, patamar MIL 2 e ferramenta que leva do diagnóstico à remediação.

### Cap. 3 — Metodologia (≈ 5–6 páginas) — Gabriel e Bruno

- **3.1 Classificação da pesquisa** (natureza aplicada, abordagem, objetivos, procedimentos) — Gil.
- **3.2 Design Science Research** e o mapeamento da tabela do item 2.1.
- **3.3 Construção do modelo:** critérios de seleção das 30 práticas (5 por função), como cada prática foi graduada em MIL 0–3 e por que MIL 2 é o alvo ([[Patamar Alvo Recomendado (MIL 2)]]).
- **3.4 Regra de cálculo:** resumo da regra cumulativa e da priorização Impacto × Custo, remetendo ao Cap. 4.
- **3.5 Plano de avaliação (TG2):** estudo de caso na empresa parceira, instrumentos (questionário, SUS), critérios de sucesso — a partir de `docs/PLANO_TESTES.md`.

### Cap. 4 — Framework e Protótipo (≈ 15–20 páginas) — todos, com Bruno consolidando

Quase todo o conteúdo já está escrito em formato técnico; o trabalho é **reescrever em prosa acadêmica**, com figuras e quadros.

| Seção | De onde vem |
|---|---|
| 4.1 Arquitetura do modelo híbrido (NIST × MIL) | [[Arquitetura do Modelo Híbrido (NIST x C2M2)]] e notas das 6 funções |
| 4.2 Matriz de práticas e requisitos para o MIL 2 | `docs/QUESTIONARIO_DIAGNOSTICO.md` — as 30 questões viram um quadro por função; o texto completo vai para um apêndice |
| 4.3 Regra de pontuação e priorização de gaps | `docs/ESPECIFICACAO_SCORE_C2M2.md` — fórmulas e o exemplo do "buraco cumulativo" ([3,3,3,3,0] → MIL 0 com 80%), que é a melhor ilustração do modelo |
| 4.4 Protótipo SecureDesk | `docs/REQUISITOS.md` (requisitos), `docs/DER.md` (modelo de dados implementado), arquitetura em camadas, capturas das telas (diagnóstico, radar, kanban, compliance) |
| 4.5 Segurança e LGPD no protótipo | `docs/MAPEAMENTO_LGPD.md` (já alinhado ao que está implementado) |
| 4.6 Verificação | `docs/PLANO_TESTES.md` e a suíte automatizada: os 8 casos determinísticos do motor de score passam |

Apêndices sugeridos: A — questionário completo; B — modelos de políticas; C — casos de teste do motor de score.

### Cap. 5 — Considerações (≈ 2–3 páginas) — todos

Para o TG1: o que foi entregue, limitações (modelo ainda não validado em campo; pesos de impacto e custo definidos pelo grupo, sem validação por especialistas; recorte de 100 ativos) e cronograma do TG2.

### Elementos pré e pós-textuais — Rafael

Capa, folha de rosto, resumo e *abstract* (escrever por último), listas de siglas/figuras/quadros, sumário, referências e apêndices. Conferir o **manual de TG da Fatec-ZL** e as normas vigentes: ABNT NBR 14724 (trabalhos acadêmicos), 6023 (referências), 10520 (citações — a edição de 2023 mudou o formato das chamadas), 6024, 6027 e 6028.

## 4. Sequência de trabalho

O [[Cronograma & Entregas TG1]] está com as datas "a definir" e o `PLANO_DESENVOLVIMENTO.md` falava em entrega em dezembro. **A data de entrega precisa ser confirmada** — o calendário abaixo assume cerca de 4 semanas a partir de 17/11 e deve ser comprimido ou esticado conforme a data real.

| Semana | Foco | Entregas |
|---|---|---|
| **1** (17–23/11) | Reunião com o orientador (itens 2.1–2.3 e data de entrega). Fichamentos das fontes ⭐, cada um na sua frente (M4 e M5). | Estrutura fechada; ~12 fichamentos; referências no formato ABNT conforme forem lidas |
| **2** (24–30/11) | Redação do Cap. 2 (cada um nas suas seções) e do Cap. 3. Revisão da Introdução com dados citados. | Cap. 1 revisado; Cap. 2 e 3 em primeira versão (M6 e M7) |
| **3** (01–07/12) | Cap. 4 a partir dos `docs/`; figuras e capturas de tela; tabela de trabalhos correlatos. | Cap. 4 em primeira versão (M8); texto completo enviado ao orientador (M9) |
| **4** (08–14/12) | Ajustes do orientador, Cap. 5, resumo/*abstract*, formatação ABNT, revisão cruzada (cada um lê o capítulo de outro), slides. | Versão final e apresentação (M10) |

Rotina sugerida: uma reunião curta por semana com ata; cada seção tem um autor e um revisor; nada entra no texto sem o fichamento da fonte no vault.

## 5. Método de escrita

1. **Fichar antes de escrever.** Para cada fonte: referência ABNT completa, ideia central, trechos citáveis com página, e em qual seção será usada.
2. **Escrever por seção, não por capítulo.** Cada seção começa com um parágrafo dizendo o que será tratado e termina ligando ao próximo assunto.
3. **Citação direta só quando a formulação importa** (definições normativas); no resto, paráfrase com autor e ano.
4. **Figuras e quadros próprios**: radar, matriz NIST × MIL, fluxo do diagnóstico, tabela de correlatos. Indicar "Fonte: os autores (2026)".
5. **Coerência com o sistema**: sempre que o texto afirmar que o protótipo faz algo, conferir no sistema. Os documentos em `Desenvolvimento/Site/docs` foram alinhados ao código em 16/11/2026.
6. **Não prometer validação que ainda não ocorreu**: no TG1, usar "será avaliado" para tudo o que depende do estudo de caso.

## 6. Perguntas para levar ao orientador

- [ ] O enquadramento como *Design Science Research* é aceito, ou mantemos pesquisa bibliográfica + desenvolvimento de protótipo?
- [ ] O que exatamente é entregue no TG1 (qualificação com capítulos completos ou relatório parcial)? Qual a data?
- [ ] O protótipo entra no corpo do TG1 (seção 4.4) ou só como apêndice?
- [ ] A empresa parceira do estudo de caso já está definida e autorizou a participação? Há necessidade de termo de consentimento ou anuência?
- [ ] A proposta dos módulos de Governança e Compliance (pendente de alinhamento no plano de desenvolvimento) está aprovada como parte do escopo?
