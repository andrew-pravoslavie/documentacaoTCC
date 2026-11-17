#!/usr/bin/env python3
"""Gera os modelos base (.docx / .xlsx) oferecidos para download em /compliance.

O conteúdo dos modelos fica neste arquivo (e, no caso do checklist, em docs/QUESTIONARIO_DIAGNOSTICO.md).
O script monta um HTML por modelo e usa o LibreOffice em modo headless para convertê-lo, gravando o
resultado em src/main/resources/static/downloads/templates/ — a pasta servida pelo Spring Boot.

Uso (a partir de Desenvolvimento/Site):
    python3 docs/templates-base/gerar_templates.py

Requer apenas Python 3 e o LibreOffice (`soffice`) instalados. Os arquivos gerados são versionados,
então só é preciso rodar de novo depois de editar o conteúdo abaixo.
"""
import html
import re
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

RAIZ = Path(__file__).resolve().parents[2]
SAIDA = RAIZ / "src/main/resources/static/downloads/templates"
QUESTIONARIO = RAIZ / "docs/QUESTIONARIO_DIAGNOSTICO.md"

# ───────────────────────── Conteúdo comum dos documentos ─────────────────────────

COMO_USAR = (
    "Este é um modelo base do SecureDesk para PMEs com até 100 ativos de TI. Substitua todos os campos "
    "entre chaves duplas — por exemplo {{NOME_EMPRESA}} — pelos dados da sua empresa, ajuste prazos e "
    "regras à sua realidade, remova este quadro e submeta o documento à aprovação da direção. "
    "Um modelo não adaptado não comprova conformidade com nenhuma norma ou lei."
)

CICLO_REVISAO = [
    "- **Vigência:** {{DATA_VIGENCIA}}",
    "- **Periodicidade de revisão:** a cada {{PERIODICIDADE_REVISAO}} meses, ou antes disso se houver mudança "
    "relevante na empresa, na tecnologia ou na legislação.",
]

