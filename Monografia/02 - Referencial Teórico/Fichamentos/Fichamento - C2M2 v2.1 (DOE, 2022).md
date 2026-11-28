---
aliases: [Fichamento C2M2]
tags: [fichamento, literatura, c2m2, maturidade]
---

# Fichamento: Cybersecurity Capability Maturity Model (C2M2), Version 2.1

> [!WARNING] Pré-fichamento
> Preparado em 17/11/2026 a partir do PDF salvo em `99 - Anexos & Templates/Documentos/Fontes/`. As citações foram copiadas do documento, mas **o responsável pela frente ainda precisa ler a obra, conferir o número de página impresso e completar a análise** antes de usar no texto.

## Metadados
- **Autores:** U.S. Department of Energy (DOE), Office of Cybersecurity, Energy Security, and Emergency Response
- **Ano:** 2022 (junho)
- **Tipo:** Relatório Técnico / Modelo de maturidade
- **Referência ABNT:** UNITED STATES. Department of Energy. **Cybersecurity Capability Maturity Model (C2M2)**: version 2.1. Washington, DC: DOE, 2022. Disponível em: https://www.energy.gov/ceser/cybersecurity-capability-maturity-model-c2m2. Acesso em: 17 nov. 2026.
- **Link/Acesso:** PDF local `DOE_C2M2_v2.1.pdf` · https://www.energy.gov/sites/default/files/2022-06/C2M2%20Version%202.1%20June%202022.pdf
- **Responsável sugerido:** Gabriel

---

## Objetivo da Obra
- Oferecer um modelo para avaliar e melhorar capacidades de cibersegurança em ativos de TI e de tecnologia operacional, aplicável por autoavaliação.

## Metodologia Adotada
- Modelo organizado em **10 domínios** (seção 4), cada um com objetivos e práticas distribuídas por níveis de maturidade (MIL). Desenvolvido pelo DOE com grupo de trabalho de especialistas do setor e consulta pública.

## Principais Conceitos & Contribuições
- **Quatro níveis (MIL0 a MIL3)**, aplicados **independentemente a cada domínio**: a organização pode estar em níveis diferentes em domínios diferentes.
- **Níveis cumulativos dentro do domínio**: para obter um MIL é preciso realizar todas as práticas daquele nível e dos anteriores. É a regra que o motor de score do SecureDesk reproduz por função.
- **"Realizada"** = resposta *Fully Implemented* ou *Largely Implemented* na ferramenta de autoavaliação.
- **Dupla progressão**: de *abordagem* (práticas mais completas) e de *gestão* (institucionalização).
- **MIL-alvo por domínio** é recomendado como estratégia de melhoria; o nível máximo em tudo pode não ser o ideal.
- Características por nível (Tabela 4):
  - MIL0 — práticas não são realizadas;
  - MIL1 — práticas iniciais realizadas, possivelmente de forma *ad hoc*;
  - MIL2 — práticas **documentadas** e com **recursos adequados**; mais completas que no MIL1;
  - MIL3 — atividades guiadas por **políticas**; responsabilidade e autoridade **atribuídas**; pessoal com **competência** adequada; **eficácia avaliada e acompanhada**.

## Citações Relevantes (com número de página)
> "The model defines four maturity indicator levels (MILs), MIL0 through MIL3, which apply independently to each domain in the model." (p. 24)

> "The MILs—MIL0 through MIL3—are cumulative within each domain. To earn a MIL in a given domain, an organization must perform all practices in that level and in the preceding level." (p. 24)

> "Striving to achieve the highest MIL in all domains may not be optimal. Companies should evaluate the costs of achieving a specific MIL versus its potential benefits. However, the model was designed so that all companies, regardless of size, should be able to achieve MIL1 across all domains." (p. 24)

> "In the context of the model, ad hoc (that is, formed or used for a special purpose without policy or a plan for repetition) refers to performing a practice in a manner that depends largely on the initiative and experience of an individual or team, without much organizational guidance" (p. 25)

## Como este texto contribui para o nosso TCC?
- Fundamenta a **escala MIL 0–3** e a **regra cumulativa** do modelo híbrido (Cap. 2.5 e Cap. 4.3).
- Dá respaldo à ideia de **nível-alvo**: o próprio C2M2 recomenda definir um MIL-alvo e pesar custo e benefício. A escolha do **MIL 2** como alvo para PMEs, porém, é **decisão dos autores** — o C2M2 só afirma que qualquer empresa deveria conseguir o MIL1. Isso precisa estar dito assim no texto.
- **Três adaptações do nosso modelo que devem ser declaradas na metodologia:**
  1. No C2M2 os níveis se aplicam a **domínios** do próprio modelo; nós os aplicamos às **6 funções do NIST CSF 2.0**.
  2. No C2M2 cada nível tem **práticas diferentes**; no nosso instrumento cada uma das 30 práticas tem **quatro alternativas graduadas** (MIL 0 a 3) e o nível da função é o menor nível entre as suas práticas.
  3. As descrições dos níveis na nota [[C2M2 (Maturity Model)]] e em [[Patamar Alvo Recomendado (MIL 2)]] ("padronizado", "métricas estatísticas", "automação") vão além do texto do C2M2; alinhar à Tabela 4 ou indicar que é interpretação dos autores.
