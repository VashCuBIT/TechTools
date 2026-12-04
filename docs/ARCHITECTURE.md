# Arquitetura do TechTools

O aplicativo usa um módulo Gradle, `:app`, com o pacote `com.techtools.app`. A interface combina layouts XML, Material 3, View Binding e componentes desenhados em Canvas. O diretório [imagens](../imagens/) é registrado como fonte de recursos Android e contém os ícones, o ícone adaptativo e a imagem WebP do catálogo.

## Navegação e responsabilidades

`MainActivity` hospeda os fragments. `DashboardFragment` cria os cartões a partir de `ToolModule`, preserva o filtro ativo e encaminha a seleção a `MainActivity.openModule()`. O nível usa MVVM com `LiveData`. As demais ferramentas estão em `ui/tools/` e compartilham a tela de instrumento quando apropriado.

## Fluxo do nível digital

`SensorManager → LevelSensorRepository → LevelReading → LevelViewModel/LiveData → LevelFragment → BubbleLevelView ou HorizonLevelView`.

`onResume()` inicia a coleta; `onPause()` remove listeners e o watchdog. `onCleared()` também encerra a coleta. O Fragment observa com `getViewLifecycleOwner()` e descarta o binding em `onDestroyView()`. O ViewModel usa apenas o contexto de Application, sem reter Activity ou View. A Activity restaura o back stack nativo do FragmentManager após recriação.

## Seleção e degradação

Ordem: `TYPE_GAME_ROTATION_VECTOR` → `TYPE_GRAVITY` → `TYPE_ROTATION_VECTOR` → `TYPE_ACCELEROMETER`. A orientação fusionada do Android é preferida quando existe; evita integrar giroscópio manualmente e acumular deriva. O acelerômetro continua sendo a alternativa para dispositivos básicos. O obsoleto `TYPE_ORIENTATION` não é usado.

Cada tentativa confirma o retorno de `registerListener()`. Um watchdog verifica a cada segundo se há mais de 2,5 segundos sem leitura válida; nesse caso remove os listeners e tenta a próxima fonte. Se não há fonte registrável, publica `UNAVAILABLE`; se as fontes esgotaram por falta de eventos, publica `NO_EVENTS`. Reabrir a tela tenta novamente. O watchdog não roda em segundo plano.

O giroscópio bruto, quando registrável, auxilia a detecção de movimento pela velocidade angular; não substitui a referência gravitacional. Amostras auxiliares com mais de 500 ms não bloqueiam a estabilidade. Frequência solicitada: `SENSOR_DELAY_GAME`; atualizações visuais limitadas a 20 Hz, sem permissões de alta frequência.

## Matemática e referência

Para vetores de rotação, a última linha da matriz de rotação fornece a projeção da vertical do mundo nos eixos naturais do dispositivo. Para gravidade/acelerômetro, são usados os componentes XYZ do evento.

Os ângulos de cada eixo em relação ao plano horizontal são:

```text
X = graus(atan2(gx, hypot(gy, gz)))
Y = graus(atan2(gy, hypot(gx, gz)))
```

Cada ângulo bruto fica entre −90° e +90°. Não são ângulos de Euler de uma rotação 3D completa. A face para baixo é identificada separadamente pelo sinal de `gz`; não é aceita como nível nem para calibrar. Valores não finitos e vetores quase nulos são rejeitados.

Um filtro exponencial suaviza os componentes (α 0,15 para acelerômetro; 0,30 para fontes fusionadas). Estabilidade exige pequenas variações entre amostras, magnitude próxima de g, baixo movimento angular quando disponível, pelo menos 700 ms de quietude e convergência do filtro. É uma heurística inicial: movimento linear suave pode enganar o acelerômetro, portanto o usuário deve apoiar o aparelho durante a calibração.

Calibrar salva dois offsets nos eixos naturais, associados ao tipo de sensor. Depois da subtração, `toScreen()` ajusta os eixos à rotação do display. Isso mantém a referência ao alternar retrato/paisagem e evita aplicar o offset de um sensor a outro. A calibração relativa pode produzir valores fora de ±90°; não implementa compensação completa de orientação 3D.

A bolha se move para a borda elevada, contrária à projeção da gravidade. Sua escala visual é ±30° com limite circular, enquanto os números preservam o valor calculado. Nivelado significa ±1° por eixo **e** leitura estável com tela para cima.

### Apoio na borda

A gravidade filtrada determina quando alternar da bolha para o horizonte. Ao apoiar o celular, o app seleciona o eixo paralelo à borda. Uma faixa de histerese evita oscilações entre bordas perto da diagonal. Os marcadores acompanham a rotação da tela. A calibração de zero da bolha é aplicada no modo plano.

## Outras ferramentas

| Componente | Responsabilidade |
|---|---|
| `CompassFragment` e `SoundFragment` | A bússola usa sensores de orientação do aparelho. O monitor calcula o nível relativo do microfone em dBFS e descarta o áudio. |
| `NetworkFragment` e `NetworkProbe` | O fragmento exibe os resultados e cancela a medição ao sair. A sonda vincula requisições HTTPS à rede ativa. Primeiro coleta amostras para a mediana da latência e a variação entre respostas sucessivas. Depois mede as transferências nos dois sentidos até o prazo global de 15 s. |
| `GpsFragment` e `PositionMapView` | A posição vem de um provedor Android, conforme as permissões e a disponibilidade. O mapa desenha o marcador e carrega os blocos de imagem do OpenStreetMap. |
| `PhotoFragment` e `PhotoDecoder` | A câmera do sistema recebe uma URI do FileProvider. O álbum privado carrega miniaturas com ajuste de orientação EXIF. |
| `FlashlightFragment` e `MorseMessage` | O codificador transforma a mensagem em pulsos e pausas. O fragmento controla o flash com `CameraManager` e encerra a transmissão ao sair da tela. |
| `CalculatorFragment`, `ElectricalFormula` e `ElectricalEstimates` | A interface recebe valores e exibe os resultados. As fórmulas de circuitos, consumo, custo e resistência equivalente são testadas na JVM. |

O microfone e a localização pedem permissão durante o uso das respectivas ferramentas. As fotos permanecem no dispositivo. Os recursos externos usados pelo diagnóstico e pelo mapa são, respectivamente, a Cloudflare e o OpenStreetMap.
