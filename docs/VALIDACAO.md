# Validação da entrega inicial

Executada em 26/09/2026 (America/Sao_Paulo), macOS arm64.

## Ambiente

Workspace original continha somente planejamento. JDK e Android SDK não estavam instalados. Foram baixados em `/tmp/frotamax-tools`: Temurin JDK 17.0.20.1, Gradle 8.9, Android SDK 35, Build Tools 34.0.0 e platform-tools. Sem instalação global. O wrapper oficial foi gerado com checksum SHA-256 da distribuição.

## Comando executado

```sh
JAVA_HOME=/tmp/frotamax-tools/jdk-17.0.20.1+1/Contents/Home \
GRADLE_USER_HOME=/tmp/frotamax-tools/gradle-home \
./gradlew assembleDebug testDebugUnitTest lintDebug
```

Resultado final: **BUILD SUCCESSFUL**, 57 tarefas (16 executadas, 41 atualizadas), 5 segundos na execução incremental final.

- APK debug gerado: `app/build/outputs/apk/debug/app-debug.apk` (aproximadamente 7,3 MB).
- 8 testes executados, 0 falhas, 0 erros, 0 ignorados: 5 de validações e 3 de integração Room via Robolectric/API 28.
- Room/KSP gerou `app/schemas/br.com.frotamax.mobile.data.local.database.FrotaDatabase/1.json`.
- Lint: 0 erros, 10 avisos de versões de bibliotecas mais recentes. Mantidas versões fixadas e compiladas em conjunto; avisos não foram suprimidos.
- `git diff --check`: passou.

A primeira execução de lint detectou atributo de barra de navegação disponível somente em API 27. Corrigido com WindowInsetsControllerCompat. Corrigidos também avisos de localização do bitmap, recursos sem uso e regras de backup. A execução final incluiu novamente build, testes e lint.

O relatório de lint foi regenerado com `./gradlew lintDebug --rerun-tasks` para descartar resultados anteriores em cache: BUILD SUCCESSFUL, 31 tarefas executadas, 6 segundos.

## Evidências locais

- `app/build/reports/tests/testDebugUnitTest/index.html`
- `app/build/test-results/testDebugUnitTest/TEST-*.xml`
- `app/build/reports/lint-results-debug.html`

Esses relatórios e o APK são artefatos gerados, ignorados pelo Git.

## Limitações

`adb devices` executado: nenhum dispositivo conectado. Não há emulador instalado. Não foram executados testes instrumentados, inspeção visual, TalkBack, gestos ou ensaio manual do fluxo. A revisão estática da UI corrigiu seleção repetida, retenção da conclusão durante rotação, concorrência na seleção e insets de recorte. Não equivale a teste visual ou em aparelho.

Próximo passo: instalar o APK em um Android API 26+ e verificar login com `motorista.demo`, busca, seleção, troca pelo mesmo veículo, rotação, teclado, voltar e sair. Registros operacionais continuam fora desta entrega.