# Cada seção é (título, [itens]). Item iniciado por "- " vira marcador; por "1. " vira lista numerada;
# qualquer outro texto vira parágrafo. **negrito** é suportado.
DOCUMENTOS = [
    {
        "arquivo": "Template_PSI_Base",
        "titulo": "Política de Segurança da Informação (PSI)",
        "mapeamento": "NIST CSF 2.0: Governar (GV.PO) · ABNT NBR ISO/IEC 27001 cláusula 5.2 · "
                      "ISO/IEC 27002 controle 5.1 · LGPD arts. 46 e 50",
        "secoes": [
            ("Objetivo", [
                "Garantir a confidencialidade, a integridade e a disponibilidade das informações da {{NOME_EMPRESA}}, "
                "atendendo aos requisitos da ABNT NBR ISO/IEC 27001 e 27002 e da LGPD.",
            ]),
            ("Escopo", [
                "Aplica-se a todos os colaboradores, prestadores de serviço e ativos de informação sob "
                "responsabilidade da {{NOME_EMPRESA}} (parque de até 100 ativos).",
            ]),
            ("Diretrizes gerais", [
                "1. Todos os colaboradores devem tratar a informação com base no princípio da **necessidade de conhecer**.",
                "2. Dados pessoais e informações confidenciais devem ser classificados e protegidos conforme as "
                "categorias definidas pela empresa.",
                "3. O uso de dispositivos pessoais (BYOD) é permitido apenas mediante aprovação de {{RESPONSAVEL_SI}}.",
            ]),
            ("Uso aceitável de ativos", [
                "- Dispositivos com acesso à rede corporativa devem ter senha forte, bloqueio automático de tela e "
                "criptografia de disco.",
                "- É proibido instalar softwares não licenciados ou não autorizados.",
                "- E-mail, internet e sistemas da empresa destinam-se às atividades profissionais.",
            ]),
            ("Papéis e responsabilidades", [
                "- **{{RESPONSAVEL_SI}}** — responde pela gestão da segurança da informação, pela revisão das "
                "políticas e pelo tratamento de incidentes.",
                "- **Direção** — aprova esta política e provê os recursos necessários.",
                "- **Gestor de TI** — mantém os recursos de segurança (firewall, antivírus, backups, atualizações).",
                "- **Colaboradores** — seguem as diretrizes, relatam incidentes e participam dos treinamentos.",
            ]),
            ("Gestão de incidentes", [
                "1. Reportar imediatamente a {{RESPONSAVEL_SI}} qualquer evento que possa comprometer a segurança.",
                "2. Registrar o incidente e iniciar a investigação em até 48 horas.",
                "3. Seguir o Plano de Resposta a Incidentes: contenção, erradicação, recuperação e lições aprendidas.",
            ]),
            ("Conformidade com a LGPD", [
                "- O tratamento de dados pessoais observa os princípios da LGPD (finalidade, adequação, necessidade, "
                "transparência, segurança, prevenção e não discriminação).",
                "- {{RESPONSAVEL_SI}} mantém o registro das bases legais e dos consentimentos, quando aplicáveis.",
            ]),
            ("Conscientização e treinamento", [
                "- Todo novo colaborador recebe orientação de segurança na admissão e assina o termo de ciência desta política.",
                "- A empresa promove reciclagem ao menos uma vez por ano.",
            ]),
            ("Sanções", [
                "O descumprimento desta política pode acarretar advertência, suspensão de acessos ou outras medidas "
                "disciplinares e contratuais, conforme a gravidade.",
            ]),
            ("Ciclo de revisão", CICLO_REVISAO + [
                "- A revisão é conduzida por {{RESPONSAVEL_SI}} e aprovada pela direção.",
            ]),
        ],
    },
    {
        "arquivo": "Template_Controle_Acesso_Base",
        "titulo": "Política de Controle de Acesso e Gestão de Credenciais",
        "mapeamento": "NIST CSF 2.0: Proteger (PR.AA) · ISO/IEC 27002 controles 5.15 a 5.18, 8.2, 8.3 e 8.5",
        "secoes": [
            ("Objetivo", [
                "Estabelecer diretrizes de controle de acesso e gestão de credenciais que garantam o princípio do "
                "menor privilégio e a proteção contra acesso não autorizado.",
            ]),
            ("Escopo", [
                "Aplica-se a todos os usuários, contas de serviço e dispositivos que acessem recursos da "
                "{{NOME_EMPRESA}} (parque de até 100 ativos).",
            ]),
            ("Princípio do menor privilégio", [
                "- Cada usuário recebe apenas os direitos necessários para desempenhar suas funções.",
                "- Contas de administrador são nominais, separadas da conta de uso diário e restritas a quem precisa.",
                "- {{RESPONSAVEL_SI}} revisa as permissões a cada trimestre.",
            ]),
            ("Ciclo de vida das contas", [
                "1. **Admissão:** a conta é criada após solicitação do gestor e associada ao perfil de acesso da função.",
                "2. **Mudança de função:** as permissões são revistas e as que não forem mais necessárias, removidas.",
                "3. **Desligamento:** a conta é desativada até o fim do último dia de trabalho.",
            ]),
            ("Requisitos de senha", [
                "- Mínimo de 12 caracteres; recomenda-se o uso de frases-senha.",
                "- Troca obrigatória a cada 90 dias e sempre que houver suspeita de comprometimento.",
                "- Senhas são guardadas apenas em cofre de senhas aprovado pela empresa.",
                "- Detalhes na Política de Senhas e Credenciais.",
            ]),
            ("Autenticação multifator (MFA)", [
                "- Obrigatória para e-mail corporativo, serviços em nuvem, VPN e contas de administrador.",
                "- Métodos aceitos: aplicativo autenticador, token físico ou biometria do dispositivo.",
            ]),
            ("Acesso remoto e dispositivos móveis", [
                "- Conexões remotas à rede interna são feitas por VPN com criptografia forte.",
                "- Dispositivos móveis com dados da empresa têm bloqueio de tela e armazenamento criptografado.",
            ]),
            ("Acesso de terceiros", [
                "- Prestadores usam credenciais individuais e temporárias, mediante termo de confidencialidade.",
                "- O acesso é encerrado ao fim do contrato ou do serviço.",
            ]),
            ("Monitoramento e auditoria", [
                "- Os registros (logs) de acesso são guardados por no mínimo 180 dias.",
                "- {{RESPONSAVEL_SI}} revisa os registros de acesso mensalmente.",
            ]),
            ("Ciclo de revisão", CICLO_REVISAO + [
                "- Atualizações são aprovadas pelo responsável de segurança e pela direção.",
            ]),
        ],
    },
    {
        "arquivo": "Template_Backup_Base",
        "titulo": "Política de Backup e Recuperação de Dados (Regra 3-2-1)",
        "mapeamento": "NIST CSF 2.0: Recuperar (RC.RP) e Proteger (PR.DS) · ISO/IEC 27002 controle 8.13",
        "secoes": [
            ("Objetivo", [
                "Definir os processos de backup e recuperação que garantam a disponibilidade e a integridade dos "
                "dados críticos da {{NOME_EMPRESA}}.",
            ]),
            ("Escopo", [
                "Abrange os dados classificados como críticos (financeiros, operacionais e de clientes) armazenados "
                "nos sistemas da empresa (parque de até 100 ativos).",
            ]),
            ("Regra 3-2-1", [
                "- **3 cópias** de cada conjunto de dados críticos.",
                "- **2 mídias** diferentes (por exemplo, disco local e armazenamento em nuvem).",
                "- **1 cópia fora do local**, isolada ou imutável, para proteção contra ransomware.",
            ]),
            ("Periodicidade", [
                "- **Diária:** bancos de dados e sistemas transacionais.",
                "- **Semanal:** arquivos de usuários e pastas compartilhadas.",
                "- **Mensal:** arquivos de longo prazo e registros de auditoria.",
            ]),
            ("Criptografia", [
                "- Todos os backups são criptografados (AES-256), com chaves sob a guarda de {{RESPONSAVEL_SI}}.",
                "- As chaves e senhas de backup são guardadas separadamente das cópias.",
            ]),
            ("Testes de restauração", [
                "- Testes de restauração são realizados a cada trimestre para validar a integridade das cópias.",
                "- O resultado de cada teste é registrado em relatório (evidência exigida para o patamar MIL 2).",
            ]),
            ("Objetivos de recuperação (RTO e RPO)", [
                "- **RTO (tempo máximo de paralisação):** {{RTO_HORAS}} horas para sistemas críticos (sugestão: 4).",
                "- **RPO (perda máxima de dados):** {{RPO_HORAS}} hora(s) para bases transacionais (sugestão: 1).",
            ]),
            ("Responsabilidades", [
                "- **{{RESPONSAVEL_SI}}** — define a política, supervisiona as execuções e valida os testes.",
                "- **Equipe de TI ou prestador** — executa os backups conforme o cronograma e mantém a cópia externa.",
            ]),
            ("Ciclo de revisão", CICLO_REVISAO + [
                "- A revisão considera novos sistemas, requisitos regulatórios e mudanças de tecnologia.",
            ]),
        ],
    },
    {
        "arquivo": "Template_LGPD_Base",
        "titulo": "Política de Privacidade e Proteção de Dados Pessoais",
        "mapeamento": "NIST CSF 2.0: Governar (GV.OC-03) · ISO/IEC 27002 controles 5.31 e 5.34 · "
                      "LGPD (Lei nº 13.709/2018)",
        "secoes": [
            ("Objetivo", [
                "Estabelecer como a {{NOME_EMPRESA}} trata dados pessoais de clientes, colaboradores e parceiros, "
                "em conformidade com a Lei Geral de Proteção de Dados (LGPD).",
            ]),
            ("Escopo", [
                "Aplica-se a todo tratamento de dados pessoais realizado pela empresa, em meio físico ou digital, "
                "por colaboradores e por terceiros que atuem em seu nome.",
            ]),
            ("Papéis", [
                "- **Controlador:** {{NOME_EMPRESA}}, CNPJ {{CNPJ}}.",
                "- **Encarregado (DPO) ou ponto de contato:** {{NOME_ENCARREGADO}} — {{EMAIL_ENCARREGADO}}.",
                "- **Operadores:** fornecedores que tratam dados em nome da empresa (listar no Anexo I).",
            ]),
            ("Princípios", [
                "O tratamento de dados pessoais observa finalidade, adequação, necessidade, livre acesso, qualidade "
                "dos dados, transparência, segurança, prevenção, não discriminação e responsabilização (art. 6º).",
            ]),
            ("Inventário de dados pessoais", [
                "- A empresa mantém registro simplificado das operações de tratamento: quais dados coleta, de quem, "
                "para quê, com qual base legal, onde ficam guardados, com quem são compartilhados e por quanto tempo.",
                "- {{NOME_ENCARREGADO}} revisa o inventário ao menos uma vez por ano.",
            ]),
            ("Bases legais", [
                "- Todo tratamento deve estar apoiado em uma das bases legais dos arts. 7º e 11 da LGPD.",
                "- Quando a base for o consentimento, ele é coletado de forma destacada e pode ser revogado a qualquer momento.",
                "- Dados pessoais sensíveis e dados de crianças e adolescentes recebem tratamento restrito.",
            ]),
            ("Direitos dos titulares", [
                "- Os pedidos dos titulares (acesso, correção, eliminação, portabilidade, informação e revogação do "
                "consentimento) são recebidos pelo canal {{EMAIL_ENCARREGADO}}.",
                "- A empresa responde em até 15 dias, após confirmar a identidade do solicitante.",
            ]),
            ("Compartilhamento e operadores", [
                "- Dados pessoais só são compartilhados quando necessário à finalidade informada ou por obrigação legal.",
                "- Contratos com operadores incluem cláusulas de proteção de dados e de confidencialidade.",
            ]),
            ("Retenção e descarte", [
                "- Os dados são mantidos apenas pelo tempo necessário à finalidade ou exigido por lei.",
                "- Ao fim do prazo, são eliminados ou anonimizados de forma segura, com registro do descarte.",
            ]),
            ("Segurança", [
                "As medidas técnicas e administrativas de proteção estão descritas na Política de Segurança da "
                "Informação e nas políticas de Controle de Acesso e de Backup.",
            ]),
            ("Incidentes com dados pessoais", [
                "- Qualquer suspeita de vazamento ou acesso indevido deve ser comunicada imediatamente a {{NOME_ENCARREGADO}}.",
                "- Havendo risco ou dano relevante aos titulares, a empresa comunica a ANPD e os titulares afetados "
                "no prazo regulamentar (art. 48 da LGPD).",
            ]),
            ("Treinamento", [
                "Todos os colaboradores que lidam com dados pessoais recebem orientação na admissão e reciclagem anual.",
            ]),
            ("Ciclo de revisão", CICLO_REVISAO),
            ("Anexo I — Operadores e compartilhamentos", [
                "Liste aqui cada fornecedor que trata dados pessoais em nome da empresa, os dados envolvidos e a finalidade.",
            ]),
        ],
    },
    {
        "arquivo": "Template_Resposta_Incidentes_Base",
        "titulo": "Plano de Resposta a Incidentes de Segurança",
        "mapeamento": "NIST CSF 2.0: Responder (RS.MA, RS.CO, RS.MI) e Detectar (DE.AE) · "
                      "ISO/IEC 27002 controles 5.24 a 5.28 · LGPD art. 48",
        "secoes": [
            ("Objetivo", [
                "Orientar a {{NOME_EMPRESA}} a identificar, conter e resolver incidentes de segurança da informação "
                "com rapidez, reduzindo o impacto no negócio e cumprindo as obrigações legais.",
            ]),
            ("O que é um incidente", [
                "Qualquer evento que comprometa ou ameace a confidencialidade, a integridade ou a disponibilidade "
                "das informações. Exemplos: infecção por malware ou ransomware, conta invadida, e-mail de phishing "
                "em que alguém clicou, perda ou roubo de equipamento, vazamento de dados, indisponibilidade de sistema crítico.",
            ]),
            ("Equipe de resposta e contatos", [
                "- **Coordenador da resposta:** {{RESPONSAVEL_SI}} — {{TELEFONE_RESPONSAVEL}}.",
                "- **Suporte de TI / prestador:** {{CONTATO_TI}}.",
                "- **Direção:** {{CONTATO_DIRECAO}}.",
                "- **Encarregado de dados (LGPD):** {{NOME_ENCARREGADO}}.",
                "- Mantenha esta lista impressa: em um incidente, o e-mail e os sistemas podem estar indisponíveis.",
            ]),
            ("Classificação de severidade", [
                "- **Alta:** paralisa a operação, envolve dados pessoais ou financeiros, ou atinge vários equipamentos. Acionar a direção imediatamente.",
                "- **Média:** afeta um setor ou sistema importante, sem evidência de vazamento.",
                "- **Baixa:** evento isolado, contido e sem impacto na operação.",
            ]),
            ("Etapa 1 — Identificação e registro", [
                "1. Quem perceber o problema avisa {{RESPONSAVEL_SI}} imediatamente pelo canal {{CANAL_REPORTE}}.",
                "2. Registrar data, hora, quem identificou, equipamentos e sistemas afetados e o que foi observado.",
                "3. Classificar a severidade.",
            ]),
            ("Etapa 2 — Contenção", [
                "1. Isolar o equipamento da rede (desconectar cabo e Wi-Fi) **sem desligá-lo**, para preservar evidências.",
                "2. Bloquear ou trocar as senhas das contas envolvidas e encerrar as sessões ativas.",
                "3. Suspender acessos de terceiros relacionados ao incidente.",
            ]),
            ("Etapa 3 — Erradicação", [
                "1. Identificar a causa (arquivo malicioso, senha vazada, falha não corrigida).",
                "2. Remover a ameaça; em caso de dúvida, reinstalar o equipamento a partir de imagem confiável.",
                "3. Aplicar as correções e atualizações pendentes.",
            ]),
            ("Etapa 4 — Recuperação", [
                "1. Restaurar dados e sistemas a partir de backups verificados (ver Política de Backup).",
                "2. Monitorar o ambiente de perto nos dias seguintes.",
                "3. Liberar o retorno à operação normal somente após validação de {{RESPONSAVEL_SI}}.",
            ]),
            ("Etapa 5 — Comunicação", [
                "- A direção é informada de todo incidente de severidade média ou alta.",
                "- Havendo dados pessoais envolvidos e risco ou dano relevante aos titulares, comunicar a ANPD e os "
                "titulares no prazo regulamentar (art. 48 da LGPD), com apoio de {{NOME_ENCARREGADO}}.",
                "- Avaliar o registro de boletim de ocorrência e o aviso a clientes, parceiros e seguradora.",
                "- Somente a direção ou quem ela designar fala em nome da empresa.",
            ]),
            ("Etapa 6 — Lições aprendidas", [
                "1. Em até 10 dias úteis, reunir os envolvidos e registrar o que ocorreu, o que funcionou e o que precisa mudar.",
                "2. Transformar as melhorias em tarefas com responsável e prazo.",
                "3. Arquivar o relatório do incidente como evidência.",
            ]),
            ("Testes e ciclo de revisão", CICLO_REVISAO + [
                "- O plano é exercitado com uma simulação de mesa ao menos uma vez por ano.",
            ]),
        ],
    },
    {
        "arquivo": "Template_Senhas_Base",
        "titulo": "Política de Senhas e Credenciais",
        "mapeamento": "NIST CSF 2.0: Proteger (PR.AA-01, PR.AA-03) · ISO/IEC 27002 controles 5.17 e 8.5",
        "secoes": [
            ("Objetivo", [
                "Definir as regras de criação, uso, guarda e troca de senhas e demais credenciais da {{NOME_EMPRESA}}.",
            ]),
            ("Escopo", [
                "Aplica-se a todas as contas de usuários, de administradores e de serviço, em sistemas internos, "
                "serviços em nuvem, equipamentos de rede e dispositivos móveis.",
            ]),
            ("Criação de senhas", [
                "- Mínimo de 12 caracteres; prefira frases-senha longas e fáceis de lembrar.",
                "- Não usar dados pessoais óbvios (nome, data de nascimento, placa), sequências ou senhas já vazadas.",
                "- Uma senha diferente para cada serviço: nunca reutilizar a senha corporativa em sites pessoais.",
            ]),
            ("Guarda e compartilhamento", [
                "- Senhas são guardadas somente no gerenciador de senhas aprovado: {{GERENCIADOR_SENHAS}}.",
                "- É proibido anotar senhas em papel, planilhas, e-mails ou aplicativos de mensagem.",
                "- Senhas são pessoais e intransferíveis. Contas compartilhadas só existem quando o sistema não "
                "permite contas individuais, com aprovação de {{RESPONSAVEL_SI}}.",
            ]),
            ("Troca de senhas", [
                "- Imediatamente, sempre que houver suspeita de comprometimento ou após um incidente.",
                "- Periodicamente, a cada {{PRAZO_TROCA_SENHA}} dias (sugestão: 90, alinhado à Política de Controle de Acesso).",
                "- Na primeira utilização, quando a senha tiver sido definida por outra pessoa.",
            ]),
            ("Autenticação multifator (MFA)", [
                "- Obrigatória em e-mail corporativo, serviços em nuvem, acesso remoto e contas de administrador.",
                "- Códigos e aprovações de MFA nunca são informados a terceiros, nem a quem se apresentar como suporte.",
            ]),
            ("Contas privilegiadas e de serviço", [
                "- Senhas padrão de fábrica (roteadores, câmeras, impressoras, sistemas) são trocadas antes do uso.",
                "- Senhas de administrador têm no mínimo 16 caracteres e ficam em cofre com acesso restrito.",
                "- Senhas de contas de serviço são trocadas quando alguém que as conhecia deixa a empresa.",
            ]),
            ("Bloqueio e recuperação", [
                "- A conta é bloqueada temporariamente após {{TENTATIVAS_BLOQUEIO}} tentativas incorretas (sugestão: 5).",
                "- A redefinição de senha exige a confirmação da identidade do solicitante por {{RESPONSAVEL_SI}} ou pela TI.",
            ]),
            ("Desligamento de colaboradores", [
                "No desligamento, as contas são desativadas no mesmo dia e as senhas compartilhadas que a pessoa "
                "conhecia são trocadas.",
            ]),
            ("Ciclo de revisão", CICLO_REVISAO),
        ],
    },
]

