# Validação em 25/11/2026

Ambiente: Windows, JBR/JDK 17.0.14, Gradle Wrapper 8.11.1, Android Gradle Plugin 8.9.2, SDK Platform 35 e Build-Tools 35.0.0. O SDK e o cache de validação ficaram em `work/` fora do repositório. `local.properties` permanece local e ignorado pelo Git.

| Verificação | Resultado |
| --- | --- |
| `:app:assembleDebug` | Aprovado; APK de desenvolvimento gerado |
| `:app:testDebugUnitTest` | 9 testes, zero falhas |
| `:app:connectedDebugAndroidTest` | 3 testes, zero falhas; Pixel 10 virtual com Android 17/API 37 |
| `:app:lintDebug` | Zero erros; 5 avisos de versões mais recentes de dependências |
| `git diff --check` | Sem problemas de whitespace |
| Revisão visual | Dashboard e nível inspecionados no emulador; capturas em `screenshots/` |
| Gravidade simulada `(0, 0, 9.81)` | Eixos aproximadamente zero, estado nivelado, botão de calibração habilitado |
| Gravidade simulada `(4.905, 0, 8.495709)` | X = 30,0°, Y = 0,0°, estado inclinado estável |
| Calibrar na posição simulada de 30° | Eixos aproximadamente zero, estado nivelado e referência salva |

Os avisos de dependências foram mantidos visíveis: este marco fixa versões compatíveis com SDK 35, sem exigir migração de toda a base. A última alteração no manifesto apenas explicitou `fullBackupContent=false` para versões antigas; após ela foram repetidos build e lint. Não houve alteração na lógica depois dos testes instrumentados aprovados.

APK entregue: `TechTools-0.1.0-debug.apk` (na pasta `outputs`, junto ao projeto). SHA-256:

```text
8a25e4d1c4b8fd00eb5a2f041a1f703aeb0e8ae4a0772279dae474eed4e4f5d1
```

## Pendências de validação

- Nenhum celular físico estava conectado; precisão, ruído, efeito da capa e estabilidade em sensores reais ainda não foram aferidos.
- Ausência total de sensor, falha de registro e esgotamento por timeout têm tratamento implementado, mas ainda não foram provocados em hardware/AVD sem sensores.
- O build suporta API 26; a execução em Android 8.0 ainda precisa de um aparelho ou imagem específica. O lint conferiu incompatibilidades de API conhecidas.
- Fontes ampliadas e TalkBack ainda precisam de conferência manual dedicada.

O projeto contém commits locais na branch `main`, sem remote configurado e sem publicação no GitHub.
