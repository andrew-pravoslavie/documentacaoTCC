---
aliases: [Comparativo de Modelos de Maturidade, Baselines para PMEs]
tags: [referencial, maturidade, comparativo, pme]
---

# Modelos de Maturidade e Baselines de Segurança para PMEs — Comparativo

> Base para as seções **2.7 (Modelos de maturidade)** e **2.8 (Trabalhos correlatos)**. Atualizado em 17/11/2026.
> Legenda de verificação: ✅ conferido no documento original (PDF em `99 - Anexos & Templates/Documentos/Fontes/`) · 🔎 visto só em resumo de busca ou fonte secundária — **abrir a fonte antes de citar**.

## 1. Por que esta seção importa

O trabalho combina um *framework* de resultados (NIST CSF 2.0) com uma escala de maturidade (C2M2). Para justificar essa escolha, o texto precisa mostrar que os autores conhecem as alternativas e por que nenhuma delas, sozinha, resolve o problema do pequeno parque.

## 2. Quadro comparativo

| Modelo | Origem | O que é | Escala | Pensado para PMEs? | Verificação |
|---|---|---|---|---|---|
| **NIST CSF 2.0** | NIST (EUA), 2024 | Taxonomia de resultados em 6 funções; perfis atual/alvo | *Tiers* 1–4 (rigor da governança), **não** são níveis de maturidade por prática | Declara-se aplicável a qualquer porte; tem guia para pequenas empresas (SP 1300) | ✅ |
| **C2M2 v2.1** | DOE (EUA), 2022 | Modelo de maturidade em 10 domínios | **MIL0–MIL3, cumulativos por domínio** | Nasceu no setor de energia; afirma que qualquer empresa deveria atingir MIL1 | ✅ |
| **Framework Nacional italiano + metodologia** | CIS e CINI (Itália), 2015 e 2019 | Adaptação do NIST CSF com níveis de prioridade e de maturidade por subcategoria | Níveis de maturidade definidos por organização | Sim — contextualização específica para PMEs | ✅ (via Bistarelli et al., 2025) |
| **Cyber Essentials v3.3** | NCSC (Reino Unido), 2026 | *Baseline* de **5 controles técnicos**: *firewalls*, configuração segura, gestão de atualizações, controle de acesso de usuários, proteção contra *malware* | Binária (atende/não atende); versão *Plus* com auditoria | Sim — esquema de certificação de entrada | ✅ |
| **Essential Eight** | ASD/ACSC (Austrália) | 8 estratégias de mitigação | **Níveis de maturidade 0 a 3** | Fontes secundárias indicam o nível 1 como adequado a PMEs | 🔎 (há notícia de 2026 sobre substituição do modelo — confirmar em cyber.gov.au) |
| **CIS Controls v8.1 — IG1** | CIS (EUA) | 18 controles; o IG1 é a "higiene cibernética essencial" | 3 grupos de implementação (IG1–IG3), cumulativos | Sim — IG1 voltado a organizações com poucos recursos de TI | 🔎 |
| **CMMC 2.0** | DoD (EUA) | Certificação para fornecedores de defesa | 3 níveis (reduzidos de 5), alinhados a normas NIST | Não é voltado a PMEs em geral; atinge as que fornecem ao DoD | 🔎 |
| **PPSI 2.0** | SGD/MGI (Brasil), em vigor desde 01/2026 | Programa de privacidade e segurança dos órgãos federais, com *framework* de controles | Indicadores de maturidade **iSeg**, **iPriv** e **iBase** | Não — voltado à administração pública federal | 🔎 (guia do *framework* v1.2 no portal gov.br/governodigital) |
| **Modelo ENISA para PMEs** | ENISA (UE), 2023 e 2026 | Ferramentas de autoavaliação de maturidade | Pontuação por áreas | Sim | 🔎 |

## 3. O que o comparativo permite afirmar

1. **O CSF não mede maturidade por prática.** Os *Tiers* descrevem o rigor da gestão de risco; Bistarelli et al. (2025, p. 3) afirmam que o CSF "does not offer mechanisms to measure implementation progress or improvements". ✅ Daí a necessidade de acoplar uma escala.
2. **Escalas de quatro níveis (0 a 3) são prática corrente**, não invenção do trabalho: C2M2 (MIL0–MIL3) ✅ e Essential Eight (níveis 0–3) 🔎.
3. **A cumulatividade é característica do C2M2** ✅ e também dos grupos de implementação do CIS 🔎: não se "pula" nível.
4. **Baselines para PMEs existem, mas são listas de controles sem graduação** (Cyber Essentials ✅, CIS IG1 🔎, guia da ANPD ✅): dizem *o que* fazer, não *em que estágio* a empresa está nem *qual o próximo passo*.
5. **No Brasil, o modelo de maturidade oficial (PPSI) é voltado ao setor público** 🔎. Não foi localizado modelo oficial de maturidade para PMEs privadas.

## 4. Onde o nosso modelo se posiciona

| Decisão do trabalho | Apoio nas fontes | Ressalva a declarar |
|---|---|---|
| Usar as 6 funções do CSF 2.0 como eixo | NIST (2024); SP 1300 mostra o uso por pequenas empresas | — |
| Graduar cada prática em MIL 0–3 | C2M2 (2022); precedente italiano de níveis por subcategoria | No C2M2 cada nível tem práticas próprias; aqui cada prática tem 4 alternativas |
| Regra cumulativa por função | C2M2, p. 24 | Aplicada a funções do CSF, não a domínios do C2M2 |
| Alvo MIL 2 | C2M2 recomenda definir MIL-alvo e pesar custo × benefício | A escolha do nível 2 é dos autores; justificar pela proximidade com as características do MIL2 (práticas documentadas e com recursos) e com os controles ISO/IEC 27001/27002 |
| Priorizar por impacto × custo | Níveis de prioridade do *framework* italiano (redução de risco e custo) | Pesos definidos pelos autores, sem validação externa |
| Limitar a 30 práticas | Cyber Essentials (5 controles), CIS IG1, Silva Neto et al. (22 controles) seguem a mesma lógica de redução | Critério de seleção precisa estar explícito na metodologia |

## 5. Divergência encontrada com um dos nossos próprios materiais

O **NIST SP 800-63B-4** (jul. 2025, p. 25 do PDF ✅) determina que os serviços **não devem exigir troca periódica de senha** nem **regras de composição** (mistura de tipos de caracteres), e sim comprimento mínimo (15 caracteres como fator único; 8 quando combinada com MFA), bloqueio de senhas conhecidas/vazadas e troca apenas diante de evidência de comprometimento.

Os modelos de política do projeto (`Desenvolvimento/Site/docs/TEMPLATES_POLITICAS.md` e os arquivos para download) recomendam **troca obrigatória a cada 90 dias** e senha de 12 caracteres com maiúsculas, minúsculas, números e símbolos — orientação anterior a essa revisão. Decidir com o orientador se os modelos serão atualizados; se forem mantidos, não citá-los como alinhados ao NIST.

## Notas relacionadas
- [[C2M2 (Maturity Model)]] · [[NIST CSF 2.0]] · [[Patamar Alvo Recomendado (MIL 2)]] · [[Arquitetura do Modelo Híbrido (NIST x C2M2)]]
- [[Trabalhos Correlatos (Quadro Comparativo)]] · [[Levantamento de Fontes (nov-2026)]]