# ───────────────────────── Conteúdo das planilhas ─────────────────────────
# Uma planilha é (título, [linhas de instrução], cabeçalho, linhas). Células iniciadas por "=" viram fórmulas.

INVENTARIO = (
    "Inventário de Ativos de TI — {{NOME_EMPRESA}}",
    [
        "Como usar: registre um ativo (ou grupo de ativos idênticos) por linha. O SecureDesk admite até 100 ativos por empresa.",
        "Tipo: Endpoints · Servidores Locais · Ativos de Rede · Mobile e Nuvem · Outro. "
        "Criticidade: Alta, Média ou Baixa, conforme o impacto da indisponibilidade ou do vazamento.",
        "Responsável: prefira o cargo ou setor em vez do nome de uma pessoa (LGPD). As linhas de exemplo podem ser apagadas.",
    ],
    ["ID", "Nome do ativo", "Tipo", "Descrição / modelo", "Quantidade", "Localização", "Responsável (cargo ou setor)",
     "Criticidade", "Sistema / versão", "Guarda dados pessoais? (S/N)", "Coberto por backup? (S/N)",
     "Fim de suporte / garantia", "Observações"],
    [
        ["A-001", "Notebooks administrativos", "Endpoints", "Notebook 14\" i5 16 GB", "8", "Escritório — administrativo",
         "Coordenação administrativa", "Média", "Windows 11 Pro", "S", "S", "", "Exemplo"],
        ["A-002", "Servidor de arquivos", "Servidores Locais", "NAS 4 baias", "1", "Sala de TI", "Gestor de TI",
         "Alta", "Firmware do fabricante", "S", "S", "", "Exemplo"],
        ["A-003", "Roteador / firewall de borda", "Ativos de Rede", "", "1", "Sala de TI", "Gestor de TI",
         "Alta", "", "N", "N", "", "Exemplo"],
        ["A-004", "E-mail e arquivos em nuvem", "Mobile e Nuvem", "Suíte de produtividade (SaaS)", "1", "Nuvem",
         "Gestor de TI", "Alta", "", "S", "N", "", "Exemplo"],
    ] + [[f"A-{n:03d}"] + [""] * 12 for n in range(5, 21)],
)

