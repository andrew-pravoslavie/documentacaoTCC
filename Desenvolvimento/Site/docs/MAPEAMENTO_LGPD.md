# Mapeamento de Conformidade LGPD (Lei nº 13.709/2018) — SecureDesk

> [!NOTE]
> **Projeto:** SecureDesk — Plataforma de Diagnóstico e Governança Progressiva de Cibersegurança para Pequenos Parques Tecnológicos (NIST CSF 2.0 × C2M2)  
> **Artefato do TG1:** Item 1.7 do `PLANO_DESENVOLVIMENTO.md` / Entregável **OEM 6a** (*"Mapear os requisitos da LGPD aplicáveis ao tratamento de dados dos usuários do sistema e especificar como o sistema os atende"*)  
> **Versão 2 (16/11/2026):** revisado para descrever **o que está implementado e coberto por testes automatizados**. A versão anterior descrevia o modelo planejado (17 tabelas, `TermoConsentimentoLgpd`, anonimização), que não corresponde mais ao código. O que continua pendente está na seção 6.

---

## 1. Contextualização e Papéis dos Agentes de Tratamento (Art. 5º, VI a IX)

O **SecureDesk** trata dados em duas dimensões:

1. **Dados corporativos e técnicos da PME** (em regra não são dados pessoais): nome empresarial, CNPJ, setor, porte, número de funcionários e endereço comercial (`tb_empresa_clean`); respostas e scores do diagnóstico (`tb_diagnostico_clean` e tabelas-filhas); inventário de ativos (`tb_ativo_ti`); tarefas e políticas.
2. **Dados pessoais de usuários e colaboradores** (Art. 5º, I): identificação de quem opera a plataforma e nomes eventualmente informados em campos de texto livre (responsável por ativo ou tarefa, autor de evidência, revisor de política).

### 1.1 Enquadramento Legal (Controlador × Operador)

| Papel LGPD | Quem exerce | Responsabilidade |
|---|---|---|
| **Controlador (Art. 5º, VI)** | A **PME** que usa a plataforma, quanto aos colaboradores que cadastra e aos nomes que registra em ativos, tarefas, evidências e políticas. | Definir a finalidade do uso dentro da organização e garantir a base legal perante seus colaboradores. |
| **Operador (Art. 5º, VII)** | O provedor da plataforma **SecureDesk**, quanto a esses mesmos dados. | Tratar os dados apenas para viabilizar as funcionalidades e adotar medidas de segurança (Art. 46). |
| **Controlador** | O provedor da plataforma, quanto aos dados de **autenticação e segurança da própria plataforma** (credenciais, sessão, registro de aceite). | Manter a prova do consentimento (Art. 8º, § 2º) e a segurança do acesso. |
| **Titular (Art. 5º, V)** | O **usuário** (`ADMINISTRADOR`, `EDITOR`, `VISUALIZADOR`) e o colaborador citado nominalmente pela empresa. | Pessoa natural a quem os dados se referem. |

Essa mesma divisão é comunicada ao usuário na Política de Privacidade publicada em `/privacidade`.

---

## 2. Inventário de Dados Pessoais Tratados (RoPA Simplificado — Art. 37)

Nenhum **dado pessoal sensível** (Art. 5º, II) é coletado. O modelo implementado tem 8 tabelas principais; as que contêm dados pessoais são:

| Tabela (classe JPA) | Coluna | Categoria | Finalidade (Art. 6º, I) | Base legal (Art. 7º) | Retenção e descarte |
|---|---|---|---|---|---|
| `tb_usuario_clean` (`UsuarioDataMapper`) | `nome`, `sobrenome` | Identificação | Exibir quem está na sessão e listar os usuários da empresa. | Execução de contrato (V) | Enquanto a conta existir; eliminados com a exclusão da conta. |
| `tb_usuario_clean` | `email` (único) | Identificação | Identificador de login (local e Google). | Execução de contrato (V) | Idem. |
| `tb_usuario_clean` | `senha_hash` | Credencial | Autenticação. Somente o **hash BCrypt**; quem entra só pelo Google recebe um hash de senha aleatória desconhecida. | Legítimo interesse / prevenção à fraude (IX) | Substituído na troca de senha; eliminado com a conta. |
| `tb_usuario_clean` | `perfil`, `ativo`, `empresa_id`, `data_cadastro` | Dados da conta | Controle de acesso por perfil e por empresa. | Execução de contrato (V) | Idem. |
| `tb_usuario_clean` | `versao_termos_aceita`, `data_aceite_termos`, `ip_aceite_termos`, `consentimento_lgpd_aceito` | Registro de consentimento | Provar o aceite dos Termos de Uso e da Política de Privacidade (ônus do controlador — Art. 8º, § 2º). | Cumprimento de obrigação legal (II) | Enquanto a conta existir; eliminado com ela (ver pendência 6.2). |
| `tb_ativo_ti` (`AtivoDataMapper`) | `responsavel` | Texto livre — pode conter nome | Indicar o custodiante do ativo (ISO 27002, controle 5.9). | Legítimo interesse do controlador (IX) | Editável e removível por `ADMINISTRADOR` ou `EDITOR`. Os Termos e o modelo de inventário recomendam usar cargo ou setor. |
| `tb_tarefa_remediacao_clean` (`TarefaDataMapper`) | `responsavel_nome` | Texto livre — pode conter nome | Atribuir a tarefa de remediação (prática atribuída a responsável — C2M2 MIL 2). | Legítimo interesse do controlador (IX) | Idem. |
| `tb_evidencia_clean` (`EvidenciaDataMapper`) | `autor_upload`, `nome_arquivo`, `caminho_arquivo` e o **arquivo** em disco | Rastro de auditoria (`autor_upload` existe na tabela, mas hoje não é preenchido); o arquivo pode conter dados pessoais | Comprovar a implementação de controles. | Execução de contrato (V) | Removidos (registro e arquivo) quando a tarefa é excluída. Os Termos pedem para não anexar documentos com dados pessoais de terceiros; a plataforma não inspeciona o conteúdo. |
| `tb_historico_revisao_clean` (`HistoricoRevisaoDataMapper`) | `revisor_nome` | Texto livre — pode conter nome | Histórico de versões das políticas. | Legítimo interesse do controlador (IX) | Removido com a política. |

