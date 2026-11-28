# Sprint 01 — retomada em 28/11/2026

Período acadêmico: 28/09 a 11/10/2026. Registro atual posterior ao prazo oficial.

Objetivo: preparar incremento executável de identificação de usuário e veículo com Room local. Atividades MOB-S1-01 a MOB-S1-06. Meta de código: acesso com credencial local protegida, seleção de veículo, logout e testes positivos/negativos.

## Registro de evidências
| Verificação | Resultado observado |
|---|---|
| Git inicial | f2437ff, documentação e estrutura, sem aplicativo |
| Trello | cards Mobile priorizados na coluna A Fazer e rastreados a issues |
| Ambiente | Java disponível neste ambiente; SDK Android, Gradle e emulador não detectados |
| Build/execução | Pendente de ambiente Android |
| Validação com Frotas | Pendente |
| Acesso da docente | Não confirmado |

Não preencher resultados com exemplos do template. Registrar data, commit, dispositivo, procedimento, resultado, evidência e situação quando executado.

## Incremento de código
Estrutura Gradle, manifesto sem permissões, Room (usuário e veículo), derivação de senha PBKDF2 com salt aleatório, sessão em memória, provisionamento explícito de conta fictícia no build debug, telas de acesso, busca, seleção, detalhe e logout. Testes unitários e instrumentados foram preparados. Verificação local: quatro arquivos XML analisados sem erro de sintaxe; compilação Android, testes e execução não realizados por indisponibilidade de SDK, Gradle e emulador. Critérios permanecem pendentes.