RISCOS = (
    "Análise de Riscos — {{NOME_EMPRESA}}",
    [
        "Como usar: descreva um risco por linha. Probabilidade e Impacto: 1 = Baixo, 2 = Médio, 3 = Alto. "
        "O Nível de risco (Probabilidade × Impacto) é calculado automaticamente.",
        "Leitura do nível: 1–2 = Baixo (aceitar ou monitorar) · 3–4 = Médio (planejar tratamento) · 6–9 = Alto (tratar com prioridade).",
        "Custo de mitigação: 1 = Baixo, 2 = Médio, 3 = Alto. Riscos de nível alto e custo baixo são os ganhos rápidos. "
        "Tratamento: Mitigar, Transferir, Aceitar ou Evitar. As linhas de exemplo podem ser apagadas.",
    ],
    ["ID", "Ativo ou processo", "Ameaça", "Vulnerabilidade", "Função NIST", "Probabilidade (1-3)", "Impacto (1-3)",
     "Nível de risco", "Custo de mitigação (1-3)", "Tratamento", "Controle proposto", "Responsável", "Prazo", "Status"],
    [
        ["R-01", "Servidor de arquivos", "Ransomware", "Backup sem cópia isolada e sem teste de restauração", "RC",
         "2", "3", "=F{n}*G{n}", "1", "Mitigar", "Adotar a regra 3-2-1 e testar a restauração a cada trimestre",
         "Gestor de TI", "", "Aberto"],
        ["R-02", "E-mail corporativo", "Invasão de conta por phishing", "Contas sem autenticação multifator", "PR",
         "3", "3", "=F{n}*G{n}", "1", "Mitigar", "Ativar MFA para todos os usuários e treinar a equipe", "Gestor de TI",
         "", "Aberto"],
        ["R-03", "Notebooks", "Perda ou roubo de equipamento", "Disco sem criptografia", "PR",
         "2", "2", "=F{n}*G{n}", "1", "Mitigar", "Ativar criptografia de disco e bloqueio automático de tela",
         "Gestor de TI", "", "Aberto"],
    ] + [[f"R-{n:02d}", "", "", "", "", "", "", "=F{n}*G{n}", "", "", "", "", "", ""] for n in range(4, 21)],
)

