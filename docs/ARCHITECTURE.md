# Decisões do primeiro marco

## Fluxo e ciclo de vida

`SensorManager → LevelSensorRepository → LevelReading → LevelViewModel/LiveData → LevelFragment → BubbleLevelView`.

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

## Identidade e acessibilidade

Material 3 escuro, superfícies azul-profundo, linhas ciano e verde para nivelamento. O ícone vetorial retoma a ferramenta dentro do hexágono da proposta original. Textos de status acompanham as cores; números ficam em TextViews acessíveis, sem anúncios contínuos que sobrecarreguem o TalkBack. Telas roláveis e insets das barras do sistema suportam paisagem e fontes ampliadas. O dashboard usa apenas o desenho estático do mostrador, sem simular uma medição ativa.

## Limites deste marco

Sem histórico, exportação de medidas, captura fotográfica ou permissões de microfone/localização. Sem serviço em segundo plano. Sem backend. As telas planejadas não solicitam acesso ao hardware. O SDK alvo é 35 para este build reproduzível; requisitos de uma futura publicação em loja precisam ser revistos à época.
