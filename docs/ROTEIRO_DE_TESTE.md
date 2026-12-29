# Roteiro de testes

## 1. Inicialização

1. Instale e abra o aplicativo em um emulador Wear OS ou relógio físico.
2. Confirme que o status do recurso de saída de áudio é exibido.
3. Confira se o alto-falante integrado aparece quando o relógio disponibiliza essa saída.
4. Toque em **Atualizar status** e confira se a lista é atualizada.

## 2. Conexão Bluetooth

1. Toque em **Conectar fone Bluetooth**.
2. Nas configurações do relógio, pareie e conecte um fone compatível.
3. Retorne ao aplicativo.
4. Confira se a tela é atualizada automaticamente.
5. Verifique se a saída aparece como A2DP, SCO ou Bluetooth LE, conforme o tipo disponibilizado pelo sistema.

## 3. Reprodução

1. Com uma saída disponível, toque em **Reproduzir áudio de teste**.
2. Confirme que o tom de teste é reproduzido pela rota selecionada pelo Android.
3. Toque em **Parar reprodução**.
4. Confirme que o áudio foi interrompido.

## 4. Desconexão

1. Desconecte o fone nas configurações Bluetooth do relógio.
2. Retorne ao aplicativo.
3. Confirme que o dispositivo deixa de aparecer na lista e que os indicadores são atualizados.

## Resultado esperado

O aplicativo deve apresentar as saídas de áudio retornadas pelo Android, atualizar a interface quando houver adição ou remoção de dispositivos e permitir iniciar/interromper a reprodução de um áudio local.