**Dados recebidos de terceiros:** no login com Google (OpenID Connect) a plataforma recebe e-mail, nome, sobrenome e o identificador da conta. Apenas e-mail, nome e sobrenome são gravados.

**Dados técnicos:** cookie de sessão `JSESSIONID` (estritamente necessário) e a preferência de tema, que fica só no navegador (`localStorage`). Não há cookies de rastreamento nem ferramenta de análise de audiência. As páginas carregam a fonte tipográfica do Google Fonts, o que expõe o IP do visitante ao Google — informado na Política de Privacidade.

---

## 3. Atendimento aos Princípios da LGPD (Art. 6º)

| Princípio | Como o SecureDesk atende | Onde verificar |
|---|---|---|
| **I. Finalidade** | Dados do usuário usados só para autenticação, identificação na empresa e prova de consentimento. Sem marketing, perfilamento ou venda. | Política de Privacidade (`/privacidade`) |
| **II. Adequação** | Os campos de responsável existem porque o C2M2 MIL 2 exige práticas atribuídas a responsáveis. | `TarefaDataMapper`, `AtivoDataMapper` |
| **III. Necessidade** | `Usuario` guarda apenas nome, sobrenome e e-mail. **Não** há CPF, RG, telefone, endereço residencial, data de nascimento ou gênero. | `core.domain.Usuario` |
| **IV e VI. Livre acesso e transparência** | Termos de Uso e Política de Privacidade públicos, ligados no login, no cadastro e na tela de consentimento; a tela `/configuracoes` mostra os usuários da empresa e seus perfis. | `LegalController`, `ConsentimentoController` |
| **VII e VIII. Segurança e prevenção** | Hash **BCrypt** (`RNF01`); autenticação obrigatória nas telas internas; **controle de acesso por perfil** (Visualizador só consulta, Editor altera dados operacionais, Administrador gerencia usuários e empresa); **proteção CSRF** em todos os formulários; **isolamento por empresa** (`RN04`) — cada sessão só lê e altera dados do próprio `empresa_id`, e recursos de outra empresa respondem 404; encerramento imediato da sessão de conta inativada ou removida. | `SecurityConfig`, `EmpresaAtual`, `ConsentimentoInterceptor`; testes `ControleDeAcessoTest` e `AuthControllerTest` |
| **X. Responsabilização** | Registro de versão, data, hora e IP do aceite; documentos legais versionados por propriedade (`securedesk.legal.versao`); modelos de políticas para a própria PME. | `Usuario.registrarAceiteTermos`, `/compliance` |

---

## 4. Registro de Consentimento e Fluxo `RN05`

Para atender ao **Art. 8º, § 2º** (*"Cabe ao controlador o ônus da prova de que o consentimento foi obtido em conformidade com o disposto nesta Lei"*), a prova do aceite fica no próprio cadastro do usuário:

```java
// br.edu.securedesk.core.domain.Usuario
public void registrarAceiteTermos(String versao, String ipOrigem) {
    this.versaoTermosAceita = versao.trim();      // ex.: "0.1" (securedesk.legal.versao)
    this.dataAceiteTermos = LocalDateTime.now();
    this.ipAceiteTermos = ipOrigem;               // IPv4 ou IPv6
    this.consentimentoLgpdAceito = true;
}
```

> A especificação original previa uma tabela separada (`tb_termo_consentimento_lgpd`, entidade `TermoConsentimentoLgpd`) com um registro por aceite. A implementação guarda apenas o **último** aceite, em colunas de `tb_usuario_clean`. Ver pendência 6.2.

### Fluxo implementado

