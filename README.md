# Monitor de Áudio — Wear OS

Aplicativo Android para relógios Wear OS que identifica saídas de áudio disponíveis, acompanha mudanças de conexão, abre as configurações Bluetooth do sistema e reproduz um arquivo de áudio local.

## Requisitos de desenvolvimento

- Android Studio compatível com Android Gradle Plugin 9.4.0.
- JDK 17.
- Android SDK Platform 36 e Build Tools 36.
- Gradle 9.6.0 (configurado pelo Wrapper do projeto).
- Emulador Wear OS ou relógio físico com Wear OS 3 ou superior.

O Android Gradle Plugin 9.4.0 inclui suporte integrado a Kotlin. O projeto não precisa declarar separadamente o plugin `org.jetbrains.kotlin.android`.

## Preparar e executar

1. Clone ou baixe este repositório.
2. Configure JDK 17 ou superior em `JAVA_HOME` ou no `PATH`.
3. Abra um terminal na raiz do projeto e execute:

   **Windows**
   ```bat
   gradlew.bat --version
   ```

   **macOS/Linux**
   ```bash
   ./gradlew --version
   ```

4. Na primeira execução, o script baixa o `gradle-wrapper.jar` do repositório oficial do Gradle, verifica o SHA-256 e salva o arquivo em `gradle/wrapper/`. Em seguida, o Wrapper baixa a distribuição Gradle 9.6.0 e valida seu SHA-256.
5. Abra a pasta do projeto no Android Studio.
6. Configure o Gradle JDK como JDK 17 ou superior.
7. No SDK Manager, instale o Android SDK Platform 36 e as Build Tools 36.
8. No Device Manager, crie um dispositivo virtual da categoria **Wear OS**.
9. Selecione o emulador e pressione **Run**.

Para gerar o APK de depuração:

```bash
./gradlew assembleDebug
```

No Windows, use `gradlew.bat assembleDebug`. O APK será criado em `app/build/outputs/apk/debug/app-debug.apk`.

## Funcionalidades

- Consulta `PackageManager.FEATURE_AUDIO_OUTPUT` para verificar se o dispositivo declara suporte a saída de áudio.
- Enumera as saídas conectadas com `AudioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)`.
- Identifica o alto-falante integrado por `TYPE_BUILTIN_SPEAKER`.
- Identifica Bluetooth A2DP e também apresenta Bluetooth SCO, Bluetooth LE e saídas com fio/USB quando disponibilizados pelo sistema.
- Registra `AudioManager.registerAudioDeviceCallback()` para atualizar a tela quando uma saída é conectada ou removida.
- Abre as configurações Bluetooth por `Settings.ACTION_BLUETOOTH_SETTINGS`.
- Reproduz o arquivo `res/raw/audio_test.wav` usando `MediaPlayer` e `AudioAttributes`.

## Observações sobre Bluetooth e reprodução

- A enumeração apresenta saídas conectadas e disponibilizadas pelo Android naquele momento. Um fone apenas pareado, mas desconectado, não aparece em `getDevices(GET_DEVICES_OUTPUTS)`.
- O pareamento é feito pelo usuário nas configurações do relógio. O aplicativo não executa descoberta, pareamento ou conexão Bluetooth diretamente.
- A tela aberta por `ACTION_BLUETOOTH_SETTINGS` depende da versão do Wear OS e da implementação do fabricante.
- A reprodução usa o roteamento padrão do Android. A saída efetiva é escolhida pelo sistema; o aplicativo não força a reprodução pelo alto-falante ou pelo fone.
- Para validar uma conexão A2DP real, use um relógio físico e um fone Bluetooth compatível. O emulador pode não reproduzir o comportamento de uma conexão física.

## Estrutura

```text
MonitorAudioWear/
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
│   ├── gradle-wrapper.properties
│   └── gradle-wrapper.jar.sha256sum
├── gradlew
├── gradlew.bat
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```

## Configuração

| Componente | Versão |
|---|---:|
| Android Gradle Plugin | 9.4.0 |
| Gradle | 9.6.0 |
| JDK | 17 |
| Compile SDK | 36 |
| Target SDK | 36 |
| Minimum SDK | 30 |

A relação entre os requisitos e os arquivos está em [docs/REQUISITOS.md](docs/REQUISITOS.md). O procedimento de validação está em [docs/ROTEIRO_DE_TESTE.md](docs/ROTEIRO_DE_TESTE.md).
