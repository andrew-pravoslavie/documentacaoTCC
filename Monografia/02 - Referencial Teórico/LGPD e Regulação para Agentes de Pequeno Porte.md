---
aliases: [LGPD Pequeno Porte, Regulação ANPD]
tags: [referencial, lgpd, anpd, regulacao]
---

# LGPD e Regulação para Agentes de Tratamento de Pequeno Porte

> Base para a seção **2.6** e para a justificativa. Atualizado em 17/11/2026. ✅ conferido no documento original (PDF em `99 - Anexos & Templates/Documentos/Fontes/`) · 🔎 visto só em fonte secundária — abrir o texto oficial antes de citar.

## 1. Linha do tempo

| Ano | Norma ou documento | Ponto central para o trabalho | Verif. |
|---|---|---|---|
| 2018 | **Lei nº 13.709 (LGPD)** | Dever de adotar medidas de segurança técnicas e administrativas (art. 46); comunicação de incidentes (art. 48); boas práticas e governança (art. 50); competência da ANPD para editar regras simplificadas para pequenas empresas (art. 55-J, XVIII) | ✅ arts. 46 a 49 e 55-J, citados no guia da ANPD; art. 50 a conferir na lei |
| 2021 | **Guia Orientativo da ANPD** sobre segurança para agentes de pequeno porte, v. 1.0 | Medidas administrativas e técnicas sugeridas; lista de verificação anexa | ✅ |
| 2022 | **Resolução CD/ANPD nº 2** | Regulamento de aplicação da LGPD para agentes de pequeno porte | ✅ |
| 2023 | **Decreto nº 11.856** — Política Nacional de Cibersegurança | Contexto de política pública | 🔎 |
| 2024 | **Resolução CD/ANPD nº 15** — Regulamento de Comunicação de Incidente de Segurança | Prazo de 3 dias úteis para comunicar incidente à ANPD e aos titulares | 🔎 |
| 2025 | **Decreto nº 12.573** — Estratégia Nacional de Cibersegurança (E-Ciber) | Substitui a estratégia de 2020 (Decreto nº 10.222) | 🔎 |

## 2. Resolução CD/ANPD nº 2/2022 — o que diz (✅)

- **Art. 3º (Anexo I):** não se beneficiam do tratamento diferenciado os agentes que realizem tratamento de alto risco ou que tenham receita bruta acima do limite do art. 3º, II, da Lei Complementar nº 123/2006.
- **Art. 11:** agentes de pequeno porte **não são obrigados a indicar encarregado**, mas devem manter um canal de comunicação com o titular.
- **Art. 12:** devem adotar **medidas administrativas e técnicas essenciais e necessárias**, com base em requisitos mínimos de segurança, considerando o nível de risco e **a realidade do agente**.
- **Art. 13:** **podem estabelecer política simplificada de segurança da informação**, com requisitos essenciais para proteger os dados pessoais.
- **Art. 14:** **prazo em dobro** para atender titulares e para comunicar incidentes de segurança.

**Leitura para o trabalho:** a flexibilização é de forma e prazo, não do dever de segurança. O art. 12 fala em medidas "essenciais e necessárias" proporcionais à realidade do agente, e o art. 13 em "política simplificada" — a mesma lógica de um *framework* simplificado e de modelos de políticas enxutos.

## 3. Guia da ANPD (2021) × nosso instrumento

Ver o pré-fichamento do guia. As medidas sugeridas correspondem, em grande parte, a práticas das funções **Governar** e **Proteger**:

| Medida do guia (seção) | Práticas do nosso questionário a comparar |
|---|---|
| Política de segurança da informação (3.1.1) | GV-01 |
| Conscientização e treinamento (3.1.2) | GV-04 |
| Gerenciamento de contratos (3.1.3) | GV-03 |
| Controle de acesso e autenticação multifator (3.2.1) | PR-01, PR-02 |
| Segurança dos dados armazenados, cópias de segurança (3.2.2) | ID-04, RC-01 |
| Segurança das comunicações (3.2.3) | PR-05 |
| Gerenciamento de vulnerabilidades, atualizações e antivírus (3.2.4) | PR-03, PR-04, ID-05 |
| Dispositivos móveis (3.3) e serviços em nuvem (3.4) | ID-03 e categoria de ativos "móveis e nuvem" |

