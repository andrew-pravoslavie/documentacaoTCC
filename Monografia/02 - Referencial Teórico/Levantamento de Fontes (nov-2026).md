---
aliases: [Levantamento de Fontes, Fontes para a Monografia]
tags: [referencial, fontes, pesquisa]
---

# Levantamento de Fontes — novembro de 2026

> [!WARNING] Como usar esta lista
> Levantamento feito por busca na web em 16/11/2026. **Os itens foram conferidos apenas pelo resumo/registro bibliográfico, não pela leitura integral.** Antes de citar: abrir o documento original, confirmar autor, título, ano e página, e fazer o fichamento ([[Template - Fichamento Bibliográfico]]). Números de relatórios (percentuais, valores) só entram no texto depois de localizados na fonte primária.
> Itens marcados com **(memória)** não vieram da busca: são obras clássicas indicadas de memória e precisam de conferência completa dos dados.

Prioridade: ⭐ = leitura obrigatória para o TG1 · ○ = complementar.

---

## 1. Referenciais normativos (núcleo do framework)

| | Fonte | Para que serve no trabalho | Onde |
|---|---|---|---|
| ⭐ | **NIST. The NIST Cybersecurity Framework (CSF) 2.0.** NIST CSWP 29, fev. 2024. | Base das 6 funções (GV, ID, PR, DE, RS, RC). Já está nas referências. | https://doi.org/10.6028/NIST.CSWP.29 |
| ⭐ | **NIST. CSF 2.0: Small Business Quick-Start Guide.** NIST SP 1300, fev. 2024. Tem **tradução oficial em português**. | Mostra como o próprio NIST simplifica o CSF para pequenas empresas — é o precedente direto do nosso recorte. | https://csrc.nist.gov/pubs/sp/1300/final · PT: https://nvlpubs.nist.gov/nistpubs/SpecialPublications/NIST.SP.1300.por.pdf |
| ⭐ | **U.S. DOE. Cybersecurity Capability Maturity Model (C2M2), Version 2.1.** jun. 2022. | Régua MIL 0–3 e a regra cumulativa. Segue sendo a versão vigente (não há versão mais nova). Já está nas referências. | https://www.energy.gov/sites/default/files/2022-06/C2M2%20Version%202.1%20June%202022.pdf |
| ⭐ | **ABNT NBR ISO/IEC 27001:2022 e 27002:2022.** | Controles de referência para o patamar MIL 2. Já estão nas referências. | Catálogo ABNT (acesso pela biblioteca da Fatec) |
| ○ | **NIST. Small Business Cybersecurity: Non-Employer Firms.** NIST CSWP 50, versão final de 02/11/2026. Sucede o antigo NISTIR 7621 (*Small Business Information Security: The Fundamentals*). | Publicação mais recente do NIST para o menor porte de empresa; boa para mostrar atualidade. Citar como CSWP 50, não como "IR 7621 Rev. 2" (rascunho superado). | https://csrc.nist.gov/pubs/cswp/50/small-business-cybersecurity-non-employer-firms/final |
| ○ | **NIST. Quick-Start Guides do CSF 2.0** — SP 1308 (riscos corporativos e força de trabalho, final em mar. 2026) e SP 1347 (referências informativas, final em ago. 2026). | Mostram que o CSF 2.0 segue em evolução; SP 1347 ajuda na seção de mapeamento NIST × ISO. | https://www.nist.gov/cyberframework/quick-start-guides |
| ○ | **CIS. CIS Critical Security Controls v8.1 — Implementation Group 1 (IG1).** | "Higiene cibernética essencial": referência concorrente para justificar *quais* controles são básicos para PMEs. | https://www.cisecurity.org/controls/implementation-groups/ig1 |

## 2. Contexto legal e regulatório brasileiro

| | Fonte | Para que serve | Onde |
|---|---|---|---|
| ⭐ | **BRASIL. Lei nº 13.709/2018 (LGPD).** | Base legal; arts. 6º, 7º, 46, 48 e 50. | planalto.gov.br |
| ⭐ | **ANPD. Guia Orientativo sobre Segurança da Informação para Agentes de Tratamento de Pequeno Porte** + *checklist* de medidas. Publicado em 04/10/2021. | Documento oficial brasileiro mais próximo do nosso tema: medidas administrativas e técnicas mínimas para pequenos. Ótimo para cruzar com o questionário das 30 questões. | gov.br/anpd (buscar "guia segurança da informação pequeno porte"; arquivos `guia-vf.pdf` e `checklist-vf.pdf`) |
| ⭐ | **ANPD. Resolução CD/ANPD nº 2, de 27/01/2022** (regulamento para agentes de tratamento de pequeno porte; DOU de 28/01/2022). | Define "pequeno porte" para a LGPD e as flexibilizações (encarregado, prazos em dobro). Já citada na nota [[Panorama de Cibersegurança em PMEs Brasileiras]]. | gov.br/anpd |
| ○ | **ANPD. Resolução CD/ANPD nº 15, de 24/04/2024** (Regulamento de Comunicação de Incidente de Segurança; DOU de 26/04/2024). | Prazo de 3 dias úteis para comunicar incidente (em dobro para pequeno porte). Sustenta as práticas da função Responder (RS). | gov.br/anpd |
| ○ | **BRASIL. Decreto nº 12.573, de 04/08/2025** — Estratégia Nacional de Cibersegurança (E-Ciber), que revogou o Decreto nº 10.222/2020; e **Decreto nº 11.856/2023** (Política Nacional de Cibersegurança). | Contexto nacional atual na introdução/justificativa. | https://www2.camara.leg.br/legin/fed/decret/2025/decreto-12573-4-agosto-2025-797813-norma-pe.html |