PESOS = {"BAIXO": "1", "MEDIO": "2", "ALTO": "3"}
FUNCOES = {"GV": "Governar", "ID": "Identificar", "PR": "Proteger", "DE": "Detectar", "RS": "Responder", "RC": "Recuperar"}


def checklist():
    """Monta o checklist a partir das 30 questões de docs/QUESTIONARIO_DIAGNOSTICO.md."""
    fonte = QUESTIONARIO.read_text(encoding="utf-8")
    linhas = []
    for bloco in re.split(r"\n#### ", fonte)[1:]:
        bloco = bloco.split("\n### ")[0].split("\n## ")[0]
        codigo, titulo = re.match(r"`([A-Z]{2}-\d\d)` — (.+)", bloco).groups()
        enunciado = re.search(r"\*\*Enunciado:\*\*\s*(.+)", bloco).group(1).strip()
        referencia = re.search(r"\*\*Referência Normativa:\*\*\s*(.+)", bloco).group(1).replace("`", "").strip()
        opcoes = [re.search(r"\*\*`MIL_%d`[^*]*\*\*\s*(.+)" % k, bloco).group(1).strip() for k in range(4)]
        impacto = PESOS[re.search(r"`NivelImpacto`: `(\w+)`", bloco).group(1)]
        custo = PESOS[re.search(r"`CustoMitigacao`: `(\w+)`", bloco).group(1)]
        recomendacao = re.search(r"`Recomendacao`: (.+)", bloco).group(1).strip()
        # Índice de prioridade = Impacto × (2 − MIL) / Custo; negativo significa que a prática já superou o alvo.
        linhas.append([codigo, FUNCOES[codigo[:2]], titulo, enunciado, *opcoes, "", impacto, custo,
                       "=J{n}*(2-I{n})/K{n}", recomendacao, "", referencia])
    if len(linhas) != 30:
        sys.exit(f"Esperadas 30 questões no questionário, encontradas {len(linhas)}.")
    return (
        "Checklist de Autoavaliação NIST CSF 2.0 × C2M2 — {{NOME_EMPRESA}}",
        [
            "Como usar: para cada prática, leia as quatro descrições e informe na coluna \"Nível atual\" o número (0 a 3) "
            "que melhor representa a empresa hoje. O patamar alvo recomendado para PMEs é o MIL 2.",
            "Regra cumulativa do C2M2: o nível de uma função é o MENOR nível entre as suas 5 práticas — uma única prática em "
            "MIL 0 mantém a função inteira em MIL 0.",
            "Índice de prioridade = Impacto × (2 − Nível atual) ÷ Custo. Quanto maior, mais urgente; zero ou negativo indica "
            "prática no alvo ou acima dele; nível em branco conta como 0. O diagnóstico online do SecureDesk faz esse cálculo e gera o radar automaticamente.",
        ],
        ["Código", "Função", "Prática", "Pergunta", "MIL 0 — Inexistente", "MIL 1 — Inicial", "MIL 2 — Padronizado (alvo)",
         "MIL 3 — Otimizado", "Nível atual (0-3)", "Impacto (1-3)", "Custo (1-3)", "Índice de prioridade",
         "Recomendação se abaixo do MIL 2", "Evidência / observação", "Referência normativa"],
        linhas,
    )


