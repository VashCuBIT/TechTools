# Roteiro de testes

Execute os comandos na raiz do projeto, com o SDK e o JDK configurados conforme o [README](../README.md).

## Testes automatizados

**Windows · PowerShell**

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
adb devices -l
.\gradlew.bat :app:connectedDebugAndroidTest
```

**macOS ou Linux · Terminal**

```bash
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
adb devices -l
./gradlew :app:connectedDebugAndroidTest
```

O primeiro comando roda na máquina de desenvolvimento. Para o último, deixe um emulador aberto ou conecte um celular autorizado. Prefira um dispositivo de teste: a suíte altera e restaura a calibração do app e exercita o flash. O teste dos pulsos Morse pode ser pulado quando o flash está indisponível. Confira a contagem de testes ignorados no relatório.

| Relatório | Caminho após a execução |
|---|---|
| Testes JVM | `app/build/reports/tests/testDebugUnitTest/index.html` |
| Android Lint | `app/build/reports/lint-results-debug.html` |
| Testes no dispositivo | `app/build/reports/androidTests/connected/debug/index.html` |

Os testes JVM cobrem geometria do nível, fórmulas elétricas e codificação Morse. Os testes no dispositivo cobrem navegação e filtros, recriação de telas, calibração persistente, entradas da calculadora, prévia Morse e controle do flash.

## Demonstração das oito ferramentas

Registre a data, o modelo, a versão do Android e o resultado observado. Ao testar no emulador, identifique os dados simulados. A tabela descreve resultados esperados para orientar a execução.

| Ferramenta | Procedimento | Resultado esperado |
|---|---|---|
| Nível | Deite o celular com a tela para cima, aguarde estabilizar e calibre. Depois apoie cada borda longa e uma curta sobre a mesma superfície horizontal. | A bolha usa o zero calibrado. O modo de borda identifica **BORDA LONGA** ou **BORDA CURTA** e indica aproximadamente 0° na horizontal. |
| Bússola | Com a tela para cima, gire o aparelho longe de metais e ímãs. | O rumo em graus e a direção cardinal acompanham o giro. Para avaliar o desvio, compare com uma bússola física. |
| Ruído | Autorize o microfone. Compare silêncio e fala mantendo o aparelho no mesmo lugar. | A leitura em dBFS sobe com a fala. A escala é relativa ao limite digital do microfone. |
| Redes | Em uma rede ativa, toque em **Medir conexão**. Repita e cancele durante a medição. | Primeiro aparecem latência e jitter quando há amostras suficientes. Depois os medidores de download e upload variam em Mbps. O teste tem limite global de 15 s. Após o cancelamento, é possível iniciar outro. |
| GPS | Em local aberto, conceda localização precisa e solicite a posição. Teste também com a permissão negada. | Com posição disponível, aparecem coordenadas, fonte, precisão e marcador no mapa. Com a permissão negada, a tela apresenta a opção de autorizar. |
| Fotografias | Capture uma foto, volte ao app, abra os registros e toque na miniatura. | O álbum mostra a miniatura com data e permite abrir a foto ampliada. |
| Lanterna | Digite **SOS**, confira a prévia e transmita. Repita e interrompa pelo botão ou saindo da tela. | A prévia mostra `... --- ...`. O flash emite três pulsos curtos, três longos e três curtos. A interrupção encerra os pulsos. |
| Calculadora | Em **Consumo**, informe 1.500 W, 0,5 hora/dia, 30 dias e R$ 0,80/kWh. Em **Resistores**, use 150 Ω e 300 Ω. | O consumo é 22,5 kWh e o custo é R$ 18,00. A resistência equivalente é 450 Ω em série e 100 Ω em paralelo. |

Para investigar o nível em um AVD, use **Extended controls → Virtual sensors → Device Pose**. Confira também a restauração do zero, a troca entre retrato e paisagem e a retomada após bloquear a tela. Para a checagem de acessibilidade, percorra o catálogo e os controles com TalkBack e fonte ampliada. Compare as verificações executadas com o [registro de validação](VALIDATION.md).