*A correspondência acima é uma proposta inicial a conferir item a item na leitura do guia.* O guia trata pouco de **detecção, resposta e recuperação** — funções que o nosso modelo cobre com 15 das 30 práticas.

## 4. Comunicação de incidentes (🔎)

Segundo comentários jurídicos consultados, a Resolução CD/ANPD nº 15/2024 fixa **3 dias úteis** para comunicar à ANPD e aos titulares, contados do conhecimento de que dados pessoais foram afetados; para agentes de pequeno porte o prazo é em dobro (art. 14 da Resolução nº 2/2022 ✅). **Conferir no texto oficial publicado no Diário Oficial da União de 26/04/2024.** Sustenta as práticas da função Responder (RS-03) e o modelo de Plano de Resposta a Incidentes.

## 5. Critérios de porte de empresa no Brasil (seção 2.2)

| Fonte | Critério | Verif. |
|---|---|---|
| Lei Complementar nº 123/2006, art. 3º | Receita bruta anual: microempresa até R$ 360 mil; empresa de pequeno porte acima disso e até R$ 4,8 milhões | 🔎 (texto do inciso II visto em comentário jurídico — conferir no Planalto) |
| ANPD, Resolução nº 2/2022 | Remete ao limite de receita da LC 123/2006; exclui quem faz tratamento de alto risco | ✅ |
| Cetic.br, TIC Empresas 2025 | Pessoas ocupadas: pequenas 10–49; médias 50–249; grandes 250 ou mais; micro (1–9) fora da pesquisa | ✅ |
| Sebrae / IBGE | Número de empregados por setor (comércio e serviços × indústria) | Indicado de memória — localizar a publicação do Sebrae que define as faixas |

Nenhum desses critérios mede o **tamanho do parque tecnológico**, o que sustenta a opção do trabalho por delimitar o objeto pelo número de dispositivos ([[Delimitação do Pequeno Parque ate 100 ativos]]).

## Referências (formato ABNT, a conferir)

- AUTORIDADE NACIONAL DE PROTEÇÃO DE DADOS. **Resolução CD/ANPD nº 2, de 27 de janeiro de 2022**. Aprova o Regulamento de aplicação da Lei nº 13.709, de 14 de agosto de 2018, Lei Geral de Proteção de Dados Pessoais (LGPD), para agentes de tratamento de pequeno porte. Diário Oficial da União: seção 1, Brasília, DF, n. 20, 28 jan. 2022.
- AUTORIDADE NACIONAL DE PROTEÇÃO DE DADOS. **Resolução CD/ANPD nº 15, de 24 de abril de 2024**. Aprova o Regulamento de Comunicação de Incidente de Segurança. Diário Oficial da União: seção 1, Brasília, DF, 26 abr. 2024.
- BRASIL. **Lei nº 13.709, de 14 de agosto de 2018**. Lei Geral de Proteção de Dados Pessoais (LGPD). Brasília, DF: Presidência da República, 2018.
- BRASIL. **Lei Complementar nº 123, de 14 de dezembro de 2006**. Institui o Estatuto Nacional da Microempresa e da Empresa de Pequeno Porte. Brasília, DF: Presidência da República, 2006.
- BRASIL. **Decreto nº 12.573, de 4 de agosto de 2025**. Institui a Estratégia Nacional de Cibersegurança. Brasília, DF: Presidência da República, 2025.

## Notas relacionadas
- [[Panorama de Cibersegurança em PMEs Brasileiras]] · [[ABNT NBR ISO-IEC 27001 e 27002]] · [[Levantamento de Fontes (nov-2026)]]