# ───────────────────────── Geração de HTML ─────────────────────────

def inline(texto):
    """Escapa o texto e converte **negrito**; os campos {{...}} ficam realçados para facilitar a localização."""
    texto = html.escape(texto, quote=False)
    texto = re.sub(r"\*\*(.+?)\*\*", r"<b>\1</b>", texto)
    return re.sub(r"(\{\{[A-Z_]+\}\})", r'<span style="background:#FEF3C7">\1</span>', texto)


def blocos(itens):
    saida, lista = [], None
    for item in itens:
        tipo = "ul" if item.startswith("- ") else "ol" if re.match(r"\d+\. ", item) else None
        if tipo != lista:
            if lista:
                saida.append(f"</{lista}>")
            if tipo:
                saida.append(f"<{tipo}>")
            lista = tipo
        if tipo:
            saida.append(f"<li>{inline(re.sub(r'^(- |\d+\. )', '', item))}</li>")
        else:
            saida.append(f"<p>{inline(item)}</p>")
    if lista:
        saida.append(f"</{lista}>")
    return "\n".join(saida)


ESTILO_DOC = """
body { font-family: Arial, sans-serif; font-size: 11pt; line-height: 1.4; color: #1E293B; }
h1 { font-size: 20pt; color: #1E3A5F; margin-bottom: 2pt; }
h2 { font-size: 13pt; color: #1E3A5F; margin-top: 16pt; margin-bottom: 4pt; }
p.empresa { font-size: 13pt; margin-top: 0; }
p.mapa { font-size: 9pt; color: #475569; }
table { border-collapse: collapse; width: 100%; margin-top: 6pt; margin-bottom: 8pt; }
th, td { border: 1px solid #94A3B8; padding: 4pt 6pt; font-size: 10pt; text-align: left; vertical-align: top; }
th { background: #E2E8F0; }
td.aviso { background: #FEF3C7; border: 1px solid #F59E0B; font-size: 10pt; }
"""