## 3. Dados e panorama (justificativa e Cap. 2)

| | Fonte | Para que serve | Onde |
|---|---|---|---|
| ⭐ | **CETIC.br / NIC.br. TIC Empresas 2025** (publicada em ago. 2026). Tem módulo de gestão de riscos de segurança digital, com tabelas por porte (pequenas = 10 a 49 pessoas ocupadas). | **Melhor fonte estatística nacional**: práticas e incidentes de segurança por porte de empresa. Substitui as afirmações genéricas sem fonte. | https://cetic.br (publicações → TIC Empresas 2025; ver também as tabelas de indicadores) |
| ⭐ | **Verizon. 2026 Data Breach Investigations Report (DBIR)**, com recorte para pequenas e médias empresas. | Vetores de ataque (ransomware, credenciais, exploração de vulnerabilidades, fator humano). A imprensa cita números divergentes — **usar só os do relatório original**. | https://www.verizon.com/business/resources/reports/dbir/ |
| ⭐ | **SEBRAE.** Dados de pequenos negócios (participação no total de empresas, PIB e empregos); estudo Sebrae/FGV *Participação das Micro e Pequenas Empresas na Economia Brasileira*. | Dimensão econômica das PMEs. Atenção: o dado de PIB (~26,5%) usa base de 2017 — informar o ano-base. | https://datasebrae.com.br |
| ○ | **ENISA. Cybersecurity for SMEs — Challenges and Recommendations.** jun. 2021. | Desafios de PMEs (baixa conscientização, orçamento, proteção de informação crítica); comparação internacional. | https://www.enisa.europa.eu/publications/enisa-report-cybersecurity-for-smes |
| ○ | **CERT.br.** Estatísticas de incidentes notificados e Cartilha de Segurança para Internet (fascículos). | Dados nacionais de incidentes e material de conscientização em português. | https://stats.cert.br · https://cartilha.cert.br/fasciculos/ |

> [!NOTE] Afirmação a corrigir
> A nota [[Panorama de Cibersegurança em PMEs Brasileiras]] diz que "mais de 60% dos ataques direcionados a pequenas empresas resultam em indisponibilidade temporária ou perdas financeiras graves", atribuindo a "Kaspersky, Sofist, Fortinet, Cert.br" sem documento específico. Sem a fonte exata, **não usar esse número**; trocar por dados da TIC Empresas 2025 e do DBIR 2026.

## 4. Literatura acadêmica

### 4.1 Revisões e panoramas sobre cibersegurança em PMEs

| | Fonte | Para que serve |
|---|---|---|
| ⭐ | **CHIDUKWANI, A.; ZANDER, S.; KOUTSAKIS, P.** A Survey on the Cyber Security of Small-to-Medium Businesses: Challenges, Research Focus and Recommendations. *IEEE Access*, v. 10, p. 85701–85719, 2022. DOI 10.1109/ACCESS.2022.3197899. Acesso aberto. | Revisão organizada **pelas funções do NIST CSF**. Conclui que a pesquisa se concentra em Identificar e Proteger e quase ignora Detectar, Responder e Recuperar — argumento forte para o nosso modelo cobrir as 6 funções. |
| ⭐ | **BREZAVŠČEK, A.; BAGGIA, A.** Recent Trends in Information and Cyber Security Maturity Assessment: A Systematic Literature Review. *Systems* (MDPI), v. 13, n. 1, art. 52, 2025. Acesso aberto. | Revisão sistemática (PRISMA, 2012–2024) de modelos de avaliação de maturidade. Fundamenta a seção sobre modelos de maturidade. |
| ○ | **LILL et al.** A Comprehensive Review of Information Security Research regarding SMEs and Future Directions. *Journal of Cyber Security and Mobility*, dez. 2025. | Revisão multivocal recente (112 publicações + literatura cinzenta) sobre segurança em PMEs. Conferir autores e volume. |
| ○ | **BÜYÜKÖZKAN, G.; GÜLER, M.** Revisão sistemática e bibliométrica de modelos de maturidade em cibersegurança. *Technological Forecasting and Social Change*, v. 213, 2025. | Visão geral dos modelos de maturidade (não específica de PMEs). Conferir o título exato. |

