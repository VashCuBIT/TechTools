# TechTools — Smart Utility Kit

Aplicativo Android nativo em Java e XML que reúne oito ferramentas de medição, diagnóstico e utilidades. Projeto individual de **Programação 3**, versão **0.1.0**, para entrega pelo GitHub em **05/12/2026**.

<img src="docs/screenshots/dashboard.png" alt="Menu do TechTools com filtros e as oito ferramentas" width="300">

## Executar no Windows, macOS ou Linux

O computador compila o projeto e pode hospedar um emulador. O TechTools roda em Android 8.0 ou superior, no emulador ou em um celular. As etapas pelo Android Studio são comuns aos três sistemas. [Instalação e requisitos do Android Studio](https://developer.android.com/studio/install).

1. Instale o Git e o Android Studio. No terminal, clone o repositório e entre na pasta criada.

   ```bash
   git clone https://github.com/VashCuBIT/TechTools.git
   cd TechTools
   ```

2. No Android Studio, escolha **Open** e selecione a pasta que contém `settings.gradle.kts`. No **SDK Manager**, instale **Android SDK Platform 35**, **Android SDK Build-Tools 35.0.0** e **Android SDK Platform-Tools**. Para usar um emulador, instale também **Android Emulator** e crie um dispositivo no **Device Manager**. O app requer Android 8.0 (API 26) ou superior.
3. Em **Settings → Build, Execution, Deployment → Build Tools → Gradle**, selecione um JDK 17 ou 21 para o Gradle. O código usa Java 17. O Gradle Wrapper 8.11.1 e o Android Gradle Plugin 8.9.2 já estão definidos no projeto.
4. Execute **Sync Project with Gradle Files**. O primeiro build precisa de internet para baixar o Gradle e as dependências. Se o Studio pedir o caminho do SDK, use o indicado em **SDK Manager → Android SDK Location**. O Android Studio grava esse caminho em `local.properties` na raiz. Ao trocar de computador, deixe o Studio configurar o SDK local.
5. Inicie o emulador ou conecte um celular conforme as instruções abaixo. Escolha **app**, selecione o dispositivo e pressione **Run ▶**.

## Compilar pelo terminal

Use o **Gradle Wrapper** incluído no repositório. Os exemplos abaixo configuram a sessão atual do terminal. Se o Studio ou o SDK estiverem instalados em outra pasta, ajuste os caminhos. Use a pasta do SDK indicada no SDK Manager. [Variáveis de ambiente do Android](https://developer.android.com/tools/variables).

**Windows · PowerShell**

```powershell
$env:JAVA_HOME = "$env:ProgramFiles\Android\Android Studio\jbr"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:Path = "$env:JAVA_HOME\bin;$env:ANDROID_HOME\platform-tools;$env:Path"
.\gradlew.bat --version
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

**macOS · Terminal (zsh ou bash)**

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
export ANDROID_HOME="$HOME/Library/Android/sdk"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH"
./gradlew --version
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

**Linux · bash** (exemplo para o Studio instalado em `/opt/android-studio`)

```bash
export JAVA_HOME="/opt/android-studio/jbr"
export ANDROID_HOME="$HOME/Android/Sdk"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH"
./gradlew --version
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Execute os comandos na pasta que contém `settings.gradle.kts`. Nos três sistemas, o APK de demonstração é gerado em **`app/build/outputs/apk/debug/app-debug.apk`**. No macOS e no Linux, se o projeto foi transferido por ZIP e o terminal indicar permissão negada, execute `chmod +x gradlew`.

### Instalar no celular

Ative **Opções do desenvolvedor → Depuração USB** no celular, conecte um cabo USB de dados e desbloqueie a tela. Aceite a autorização de depuração e confirme que o aparelho aparece com o estado `device`.

| Ação | Windows (PowerShell) | macOS ou Linux |
|---|---|---|
| Verificar o aparelho | `adb devices -l` | `adb devices -l` |
| Instalar no aparelho | `.\gradlew.bat :app:installDebug` | `./gradlew :app:installDebug` |

Abra **TechTools** na lista de aplicativos. Se aparecer `unauthorized`, desbloqueie o aparelho e aceite a solicitação de depuração. Para executar os testes de interface, use um emulador ou dispositivo de testes e siga o [roteiro de validação](docs/TESTING.md).

## O que experimentar

| Ferramenta | Como usar |
|---|---|
| Nível digital | Com a tela para cima, observe a bolha e calibre sobre uma superfície de referência. Apoie o aparelho na borda curta ou longa para medir a inclinação dessa borda. |
| Bússola | Mantenha a tela para cima e gire o aparelho. O mostrador indica o rumo em graus em relação ao norte magnético. |
| Monitor de ruído | Autorize o microfone e compare o sinal em silêncio e durante a fala. A escala em dBFS representa o nível digital relativo do microfone. |
| Diagnóstico de redes | Toque em **Medir conexão**. O app mede latência e jitter e depois acompanha download e upload em rodadas. O teste dura até 15 s e pode usar até 7,5 MB com a Cloudflare. |
| Localização GPS | Autorize a localização. Confira as coordenadas, a fonte, a precisão estimada e a posição no mapa. O carregamento de novas áreas do mapa usa internet. |
| Registro fotográfico | Tire uma foto com a câmera do sistema. Abra os registros para ver miniaturas e datas ou toque em uma foto para ampliá-la. O álbum fica no armazenamento privado do app. |
| Lanterna | Ligue o flash continuamente ou digite uma mensagem em código Morse. Experimente `SOS` e use **Parar transmissão** para interromper. |
| Calculadora elétrica | Alterne entre circuito, consumo e resistores. Em **Consumo**, 1.500 W por 0,5 hora ao dia durante 30 dias resultam em 22,5 kWh. Com tarifa de R$ 0,80/kWh, o custo estimado é R$ 18,00. |

A disponibilidade de sensores, câmera e flash varia por aparelho. A precisão física das medições exige comparação com uma referência real.

## Documentação

- [Arquitetura](docs/ARCHITECTURE.md) — navegação, sensores, armazenamento e serviços externos.
- [Roteiro de testes](docs/TESTING.md) — comandos e resultados esperados por ferramenta.
- [Evidências de validação](docs/VALIDATION.md) — ambiente, resultados automatizados e verificações pendentes em hardware.
