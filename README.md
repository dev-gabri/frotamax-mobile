# Frota Max Mobile

Aplicativo Android nativo para colaboradores e motoristas registrarem operações da frota. Projeto de Programação Mobile Aplicada · Gabriel Pedro Neto França · ADS · UniEVANGÉLICA · 2026/2.

## Entrega atual

Acesso local → início → busca e seleção de veículo → início com veículo selecionado.

### Acesso (Sprint 01)

- Usuários fictícios preparados na primeira abertura (seed idempotente): `motorista.demo` (PIN 1234) e `colaborador.demo` (PIN 4321). `inativo.demo` existe para demonstrar o bloqueio de usuário inativo.
- O PIN é armazenado apenas como resumo SHA-256 com sal por usuário; a comparação é feita em tempo constante.
- Cinco tentativas inválidas bloqueiam novas tentativas por 30 segundos.
- A sessão vive em memória: termina ao tocar em **Sair** ou ao encerrar o processo do aplicativo. A seleção de veículo não reserva o veículo nem altera sua situação.

### Quilometragem e checklist (Sprint 02)

- **Quilometragem (RF03):** a leitura deve ser inteira, ≥ 0 e não pode ser menor que a última conhecida (maior valor entre o cadastro do veículo e os registros já feitos — mesma regra do Frota Max Web). Saltos acima de 1.000 km pedem confirmação.
- **Checklist (RF04):** 8 itens obrigatórios (pneus e estepe; iluminação e sinalização; freios; níveis de óleo e água; lataria, vidros e retrovisores; limpeza; documentos; equipamentos obrigatórios), cada um com OK, Atenção ou Problema. Atenção/Problema exige observação. O checklist recebe a situação "Sem pendências" ou "Com pendências" e é gravado com os itens em uma única transação.
- Itens e limites são a versão inicial e devem ser confirmados pelo Departamento de Frotas.

### Ocorrências, histórico e exportação (Sprint 03)

- **Ocorrência (RF05):** tipo obrigatório (avaria, pane, acidente, pneu, limpeza, documentação, outros) e descrição de 10 a 500 caracteres.
- **Histórico:** registros do veículo selecionado, do mais recente ao mais antigo, com data, usuário e pendências do checklist.
- **Exportação CSV:** gera `frotamax-registros-AAAAMMDD-HHMM.csv` (separador `;`, UTF-8 com BOM, fórmulas neutralizadas) na pasta temporária do aplicativo e abre o compartilhamento do Android. É assim que o Departamento de Frotas consulta os registros feitos no aparelho, sem servidor. O arquivo não contém PIN nem identificadores de acesso.

### Testes em emulador e ajustes (Sprint 04)

- Roteiro automatizado no emulador com a tela do Galaxy A11 (720 × 1560, 280 dpi): 27 capturas cobrindo acesso, veículo, quilometragem, checklist, ocorrência, histórico, exportação, reabertura e encerramento de sessão.
- Defeitos encontrados e corrigidos: avisos de validação que continuavam visíveis depois de corrigido o campo (checklist, tipo e descrição da ocorrência, quilometragem e acesso) e erro de identificador exibido no campo do PIN. Quilometragem do histórico com separador de milhar.
- Versão 1.0.0 (versionCode 2).

Não há autenticação corporativa. A interface `Autenticacao` permite substituí-la quando a instituição definir o método oficial. Não há tokens, permissões de rede nem backend.

## Executar

1. Instale Android Studio e JDK 17.
2. Instale Android SDK Platform 35 e Build Tools 34.0.0 pelo SDK Manager.
3. Abra a raiz deste repositório no Android Studio e sincronize o Gradle.
4. Configure um emulador/dispositivo Android 8.0 (API 26) ou superior e execute `app`.

Pelo terminal, configure `JAVA_HOME` para o JDK 17 e `ANDROID_HOME` para o SDK (ou `sdk.dir` em `local.properties`, ignorado pelo Git):

```sh
./gradlew assembleDebug
./gradlew testDebugUnitTest lintDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`.

O ambiente desta entrega usa ferramentas temporárias em `/tmp/frotamax-tools`; para uso permanente, configure o SDK/JDK próprios. O `local.properties` temporário não deve ser versionado. As dependências são baixadas na primeira execução.

## Arquitetura e estrutura

UI (Fragments XML + ViewModel/StateFlow) → Repository → DAO → Room/SQLite. As telas não acessam DAO nem banco. A inicialização ocorre na primeira tentativa válida de login, em transação, sem duplicar dados.

```text
app/src/main/java/br/com/frotamax/mobile/
├── FrotaApplication.kt
├── ui/ (MainActivity, FrotaViewModel)
│   ├── login/
│   ├── home/
│   ├── vehicle/
│   ├── mileage/     # reservado
│   ├── checklist/   # reservado
│   └── occurrence/  # reservado
├── domain/
│   ├── model/       # contrato de autenticação
│   └── validation/
└── data/
    ├── repository/
    └── local/
        ├── database/
        ├── dao/
        └── entity/
app/src/main/res/     # layouts, textos, tema e marca
app/src/test/         # validações e integração Room
app/schemas/          # schema Room versionado
```

Banco versão 1: Usuario, Veiculo, RegistroQuilometragem, Checklist, ItemChecklist e Ocorrencia. Placa e identificador de acesso únicos; chaves estrangeiras indexadas. Exclusão de usuário/veículo com registros é restrita; itens dependentes acompanham exclusão de checklist. Checklist e itens têm gravação transacional. Datas são epoch milliseconds; quilometragem é um inteiro Long. Sem migração destrutiva: futuras versões exigem migrations e testes.

## Dependências

Gradle 8.9, Android Gradle Plugin 8.7.3, Kotlin 1.9.25, KSP 1.9.25-1.0.20, Room 2.6.1, Material Components 1.12.0, AppCompat 1.7.0, Core 1.15.0, Fragment 1.8.5, Lifecycle 2.8.7. Testes com JUnit 4.13.2, Robolectric 4.14.1, AndroidX Test Core 1.6.1 e Coroutines Test 1.9.0. Sem Compose ou framework de injeção de dependências.

## Testes e limitações

Testes cobrem campos obrigatórios, números inválidos/overflow, veículo obrigatório, seed idempotente, login fictício, consultas, registros relacionados e integridade referencial. Consulte `docs/VALIDACAO.md` para os resultados efetivamente executados.

A interface segue as referências fornecidas, com marca azul/verde, tema claro, layout rolável e tratamento de insets/teclado. Tema escuro ainda não implementado. Não foi validada visualmente em dispositivo nesta entrega.

## Fora do escopo

Ficam fora desta entrega: GPS, mapas, push, fotos, abastecimento, manutenção operacional, reservas, APIs, sincronização e integrações externas. Regras corporativas e autenticação real precisam ser definidas antes do uso em produção.

Os documentos em `docs/BACKLOG.md` e `docs/PLANEJAMENTO.md` preservam o planejamento anterior; o escopo implementado é o descrito neste README. Nenhum commit ou publicação remota foi realizado.
