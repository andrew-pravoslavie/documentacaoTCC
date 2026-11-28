---
aliases: [Fichamento Yokowo 2024, Monografia USP]
tags: [fichamento, literatura, trabalho-correlato, pme]
---

# Fichamento: Building a Cybersecurity Maturity Guide For Small and Medium-sized Enterprises (SME) With Open Source Solutions

> [!WARNING] Pré-fichamento
> Preparado em 17/11/2026 a partir do PDF salvo em `99 - Anexos & Templates/Documentos/Fontes/`. As citações foram copiadas do documento, mas **o responsável pela frente ainda precisa ler a obra, conferir o número de página impresso e completar a análise** antes de usar no texto.

## Metadados
- **Autores:** Rafael Yuji Yokowo (orientação: Profa. Dra. Tereza Cristina Melo de Brito Carvalho; coorientação: Camille Toussaint)
- **Ano:** 2024
- **Tipo:** Trabalho de Formatura (Engenharia de Computação), Escola Politécnica da USP, 83 p., em inglês
- **Referência ABNT:** YOKOWO, Rafael Yuji. **Building a cybersecurity maturity guide for small and medium-sized enterprises (SME) with open source solutions**. 2024. 83 p. Trabalho de Formatura (Graduação em Engenharia de Computação) — Escola Politécnica, Universidade de São Paulo, São Paulo, 2024.
- **Link/Acesso:** PDF local `Yokowo_2024_USP_Guia_Maturidade_PMEs.pdf` · https://pcs.usp.br/pcspf/wp-content/uploads/sites/8/2024/12/Monografia_PCS3860_COOP_2024_Grupo_C23.pdf
- **Responsável sugerido:** Bruno e Gabriel (trabalho correlato mais próximo)

---

## Objetivo da Obra
- Propor uma ferramenta para avaliar a maturidade em cibersegurança de PMEs e sugerir um plano de ação com ferramentas e conhecimento de código aberto.

## Metodologia Adotada
- Revisão de literatura; levantamento de fontes e ferramentas *open source* organizadas pelas funções do NIST CSF; especificação de requisitos; desenvolvimento de uma aplicação web (*CyberEval*) com questionário, resultados e recomendações.

## Principais Conceitos & Contribuições
- Avaliação com **versão adaptada do NIST CSF 2.0** (as 6 funções).
- A maturidade é associada a **estágios de desenvolvimento da empresa** — *Early Stages* (higiene básica), *Organization Establishment*, *Organization Growth* (segurança avançada e conformidade) —, com as práticas esperadas em cada função para cada estágio. O nível é derivado de uma **pontuação calculada** (Tabela 9).
- Recomenda ferramentas *open source* por função e estima custos anuais das soluções (Tabela 10).
- Aplicação web com AWS Amplify, Material UI e TypeScript.

## Citações Relevantes (com número de página)
> "This work aims to propose a tool to evaluate and better understand the cybersecurity maturity for small to medium-sized enterprises (SMEs) and propose an action plan using open source tools and knowledge." (resumo)

> "To assess the current level, we're going to use an adapted version of the NIST Cybersecurity Framework 2.0 to gather information about the organization." (p. 45)

## Como este texto contribui para o nosso TCC?
- É o **trabalho brasileiro mais parecido** com o nosso; precisa estar na seção de trabalhos correlatos (Cap. 2.8) com comparação honesta.
- **Semelhanças:** PMEs como público; NIST CSF 2.0 com as 6 funções; questionário em aplicação web; nível atual × nível alvo; recomendações de próximos passos.
- **Diferenças a destacar (conferir na leitura completa):**

| Aspecto | Yokowo (2024) | SecureDesk |
|---|---|---|
| Escala de maturidade | Estágios de desenvolvimento da empresa, por pontuação | MIL 0–3 do C2M2, com **regra cumulativa** por função |
| Unidade de análise | Empresa (estágio de crescimento) | Parque de até 100 dispositivos |
| Alvo | Estágio compatível com o momento da empresa | MIL 2 explícito, aproximando das ISO/IEC 27001/27002 |
| Depois do diagnóstico | Recomendação de ferramentas *open source* | Gaps priorizados (impacto × custo), tarefas no Kanban com evidências, modelos de políticas |
| Contexto legal | (verificar) | LGPD e regras da ANPD para pequeno porte |

- Ler o capítulo de limitações e próximos passos (p. 78 do sumário): pode indicar lacunas que o nosso trabalho cobre e, também, como o autor validou (ou não) a ferramenta.
