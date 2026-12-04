# Validação da entrega

**Data:** 04/12/2026. **Código avaliado:** commit `7544991`, versão 0.1.0 de `com.techtools.app`. A compilação foi reproduzida em um clone limpo no Fedora, com JBR 21, Gradle Wrapper 8.11.1, AGP 8.9.2 e Android SDK Platform 35. O cache de dependências já estava disponível para a execução offline.

| Verificação | Resultado |
|---|---|
| APK debug | `:app:assembleDebug` concluído no clone limpo. Caminho gerado: `app/build/outputs/apk/debug/app-debug.apk`. |
| Testes JVM | 25 aprovados, sem falhas ou testes ignorados. Cobrem matemática do nível, fórmulas e estimativas elétricas e codificação Morse. |
| Android Lint | `:app:lintDebug` concluído com zero erros e 23 avisos. O relatório gerado detalha cada aviso. |
| Testes de interface e integração | 12 aprovados, sem falhas ou testes ignorados, no AVD Medium Phone com Android 17 (API 37). A execução usou uma instalação de teste com sufixo de pacote e o mesmo código-fonte e recursos da entrega. |
| Catálogo | As oito ferramentas apareceram no menu do emulador. A captura do [menu da entrega](screenshots/dashboard.png) registra a interface revisada. |

## Evidências funcionais

- **Redes:** na execução observada, a etapa inicial obteve cinco respostas HTTPS e nenhuma falha. Durante a etapa de velocidade, foram observados 21,6 e 25,2 Mbps de download e 8,4 e 13,1 Mbps de upload. Esses valores identificam aquela conexão e aquela execução.
- **Calculadora:** no emulador, o cenário de 1.500 W por meia hora ao dia durante 30 dias resultou em 22,5 kWh. Com R$ 0,80/kWh, a interface mostrou R$ 18,00.
- **Nível:** com a gravidade simulada, o aparelho virtual alternou entre bolha central, borda curta e bordas longas. Uma inclinação simulada de 10° em borda longa manteve a leitura ao girar a interface.
- **Morse:** o teste instrumentado observou os eventos do flash virtual durante a transmissão, o cancelamento e a saída da tela.

## Alcance da validação

O guia de execução cobre Windows, macOS e Linux. Para o código da entrega, há registro de compilação no Fedora. O teste histórico em Windows refere-se ao primeiro marco. A execução da versão final em Windows e macOS permanece pendente de verificação nesses sistemas.

A versão mínima configurada é Android 8.0 (API 26). A execução instrumentada registrada acima ocorreu na API 37. A precisão dos sensores em um celular físico, a influência da capa no nível, o comportamento na API mínima e a navegação completa com TalkBack e fonte ampliada continuam pendentes de validação dedicada. Para registrar essas verificações, use o [roteiro manual](TESTING.md).

## Histórico

O primeiro marco, validado no Windows em 25/11/2026, cobria o dashboard inicial e o nível digital. Naquela execução passaram 9 testes JVM e 3 instrumentados. A [captura histórica do nível](screenshots/level.png) pertence a esse marco.
