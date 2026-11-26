# TechTools — Smart Utility Kit

Aplicativo Android nativo para o projeto individual de **Programação 3**, com entrega prevista em **05/12/2026 via GitHub**. Primeiro marco: dashboard modular e nível digital/inclinômetro. Repositório local; publicação remota depende de autorização do autor.

## Implementado

- Java, XML, Material Design 3 e View Binding; package `com.techtools.app`.
- Tema Dark Industrial: fundo `#0B1220`, superfície `#132334`, azul-ciano `#38BDF8`, texto `#F0F6FF`, verde de nivelamento `#39DFAE`.
- Dashboard com oito ferramentas; nível funcional e sete destinos claramente identificados como planejados.
- Inclinação em dois eixos, instrumento desenhado em Canvas, indicação de estabilidade e tolerância de 1° por eixo.
- Seleção de sensores em tempo de execução, filtro, calibração persistente, restauração de zero, tratamento de sensor ausente ou sem eventos.
- Sensores desligados ao sair do instrumento ou colocar o app em segundo plano. Nenhuma permissão sensível é necessária nesta etapa.

## Abrir no Android Studio

1. Use **Open** e selecione a pasta `techtools-android` que contém `settings.gradle.kts`.
2. Em **Settings > Build, Execution, Deployment > Build Tools > Gradle**, selecione um **Gradle JDK 17**. O código é Java; os arquivos `.kts` configuram apenas o build.
3. Em **SDK Manager**, instale **Android SDK Platform 35**, **Build-Tools 35.0.0**, **Platform-Tools** e, para emulação, **Android Emulator** e uma imagem de sistema API 26 ou superior.
4. O arquivo `local.properties` desta máquina aponta para um SDK de validação dentro de `work/sdk`. Em outra máquina, substitua `sdk.dir` pelo SDK mostrado no Android Studio ou remova somente esse arquivo para o Studio recriá-lo. Ele não é versionado.
5. Faça **Sync Project with Gradle Files**. A primeira sincronização precisa de internet para baixar dependências do Google e Maven Central.
6. Selecione a configuração **app**, escolha o dispositivo e pressione **Run ▶**.

Versões fixadas: **AGP 8.9.2**, **Gradle Wrapper 8.11.1**, **JDK 17**, **compile/target SDK 35**, **min SDK 26 (Android 8.0)**. Não é necessário instalar Gradle globalmente. Preserve essas versões durante o primeiro marco; atualizações podem ser tratadas separadamente.

## Compilar e testar pelo terminal

PowerShell, dentro da pasta do projeto:

```powershell
# Ajuste para o JDK 17 instalado na sua máquina.
$env:JAVA_HOME = 'C:\caminho\para\jdk-17'
.\gradlew.bat --version
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest
```

O último comando exige um emulador aberto ou celular autorizado. Linux/macOS: `chmod +x gradlew` e substitua `.\gradlew.bat` por `./gradlew`. Resultado: `app/build/outputs/apk/debug/app-debug.apk`. É um APK de desenvolvimento, assinado com chave de debug, adequado para testes locais.

## Testar em celular físico

1. Use um aparelho Android 8.0 ou superior. Ative **Opções do desenvolvedor > Depuração USB**.
2. Conecte por um cabo USB de dados e aceite no celular a autorização de depuração. No Windows, alguns fabricantes exigem driver USB próprio.
3. Selecione o aparelho no Android Studio e pressione **Run**. Alternativa, com `adb` do SDK no PATH:

```powershell
adb devices -l
.\gradlew.bat :app:installDebug
```

4. Abra **Nível digital**, apoie o aparelho com a tela voltada para cima e aguarde estabilizar. Incline para os lados e para frente/trás; confira a resposta dos dois eixos.
5. Em uma superfície de referência estável, toque em **Calibrar referência**. A posição atual passa a ser zero relativo. Reabra o app para confirmar a persistência; **Restaurar zero** remove as referências salvas.
6. Execute o roteiro em [docs/TESTING.md](docs/TESTING.md), registrando modelo, versão Android e sensor escolhido. Capas salientes e o conjunto de câmeras podem impedir contato plano; considere isso ao comparar com um nível físico.

No emulador, **Extended controls > Virtual sensors > Device Pose** permite variar a orientação. Isso valida a resposta a dados simulados, mas não determina a precisão dos sensores reais.

## Organização e extensão

```text
app/src/main/java/com/techtools/app/
  MainActivity.java             Navegação e barras do sistema
  ui/dashboard/                 Catálogo e destinos planejados
  ui/inclinometer/              Fragment + ViewModel
  sensors/                      SensorManager e matemática pura
  data/model/                   Estado de leitura e catálogo
  data/repository/              Persistência da calibração
  components/                   Instrumento Canvas reutilizável
```

MVVM simplificada: a View observa `LiveData` do `LevelViewModel`; o repositório gerencia sensores e emite estados imutáveis. `CalibrationStore` encapsula `SharedPreferences`. A geometria independe de Android e tem testes JVM. Os módulos são pacotes lógicos dentro de `:app`, sem dividir prematuramente o build em vários módulos Gradle.

Para acrescentar uma ferramenta, implemente seu Fragment/ViewModel/repositório, adicione recursos XML e altere o destino correspondente em `MainActivity.openModule()`. Atualize também o resumo de disponibilidade do dashboard. Consulte [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Entrega e próximos passos

| Período sugerido | Marco |
| --- | --- |
| 25–26/11 | Validar esta fundação em aparelho físico e ajustar estabilidade/calibração |
| 27–28/11 | Bússola e monitor de ruído; microfone com permissão em tempo de execução |
| 29–30/11 | Diagnóstico de redes e GPS; estados offline e permissões |
| 01–02/12 | Registro fotográfico, lanterna e calculadora elétrica |
| 03/12 | Integração e diagnóstico dos sensores disponíveis |
| 04/12 | Testes de regressão, screenshots, README e preparação da entrega |
| 05/12 | Revisão final e entrega pelo GitHub após autorização |

As sete ferramentas futuras ainda não foram implementadas. O cronograma é uma proposta e deve ser ajustado após a validação do primeiro módulo.

Git já foi iniciado com branch `main` e commits locais. Use `git log --oneline` e `git status` para inspecionar. Não há remote configurado. Antes da publicação, crie um repositório vazio no GitHub, revise os arquivos e somente então execute `git remote add origin <URL_DO_REPOSITORIO>` e `git push -u origin main`. Não versione `local.properties`, chaves de assinatura ou pastas de build.

## Referências técnicas

- [Compatibilidade do Android Gradle Plugin 8.9](https://developer.android.com/build/releases/agp-8-9-0-release-notes).
- [Visão geral e ciclo de vida dos sensores Android](https://developer.android.com/develop/sensors-and-location/sensors/sensors_overview).
- [Sensores de movimento e vetores de rotação](https://developer.android.com/develop/sensors-and-location/sensors/sensors_motion).

Medições são estimativas para apoio técnico; a calibração define uma referência relativa, sem certificação metrológica.

## Evidências do primeiro marco

Consulte [docs/VALIDATION.md](docs/VALIDATION.md) para o resultado da compilação e dos testes. Capturas reais do aplicativo no emulador: [dashboard](docs/screenshots/dashboard.png) e [nível digital](docs/screenshots/level.png). Os valores dessas capturas vêm de sensores simulados.