### 4.2 Trabalhos correlatos (ferramentas de autoavaliação para PMEs)

Estes são os trabalhos mais parecidos com o nosso. A seção de **trabalhos correlatos** deve compará-los com o SecureDesk em uma tabela (referencial usado, escala de maturidade, público, ferramenta, validação).

| | Fonte | O que fazem | Diferença para o nosso |
|---|---|---|---|
| ⭐ | **BENZ, M.; CHATTERJEE, D.** Calculated risk? A cybersecurity evaluation tool for SMEs. *Business Horizons*, v. 63, n. 4, p. 531–540, 2020. DOI 10.1016/j.bushor.2020.03.010. | Questionário online de 35 questões para PMEs se autoavaliarem nas 5 funções do NIST CSF 1.1. | Usam CSF 1.1 (sem Governar) e não têm escala de maturidade cumulativa. |
| ⭐ | **BISTARELLI, S.; GEOLI, S.; LUCHINI, C.; MERCANTI, I.** Analysis and Study of a Cybersecurity Maturity Assessment System for SMEs. In: *ITASEC & SERICS 2025*. CEUR Workshop Proceedings, v. 3962, 2025. | Sistema de avaliação de maturidade para PMEs com base no NIST CSF 2.0 e no framework nacional italiano, com ferramenta web. | Contexto italiano; perfis atual/alvo em vez de MIL do C2M2. https://ceur-ws.org/Vol-3962/paper27.pdf |
| ⭐ | **USP — Escola Politécnica (PCS3860), 2024.** Monografia: *Desenvolvimento de um Guia de Maturidade em Cibersegurança para PMEs com Soluções Open Source*. | Guia + ferramenta web de avaliação baseada no NIST CSF 2.0 para PMEs brasileiras, com plano de ação. | **Trabalho brasileiro mais próximo** (autor: Rafael Yuji Yokowo). Ler com atenção para deixar claro o que o nosso acrescenta (C2M2/MIL cumulativo, trava de 100 ativos, kanban de remediação, políticas). Ver pré-fichamento. https://pcs.usp.br/pcspf/wp-content/uploads/sites/8/2024/12/Monografia_PCS3860_COOP_2024_Grupo_C23.pdf |
| ○ | **ENISA. SME Cyber Resilience Maturity Assessment Model.** jul. 2026 (e a ferramenta de autoavaliação para PMEs de 2023). | Modelo e planilha de autoavaliação de maturidade para PMEs europeias. | Voltado à adequação ao Cyber Resilience Act; útil como comparação de formato. |
| ○ | **Revista de Gestão e Projetos (Uninove).** Um framework para planejamento e gerenciamento de projetos de cibersegurança em pequenas e médias empresas (SECProject). | Framework brasileiro para planejar segurança econômica em PMEs. | Foco em gestão de projetos, não em diagnóstico de maturidade. https://periodicos.uninove.br/gep/article/view/23083 |

### 4.3 Metodologia (como justificar a construção do artefato)

| | Fonte | Para que serve |
|---|---|---|
| ⭐ | **(memória)** HEVNER, A. R. et al. Design Science in Information Systems Research. *MIS Quarterly*, v. 28, n. 1, 2004. | Fundamento da *Design Science Research* (DSR): pesquisa que constrói e avalia um artefato. |
| ⭐ | **(memória)** PEFFERS, K. et al. A Design Science Research Methodology for Information Systems Research. *Journal of Management Information Systems*, v. 24, n. 3, 2007. | As 6 etapas da DSR (problema, objetivos, projeto, demonstração, avaliação, comunicação) — encaixam TG1 e TG2. |
| ○ | **(memória)** DRESCH, A.; LACERDA, D. P.; ANTUNES JR., J. A. V. *Design Science Research: método de pesquisa para avanço da ciência e tecnologia.* Porto Alegre: Bookman, 2015. | Referência em português para DSR. |
| ○ | **(memória)** BECKER, J.; KNACKSTEDT, R.; PÖPPELBUSS, J. Developing Maturity Models for IT Management. *Business & Information Systems Engineering*, 2009. | Procedimento para **construir** modelos de maturidade — justifica as etapas de criação da matriz híbrida. |
| ○ | **(memória)** GIL, A. C. *Como elaborar projetos de pesquisa.* São Paulo: Atlas. | Classificação da pesquisa (natureza, abordagem, objetivos, procedimentos). |
| ○ | **(memória)** BROOKE, J. SUS: a "quick and dirty" usability scale. 1996. | Só no TG2: o `Desenvolvimento/Site/docs/PLANO_TESTES.md` prevê medir usabilidade com SUS. |

