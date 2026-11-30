# Interface FrotaMax
Referência: imagens fornecidas pelo usuário. Modo de uso: operação em smartphone.
Android Views com Material 3, Roboto do sistema, azul #1E3B5B, verde #367A42 e fundo #F6F8FA.
A tela de login usa a marca original e identifica os dados fictícios. Não há campo de senha sem autenticação real.
Início destaca o veículo selecionado; a lista permite busca e seleção. Sem abas ou ações que não funcionam.
Layouts roláveis, alvos mínimos de 48dp, tamanhos de texto em sp e insets de sistema/teclado.
Tema claro nesta entrega, seguindo a referência. Tema escuro e inspeção visual em dispositivo ainda precisam de validação.

Revisão de código: o fluxo de seleção mantém estado de operação no ViewModel, bloqueia consultas concorrentes e sinaliza conclusão mesmo ao escolher novamente o veículo atual. A conclusão permanece disponível após recriação da view por mudança de configuração. O cálculo de insets inclui barras do sistema, teclado e recorte da tela.
Limites da evidência: revisão estática de Kotlin e XML; sem emulador ou dispositivo conectado e sem capturas atuais. Aparência, TalkBack, escala de fonte, teclado e gestos precisam de verificação em Android. Esta revisão não certifica resultado visual nem execução; o detector web não se aplica ao aplicativo nativo.
