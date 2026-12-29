# Trabalho: Interação com Sensores de Smartphones e Wearables

## Monitoramento de saídas de áudio — Wear OS

Aplicativo Android para relógios Wear OS que identifica saídas de áudio disponíveis, acompanha alterações de conexão, direciona o usuário às configurações Bluetooth do sistema e reproduz um arquivo de áudio local.

## Objetivos implementados

- Verificar se o dispositivo declara suporte a saída de áudio.
- Enumerar saídas de áudio disponibilizadas pelo sistema.
- Identificar o alto-falante integrado e dispositivos Bluetooth A2DP.
- Detectar mudanças na lista de saídas em tempo real.
- Abrir as configurações Bluetooth para que o usuário conecte um fone.
- Reproduzir e interromper um áudio de teste.
- Demonstrar o uso da saída de áudio integrada em relógios Wear OS que possuem alto-falante.

## Tecnologias e versões

| Componente | Versão |
|---|---:|
| Linguagem | Kotlin |
| Android Gradle Plugin | 9.4.0 |
| Gradle | 9.6.0 |
| JDK | 17 |
| Compile SDK | 36 |
| Target SDK | 36 |
| Minimum SDK | 30 |

O Android Gradle Plugin 9.4.0 possui suporte integrado a Kotlin. Não é necessário declarar separadamente o plugin `org.jetbrains.kotlin.android`.

## Estrutura do projeto

```text
.
├── .github/
│   └── workflows/
│       └── android-build.yml
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/br/com/monitoraudio/wear/
│       │   ├── AudioHelper.kt
│       │   └── MainActivity.kt
│       └── res/
│           ├── drawable/ic_audio.xml
│           ├── layout/activity_main.xml
│           ├── raw/audio_test.wav
│           └── values/
│               ├── colors.xml
│               ├── strings.xml
│               └── styles.xml
├── docs/
│   ├── REQUISITOS.md
│   └── ROTEIRO_DE_TESTE.md
├── gradle/wrapper/
│   ├── gradle-wrapper.jar
│   ├── gradle-wrapper.jar.sha256sum
│   └── gradle-wrapper.properties
├── gradlew
├── gradlew.bat
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```

## Requisitos para executar

- Android Studio compatível com Android Gradle Plugin 9.4.0.
- JDK 17 ou superior.
- Android SDK Platform 36 e Build Tools 36.0.0.
- Emulador Wear OS ou relógio físico com Wear OS.

## Executar no Android Studio

1. Clone este repositório.
2. Abra a pasta raiz do projeto no Android Studio.
3. Configure o Gradle JDK para JDK 17 ou superior.
4. No SDK Manager, instale Android SDK Platform 36 e Build Tools 36.0.0.
5. No Device Manager, crie um dispositivo virtual da categoria Wear OS.
6. Selecione o emulador e execute o aplicativo pelo botão **Run**.

## Compilar pelo terminal

Windows:

```bat
gradlew.bat assembleDebug
```

macOS/Linux:

```bash
./gradlew assembleDebug
```

O Gradle Wrapper 9.6.0 está incluído no repositório. O arquivo JAR é verificado pelos scripts antes de ser executado. A distribuição Gradle é obtida automaticamente e validada pelo hash configurado em `gradle/wrapper/gradle-wrapper.properties`.

O APK de depuração será gerado em:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Como o monitoramento funciona

1. `PackageManager.FEATURE_AUDIO_OUTPUT` é consultado para verificar se o dispositivo declara suporte a alguma saída de áudio.
2. `AudioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)` enumera as saídas conectadas que o sistema disponibiliza.
3. `AudioDeviceCallback` notifica o aplicativo quando saídas são adicionadas ou removidas.
4. `Settings.ACTION_BLUETOOTH_SETTINGS` abre as configurações Bluetooth do relógio.
5. `MediaPlayer` reproduz o arquivo local utilizando os atributos de áudio de mídia do Android.

## Observações importantes

- `FEATURE_AUDIO_OUTPUT` é uma característica consultada pelo `PackageManager`; não é o parâmetro de `AudioManager.getDevices()`. Para listar as saídas, utiliza-se `GET_DEVICES_OUTPUTS`.
- A lista representa saídas conectadas/disponibilizadas pelo sistema naquele momento. Um fone apenas pareado, mas desconectado, não é considerado uma saída ativa.
- O pareamento é realizado pelo usuário nas configurações do relógio. O aplicativo não executa descoberta, pareamento ou conexão Bluetooth diretamente.
- A disponibilidade e a interface de `ACTION_BLUETOOTH_SETTINGS` dependem da versão do Wear OS e da implementação do fabricante.
- O `MediaPlayer` utiliza o roteamento padrão do Android. A rota efetiva é escolhida pelo sistema; o aplicativo não força a reprodução por um dispositivo específico.
- Emuladores podem não reproduzir o comportamento de uma conexão Bluetooth física. Para validar A2DP, faça o teste também em um relógio físico e com um fone compatível.
- Nem todos os relógios possuem alto-falante integrado ou disponibilizam todos os perfis Bluetooth.

## Documentação

- [Relação entre os requisitos e a implementação](docs/REQUISITOS.md)
- [Roteiro de testes](docs/ROTEIRO_DE_TESTE.md)
