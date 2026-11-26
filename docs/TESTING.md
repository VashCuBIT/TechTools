# Roteiro de validação

## Automação

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
# Com um único emulador ou dispositivo autorizado:
.\gradlew.bat :app:connectedDebugAndroidTest
```

Testes JVM verificam ângulos conhecidos, inclinação diagonal, valores inválidos, independência da magnitude, rotação do display e tolerância de nivelamento. Testes instrumentados verificam entrada no nível, recriação da Activity, restauração do zero, retorno ao dashboard, identificação de módulo planejado e persistência da calibração isolada por fonte. Esses testes restauram a calibração do app ao padrão.

Relatórios: `app/build/reports/tests/testDebugUnitTest/index.html`, `app/build/reports/lint-results-debug.html` e `app/build/reports/androidTests/connected/debug/index.html`. A suíte utiliza AndroidX Test JUnit 1.3.0 e Espresso 3.7.0; a atualização evita a chamada reflexiva antiga a `InputManager.getInstance` durante a injeção de toques. Referência: [notas do AndroidX Test](https://developer.android.com/jetpack/androidx/releases/test).

## Matriz manual em dispositivo físico

Registre modelo, versão do Android, fonte mostrada no rodapé, data e resultado. Estes testes não estão automaticamente concluídos por uma compilação ou emulação bem-sucedida.

| Cenário | Resultado esperado |
| --- | --- |
| Abrir o nível sobre superfície plana | Valores finitos e status estável; bolha próxima ao centro após calibrar |
| Inclinar um eixo a aproximadamente 30° | Eixo correspondente muda; comparação com referência física |
| Alterar rapidamente a inclinação | Status pede estabilização e calibração fica indisponível |
| Calibrar imóvel, afastar e voltar | Zero na referência, valores alterados fora dela |
| Fechar e reabrir o app | Referência preservada para o mesmo sensor |
| Restaurar zero | Offsets removidos e indicação de referência padrão |
| Girar retrato/paisagem | Eixos acompanham a tela; referência persiste |
| Tela para baixo | Aviso específico, sem status nivelado nem calibração |
| Borda vertical | Ângulos finitos, sem travamento |
| Voltar ao dashboard / apertar Home / bloquear tela | Coleta de sensores encerrada; retomada ao voltar ao nível |
| Sem giroscópio | Gravidade ou acelerômetro permite medir, sem exigir giroscópio |
| Sem nenhum sensor compatível | Mensagem explícita e calibração desativada |
| Sensor sem eventos | Tentativa da próxima fonte; ao esgotar, aviso e nenhum valor fictício |
| Fonte grande / TalkBack / paisagem | Conteúdo alcançável por rolagem; botões e valores identificáveis |

Para testar ausência de hardware use um AVD dedicado com acelerômetro/giroscópio desabilitados; desligar apenas um pode manter fontes virtuais disponíveis. Para verificar consumo, observe a seção do app em `adb shell dumpsys sensorservice` enquanto abre e sai do instrumento. O aparelho deve ficar parado para aferições; aceleração linear e vibração afetam especialmente o fallback por acelerômetro.

## Critério do próximo marco

Antes de adicionar a bússola, validar este roteiro em pelo menos um celular físico e registrar divergências de estabilidade/sinal/calibração. Nenhum resultado de emulador atesta precisão física.
