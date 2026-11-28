# Android — Sprint 01

Código inicial preparado na retomada de 28/11/2026. Não contém registros operacionais das próximas sprints. Compile e teste antes de declarar RF01/RF02 atendidos.

## Ambiente
JDK 17, Android SDK 34, Gradle 8.7, Android Gradle Plugin 8.5.2. No Android Studio abrir a raiz do repositório e selecionar Gradle 8.7. O wrapper ainda não foi gerado; com Gradle instalado, rodar `gradle wrapper --gradle-version 8.7` e versionar o wrapper oficial resultante. Não incluir local.properties.

## Verificação
```sh
gradle :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
gradle :app:connectedDebugAndroidTest
```
No primeiro início do build debug, preparar demonstração com senha escolhida pelo responsável (não registrar a senha no Git), entrar como demo.operador. Conta demo.inativo deve ser rejeitada. Testar busca/seleção, logout, botão voltar, reinício e navegação com duas dimensões de tela. Verificar manifesto sem permissões adicionais e base local contendo apenas dados fictícios. APK de debug não é produto de produção. O build release não disponibiliza configuração de conta demo.

O ambiente desta atualização não tinha SDK/Gradle/ADB; somente revisão de arquivos e análise XML foram executadas. Testes automatizados foram escritos, não executados.