---

## 4.4 Segunda rodada de pesquisa (17/11/2026)

Nesta rodada os documentos públicos foram **baixados e conferidos** (índice em [[LEIA-ME - Índice das Fontes]]), o que gerou dez pré-fichamentos e seis notas temáticas:

| Nota | Serve a qual seção |
|---|---|
| [[Modelos de Maturidade e Baselines para PMEs (Comparativo)]] | 2.7 |
| [[Trabalhos Correlatos (Quadro Comparativo)]] | 2.8 |
| [[Design Science Research e Construção de Modelos de Maturidade]] | Cap. 3 |
| [[LGPD e Regulação para Agentes de Pequeno Porte]] | 2.2 e 2.6 |
| [[Dados e Evidências para Citar]] | Cap. 1 e 2.3 |
| [[Normas de Apoio às Práticas do Instrumento]] | 4.2 e Apêndice A |

**Correções a esta lista feitas pela conferência:**
- A monografia da USP é de **Rafael Yuji Yokowo** (2024), Trabalho de Formatura da Escola Politécnica, em inglês, 83 p.
- A revisão sistemática mais atual sobre PMEs é **Rombaldo Junior, Becker e Johnson (2026)**, *Journal of Cybersecurity* — acrescentada como leitura obrigatória ⭐.
- Antecedentes brasileiros localizados: **Silva Neto, Alencar e Queiroz (2015)**, SBSI ⭐; **Netto e Silveira (2007)**, JISTEM (não conferido).
- A **TIC Empresas 2025 não cobre microempresas** (1 a 9 pessoas ocupadas) e o texto do livro quase não detalha segurança por porte; os indicadores do módulo D precisam ser baixados no portal.
- Novas fontes normativas úteis: NIST SP 800-61r3 (resposta a incidentes), NIST SP 800-63B-4 (senhas), Cyber Essentials v3.3, PPSI 2.0 (SGD/MGI), Essential Eight (Austrália), CMMC 2.0.

## 5. Lacunas que ainda precisam de busca

- Artigos em **português** (SBSeg, SBSI, periódicos nacionais) sobre maturidade de segurança em PMEs brasileiras — a busca achou pouco; tentar Google Acadêmico, BDTD e SciELO com "maturidade", "segurança da informação", "micro e pequenas empresas".
- Estudos que **combinem NIST CSF e C2M2** — não encontrei nenhum; se a busca dirigida confirmar a ausência, isso vira parte da contribuição do trabalho (dizer isso com cuidado: "não foram localizados").
- Fonte para a delimitação de **"até 100 dispositivos"** ([[Delimitação do Pequeno Parque ate 100 ativos]]): verificar se a TIC Empresas ou outro levantamento dá o tamanho típico do parque por porte.

## Links da pesquisa

- https://csrc.nist.gov/pubs/sp/1300/final
- https://csrc.nist.gov/pubs/cswp/50/small-business-cybersecurity-non-employer-firms/final
- https://csrc.nist.gov/News/2026/two-new-csf-2-0-quick-start-guides
- https://www.energy.gov/ceser/cybersecurity-capability-maturity-model-c2m2-program
- https://www.cisecurity.org/controls/implementation-groups/ig1
- https://www.mayerbrown.com/pt/insights/publications/2021/10/anpd-publishes-information-security-guide-for-small-data-processing-agents
- https://www.gov.br/palmares/pt-br/midias/arquivos-menu-acesso-a-informacao/legislacao/resolucao-cd-anpd-n2-2022.pdf
- https://www.mattosfilho.com.br/unico/regulamento-incidente-seguranca/
- https://www.mattosfilho.com.br/unico/ciberseguranca-estrategia-decreto/
- https://cetic.br/media/docs/publicacoes/2/pt-br/20260831091311/TIC_EMPRESAS_2025_PT_LIVRO.pdf
- https://www.verizon.com/business/resources/reports/dbir/
- https://www.enisa.europa.eu/publications/enisa-report-cybersecurity-for-smes
- https://dblp.uni-trier.de/rec/journals/access/ChidukwaniZK22.html
- https://www.mdpi.com/2079-8954/13/1/52/html
- https://journals.riverpublishers.com/index.php/JCSANDM/article/view/27701
- https://ideas.repec.org/a/eee/bushor/v63y2020i4p531-540.html
- https://ideas.repec.org/a/eee/tefoso/v213y2025ics0040162525000277.html
- https://ceur-ws.org/Vol-3962/paper27.pdf