def html_documento(doc):
    secoes = "\n".join(
        f"<h2>{n}. {html.escape(titulo)}</h2>\n{blocos(itens)}"
        for n, (titulo, itens) in enumerate(doc["secoes"], start=1)
    )
    return f"""<!DOCTYPE html>
<html lang="pt-BR"><head><meta charset="utf-8"><title>{html.escape(doc['titulo'])}</title>
<style>{ESTILO_DOC}</style></head><body>
<h1>{html.escape(doc['titulo'])}</h1>
<p class="empresa">{inline('{{NOME_EMPRESA}}')}</p>
<table>
<tr><th>Versão</th><td>{inline('{{VERSAO}}')}</td><th>Vigência</th><td>{inline('{{DATA_VIGENCIA}}')}</td></tr>
<tr><th>Responsável</th><td>{inline('{{RESPONSAVEL_SI}}')}</td><th>Aprovado por</th><td>{inline('{{APROVADOR}}')}</td></tr>
<tr><th>Classificação</th><td>Uso interno</td><th>Próxima revisão</th><td>{inline('{{DATA_PROXIMA_REVISAO}}')}</td></tr>
</table>
<table><tr><td class="aviso"><b>Como usar este modelo.</b> {inline(COMO_USAR)}</td></tr></table>
<p class="mapa"><b>Referências:</b> {html.escape(doc['mapeamento'])}</p>
{secoes}
<h2>Aprovação</h2>
<table>
<tr><th>Nome</th><th>Cargo</th><th>Data</th><th>Assinatura</th></tr>
<tr><td>&nbsp;</td><td>&nbsp;</td><td>&nbsp;</td><td>&nbsp;</td></tr>
<tr><td>&nbsp;</td><td>&nbsp;</td><td>&nbsp;</td><td>&nbsp;</td></tr>
</table>
<h2>Histórico de revisões</h2>
<table>
<tr><th>Versão</th><th>Data</th><th>Autor</th><th>Descrição da alteração</th></tr>
<tr><td>1.0</td><td>{inline('{{DATA_VIGENCIA}}')}</td><td>{inline('{{RESPONSAVEL_SI}}')}</td><td>Versão inicial, adaptada do modelo base SecureDesk.</td></tr>
<tr><td>&nbsp;</td><td>&nbsp;</td><td>&nbsp;</td><td>&nbsp;</td></tr>
</table>
<p class="mapa">Modelo base SecureDesk — elaborado a partir do NIST CSF 2.0, da ABNT NBR ISO/IEC 27001 e 27002 e da LGPD.
Documento orientativo: revise-o com um profissional habilitado antes da adoção.</p>
</body></html>"""


