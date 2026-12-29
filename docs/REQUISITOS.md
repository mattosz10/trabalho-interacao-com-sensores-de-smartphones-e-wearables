# Requisitos e implementação

Este documento relaciona cada bloco da especificação às classes e aos recursos do projeto.

## 1. Configuração do ambiente

Arquivos relacionados:

- `app/build.gradle.kts`
- `app/src/main/AndroidManifest.xml`
- `gradle/wrapper/gradle-wrapper.properties`
- `README.md`

O manifesto declara o dispositivo como Wear OS usando `android.hardware.type.watch` e declara a saída de áudio como recurso opcional. O projeto pode ser executado em um emulador Wear OS ou em um relógio físico compatível.

## 2. Identificação das saídas de áudio

Arquivo: `app/src/main/java/br/com/monitoraudio/wear/AudioHelper.kt`.

- `hasAudioOutputFeature()` consulta `PackageManager.FEATURE_AUDIO_OUTPUT`.
- `getOutputDevices()` utiliza `AudioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)`.
- `audioOutputAvailable(type)` verifica se um tipo de saída está presente.
- O alto-falante integrado é identificado por `AudioDeviceInfo.TYPE_BUILTIN_SPEAKER`.
- O Bluetooth A2DP é identificado por `AudioDeviceInfo.TYPE_BLUETOOTH_A2DP`.
- O código também apresenta outros tipos disponíveis, incluindo SCO, Bluetooth LE, USB e dispositivos com fio.

**Distinção entre as APIs:** `FEATURE_AUDIO_OUTPUT` é uma característica consultada pelo PackageManager. Para enumerar saídas no AudioManager, o argumento correto é `GET_DEVICES_OUTPUTS`.

## 3. Detecção dinâmica

Arquivos relacionados:

- `AudioHelper.kt`
- `MainActivity.kt`

A classe registra um `AudioDeviceCallback` por meio de `registerAudioDeviceCallback()`. Os métodos `onAudioDevicesAdded()` e `onAudioDevicesRemoved()` consultam novamente a lista de saídas e atualizam a interface.

A Activity registra o callback em `onStart()` e cancela o registro em `onStop()`.

## 4. Conexão Bluetooth

Arquivos relacionados:

- `AudioHelper.kt`
- `MainActivity.kt`

O botão **Conectar fone Bluetooth** inicia uma Intent com `Settings.ACTION_BLUETOOTH_SETTINGS`. O usuário seleciona e conecta o dispositivo nas configurações do sistema.

O aplicativo não realiza descoberta, pareamento ou conexão diretamente. Por essa razão, não solicita permissões de descoberta ou conexão Bluetooth.

## 5. Reprodução de áudio

Arquivos relacionados:

- `MainActivity.kt`
- `app/src/main/res/raw/audio_test.wav`

A aplicação cria um `MediaPlayer` com `AudioAttributes.USAGE_MEDIA` e `AudioAttributes.CONTENT_TYPE_MUSIC`. A tela disponibiliza comandos para iniciar e interromper a reprodução e apresenta estados de reprodução, conclusão e erro.

## 6. Alto-falante integrado

A mesma rotina de reprodução é utilizada quando o alto-falante integrado está disponível. O sistema Android seleciona a rota padrão de áudio. O aplicativo não força a reprodução pelo alto-falante nem pelo fone.

## Limites da implementação

- A API lista saídas conectadas e disponibilizadas pelo sistema; um fone pareado, porém desconectado, não aparece como saída ativa.
- A disponibilidade do alto-falante depende do hardware do relógio.
- A tela de configurações Bluetooth pode variar por fabricante e versão do Wear OS.
- O roteamento de áudio é decidido pelo Android.
- A confirmação de uma conexão Bluetooth real deve ser feita em hardware compatível.

## Gradle Wrapper

O repositório inclui `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar` e `gradle-wrapper.properties`. O JAR corresponde ao Gradle 9.6.0 e possui hash SHA-256:

`497c8c2a7e5031f6aa847f88104aa80a93532ec32ee17bdb8d1d2f67a194a9c7`.

A distribuição Gradle também é validada pelo hash registrado nas propriedades do Wrapper.