1. **Auto-cadastro (`POST /registro`):** o aceite é obrigatório (caixa de seleção validada no servidor). Ao criar a conta, grava-se a versão vigente, a data/hora e o IP da requisição.
2. **Conta criada pelo administrador ou pelo login com Google:** nasce **sem** registro de aceite. No primeiro acesso, o `ConsentimentoInterceptor` redireciona qualquer tela interna para `/consentimento-lgpd`, que apresenta os documentos e só libera a plataforma depois do aceite (ou oferece sair).
3. **Nova versão dos documentos:** ao mudar `securedesk.legal.versao`, todos os usuários cujo aceite é de versão anterior passam novamente pela tela de consentimento.
4. **Edição cadastral:** alterações feitas pelo administrador (nome, e-mail, perfil) não apagam nem refazem o aceite dado pelo titular.

### Direitos do titular (Art. 18)

| Direito | Como é atendido hoje |
|---|---|
| Correção (III) | O `ADMINISTRADOR` da empresa corrige nome e e-mail em `/configuracoes`. Não há tela de autoatendimento para o próprio usuário (pendência 6.3). |
| Eliminação (VI) | O `ADMINISTRADOR` **exclui** a conta; o registro é removido do banco (exclusão física). Como tarefas, evidências e políticas guardam nomes em texto livre e não uma chave para o usuário, a exclusão não quebra o histórico da empresa — por isso a rotina de anonimização prevista na versão anterior não foi necessária. Nomes digitados nesses campos de texto permanecem e devem ser editados pela empresa. |
| Bloqueio | O `ADMINISTRADOR` inativa a conta (`ativo = false`); o login é recusado e sessões abertas são encerradas na requisição seguinte. |
| Revogação do consentimento (IX) | Não há ação específica na interface: o titular solicita a exclusão ao administrador da empresa ou ao canal de contato (pendência 6.3). |
| Acesso, portabilidade, informação sobre compartilhamento | Atendidos mediante solicitação ao canal de contato informado na Política de Privacidade; não há exportação automática (pendência 6.3). |

---

## 5. Resumo Executivo para a Monografia (OEM 6a)

| Requisito da LGPD | Artigo(s) | Solução no SecureDesk | Classe / requisito | Situação |
|---|---|---|---|---|
| Minimização | Art. 6º, III | Só nome, sobrenome e e-mail | `Usuario` / `RNF02` | Implementado |
| Prova de consentimento | Art. 7º, I; Art. 8º, § 2º | Versão, data, hora e IP do último aceite; tela de consentimento no primeiro acesso | `Usuario`, `ConsentimentoController`, `ConsentimentoInterceptor` / `RN05` | Implementado (histórico de aceites pendente) |
| Segurança das credenciais | Art. 46 | Hash BCrypt | `UsuarioInteractor` / `RNF01` | Implementado |
| Segregação de acesso | Art. 46 e 49 | Perfis com regras por rota e isolamento por `empresa_id` | `SecurityConfig`, `EmpresaAtual` / `RF02`, `RN04` | Implementado e testado |
| Integridade das requisições | Art. 46 | Token CSRF em todos os formulários | `SecurityConfig` | Implementado e testado |
| Transparência | Art. 6º, VI; Art. 9º | Termos de Uso e Política de Privacidade públicos e versionados | `LegalController` | Implementado (minuta sem revisão jurídica) |
| Boas práticas na PME | Art. 50 | Modelos de PSI, Controle de Acesso, Backup, LGPD, Incidentes e Senhas para download | `/compliance` / `RF17` | Implementado (modelos em primeira versão) |
| Comunicação de incidentes | Art. 48 | Descrita na Política de Privacidade e no modelo de Plano de Resposta a Incidentes | — | Procedimento documental; sem funcionalidade no sistema |

---

## 6. Pendências (previstas para o TG2)

1. **Canal de contato e encarregado:** definir o e-mail em `securedesk.legal.contato-email`; enquanto estiver vazio, as páginas legais informam que o canal será divulgado.
2. **Histórico de aceites:** hoje só o último aceite é guardado e ele é apagado com a conta. Avaliar tabela própria de aceites, com retenção independente pelo prazo necessário à defesa em eventual questionamento.
3. **Autoatendimento do titular:** tela para o próprio usuário corrigir seus dados, trocar a senha, revogar o consentimento e exportar seus dados.
4. **IP atrás de proxy:** o IP gravado é o da conexão recebida pelo servidor (`getRemoteAddr`). Em implantação atrás de proxy reverso, configurar o encaminhamento de cabeçalhos para registrar o IP real do cliente.
5. **Recuperação de senha por e-mail:** hoje a redefinição é feita pelo administrador da empresa.
6. **Revisão jurídica** dos Termos de Uso e da Política de Privacidade antes de qualquer uso fora do contexto acadêmico.
7. **Evidências:** os arquivos ficam em disco sem criptografia nem verificação de conteúdo; avaliar restrição de tipos e armazenamento protegido.