def html_planilha(titulo, instrucoes, cabecalho, linhas):
    """Tabela HTML para o Calc: título e instruções nas primeiras linhas, depois cabeçalho e dados."""
    colunas = len(cabecalho)
    # O filtro HTML do Calc ignora CSS, mas respeita os atributos bgcolor, <font> e <b>.
    topo = [f'<tr><td colspan="{colunas}"><font size="4" color="#1E3A5F"><b>{html.escape(titulo)}</b></font></td></tr>']
    topo += [f'<tr><td colspan="{colunas}" bgcolor="#FEF3C7">{html.escape(i)}</td></tr>' for i in instrucoes]
    topo.append(f'<tr><td colspan="{colunas}"></td></tr>')
    primeira_linha_dados = len(topo) + 2  # +1 do cabeçalho, +1 porque as linhas da planilha começam em 1
    corpo = []
    for deslocamento, linha in enumerate(linhas):
        n = primeira_linha_dados + deslocamento
        celulas = "".join(f"<td>{html.escape(c.replace('{n}', str(n)), quote=False)}</td>" for c in linha)
        corpo.append(f"<tr>{celulas}</tr>")
    # Largura de cada coluna (px) proporcional ao maior texto, limitada para as colunas descritivas quebrarem linha.
    larguras = [min(320, max(70, 7 * max([len(cabecalho[i])] + [len(l[i]) for l in linhas if not l[i].startswith("=")])))
                for i in range(colunas)]
    titulos = "".join(f'<th width="{w}" bgcolor="#1E3A5F"><font color="#FFFFFF"><b>{html.escape(c)}</b></font></th>'
                      for c, w in zip(cabecalho, larguras))
    return f"""<!DOCTYPE html>
<html lang="pt-BR"><head><meta charset="utf-8"><title>{html.escape(titulo)}</title>
</head>
<body><table border="1">
<colgroup>{"".join(f'<col width="{w}">' for w in larguras)}</colgroup>
{chr(10).join(topo)}
<tr>{titulos}</tr>
{chr(10).join(corpo)}
</table></body></html>"""


# ───────────────────────── Conversão ─────────────────────────

def converter(soffice, perfil, origem, formato, filtro_saida, filtro_entrada):
    comando = [soffice, "--headless", "--norestore", f"-env:UserInstallation=file://{perfil}",
               "--convert-to", f"{formato}:{filtro_saida}", f"--infilter={filtro_entrada}",
               "--outdir", str(SAIDA), str(origem)]
    subprocess.run(comando, check=True, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, timeout=180)
    destino = SAIDA / f"{origem.stem}.{formato}"
    if not destino.is_file() or destino.stat().st_size == 0:
        sys.exit(f"Falha ao gerar {destino.name}")
    print(f"  {destino.relative_to(RAIZ)}  ({destino.stat().st_size // 1024} KB)")


def main():
    soffice = shutil.which("soffice") or shutil.which("libreoffice")
    if not soffice:
        sys.exit("LibreOffice (soffice) não encontrado no PATH.")
    SAIDA.mkdir(parents=True, exist_ok=True)

    planilhas = {
        "Inventario_Ativos_Base": INVENTARIO,
        "Analise_Riscos_Base": RISCOS,
        "Checklist_NIST_CSF_Base": checklist(),
    }
    with tempfile.TemporaryDirectory() as tmp:
        tmp = Path(tmp)
        perfil = tmp / "perfil-libreoffice"  # perfil isolado: não interfere em um LibreOffice aberto
        print("Documentos:")
        for doc in DOCUMENTOS:
            origem = tmp / f"{doc['arquivo']}.html"
            origem.write_text(html_documento(doc), encoding="utf-8")
            converter(soffice, perfil, origem, "docx", "MS Word 2007 XML", "HTML (StarWriter)")
        print("Planilhas:")
        for arquivo, planilha in planilhas.items():
            origem = tmp / f"{arquivo}.html"
            origem.write_text(html_planilha(*planilha), encoding="utf-8")
            converter(soffice, perfil, origem, "xlsx", "Calc MS Excel 2007 XML", "HTML (StarCalc)")


if __name__ == "__main__":
    main()
