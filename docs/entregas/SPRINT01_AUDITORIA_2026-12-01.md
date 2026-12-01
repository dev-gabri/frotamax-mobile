# Sprint 01 — plano técnico de aceite e reconciliação
Data da revisão: 01/12/2026. Registro de engenharia; não constitui entrega acadêmica ou aceite institucional.

## Escopo
RF01: acesso local autorizado e encerramento de sessão. RF02: consulta, busca por placa/modelo e seleção de veículo elegível, com detalhes e contexto na sessão. MVP Android/Kotlin, XML/Material, ViewModel/lógica, repositório, DAO e Room/SQLite. Dados exclusivamente fictícios; funcionamento local. A seleção não reserva nem altera a disponibilidade do veículo. A sessão não deve sobreviver ao encerramento/reinício.

Fora do incremento: registro de quilometragem e checklist (Sprint 02), ocorrências (Sprint 03), fotografias, manutenção, reservas, GPS, notificações e integrações. Não alterar módulos externos.

## Prioridades e dependências

| Card | Prioridade | Critério verificável | Dependência |
| --- | --- | --- | --- |
| MOB-S1-01 | P0 | Compilação debug, base Room usuário/veículo, configuração reprodutível e manifesto mínimo (CA11, CA14). | SDK/JDK/Gradle |
| MOB-S1-02 | P0 | Credencial válida + conta ativa permite entrar; vazia, inválida ou conta inativa rejeitada; logout e reinício impedem retorno; credencial derivada e não legível (CA01, CA10, CA11). | S1-01 |
| MOB-S1-03 | P0 | Catálogo somente elegível, pesquisa por placa/modelo, detalhe correto e seleção sem movimentação; reabertura recupera catálogo após autenticar (CA02). | S1-01 e S1-02 |
| MOB-S1-04 | P1 | Campos e comandos legíveis, estados com texto, feedback, toque >=48 dp, tela reduzida e teclado sem bloquear ações (CA08, CA09). | S1-02/03 |
| MOB-S1-05 | P0 | Compilar, executar suíte unitária/instrumentada e verificar os cenários de aceitação; registrar SHA, ambiente, resultados e defeitos reais. | S1-01 a S1-04 |
| MOB-S1-06 | P0 | Documentar alterações, evidências e pendências; resultado técnico distinto de aceite institucional. | S1-05 e confirmações externas |

## Interface
Utilizar a identidade visual existente do produto: azul-marinho #0B2545, azul #1F5BD8, verde #2E9E58, fundo #F4F6FA e superfícies brancas. Verificar contraste; utilizar texto além da cor; estados de carregamento, vazio, erro e seleção; campos com rótulo e áreas de toque adequadas. Logo existente somente se autorizado. Não apresentar estes tokens como manual corporativo de marca.

## Auditoria da base 65262fa
O GitHub acessível apresentou main em f2437ff e sprint-01/retomada-mobile em 65262fa. Há registro de uma implementação mais recente fora dessa base, cujo código ainda não foi encontrado. Não sobrescrever, refazer nem fazer merge da base antiga sobre alterações locais. Esta branch conserva a implementação original e adiciona somente artefatos de verificação.

Inspeção estática da base 65262fa (não é execução): manifesto fonte sem declaração de permissões, backup e tráfego claro desativados, provisionamento fictício DEBUG, PBKDF2WithHmacSHA256 com sal aleatório e 600.000 iterações, rejeição de conta inativa, filtros de veículos ativos, logout, rolagem, ações de 48 dp e código de testes. Lacunas verificadas nessa base: SessionUser instanciável por ID (revisar controle de sessão); bloqueio após falhas não explícito; tema diferente da referência visual; teste Room em memória não comprova reabertura em disco.

Na versão mais recente, revisar proteção de PIN/senha: um hash rápido SHA-256, mesmo com sal, não é KDF adequada para credenciais de baixa entropia; se confirmado, corrigir com KDF de custo adequado, sal aleatório, comparação segura, estratégia de migração e limitação de tentativas. Não afirmar que a versão atual tem determinado defeito sem localizar o código correspondente. Não usar dados reais.

## Matriz de aceite

| Teste | CA | Cenário |
| --- | --- | --- |
| T01 | CA01 | Acesso correto; rejeitar credencial vazia/incorreta e usuário inativo. |
| T02 | CA10 | Após logout/reinício, impedir retorno às telas protegidas. |
| T03 | CA02 | Pesquisar placa/modelo, ausência de resultado, selecionar elegível e conferir detalhes; rejeitar inativo. |
| T04 | CA02 | Fechar e reabrir o aplicativo/banco em disco; recuperar catálogo após autenticar, sem alteração de disponibilidade. |
| T05 | CA08/09 | Tela reduzida e outra dimensão; rolagem, teclado, fontes ampliadas, rótulos e toque. |
| T06 | CA11 | Verificar derivação, sal, armazenamento, logs, controle de sessão, bloqueio e políticas de backup. |
| T07 | CA14 | Inspecionar manifesto mesclado/APK e coleta de dados; ausência de permissões não necessárias. |
| T08 | CA01/02 | assembleDebug, testDebugUnitTest, lintDebug e connectedDebugAndroidTest; registrar resultados e SHA. |

Estado nesta revisão: inspeção estática realizada sobre 65262fa; compilação, teste automatizado e emulador não reexecutados, pois ambiente indisponível. Os resultados de execução mais recente precisam ser reconciliados com o SHA efetivo e os relatórios originais. Cards e fontes existentes permanecem intactos. Script scripts/verify-sprint01.sh preparado para a verificação no ambiente Android; ainda não executado.

## Próxima ação
Reconciliar branch e histórico local com a remota, sem force push nem substituir a main; revisar alterações não versionadas antes de publicar uma branch de trabalho própria. Confirmar SHA efetivo, execução Gradle/SDK, relatórios e dispositivo. Rodar o script no código atual, conferir cenários manuais e corrigir somente as lacunas verificadas. Não marcar o aceite integral apenas porque o script retornou zero.

## Sprint 02
Após consolidação do primeiro incremento: RF03 (quilometragem inteira não negativa e não regressiva, vinculada ao usuário, veículo e data/hora; CA03/CA12) e RF04 (checklist completo, observação em Atenção/Problema, gravação transacional; CA04/CA12). Validar os itens e regras operacionais, preservar persistência e testar migração Room. Não antecipar integrações ou as demais funcionalidades.
