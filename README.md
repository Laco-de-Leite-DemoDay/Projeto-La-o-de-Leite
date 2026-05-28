# Laço de Leite

O **Laço de Leite** é um protótipo de aplicativo feito em **Jetpack Compose** para ajudar mães, doadoras e bancos de leite a se conectarem de forma simples.

A ideia do app é facilitar dois caminhos principais:

- A mãe que precisa receber leite pode solicitar, acompanhar o pedido e ver onde retirar.
- A mãe que quer doar leite pode passar pela triagem, escolher um hospital e acompanhar a coleta.

> Este projeto ainda é demonstrativo. Algumas telas simulam o funcionamento real para apresentação e teste.

## Como usar o aplicativo

Ao abrir o app, a pessoa toca em **Entrar** e passa por um cadastro inicial demonstrativo.

Esse cadastro não precisa estar totalmente preenchido para continuar. Ele existe para mostrar como seria o fluxo de entrada no app.

Depois disso, a pessoa escolhe um perfil:

- **Quero doar leite**
- **Preciso receber leite**

## Perfil: Preciso receber leite

Esse fluxo é para a mãe ou responsável que precisa solicitar leite para o bebê.

Na tela inicial da receptora aparecem os principais atalhos:

- **Preciso de leite**: abre a tela para informar a quantidade desejada.
- **Dados do bebê**: permite preencher informações do bebê.
- **Status da solicitação**: mostra o andamento do pedido.
- **Leite disponível**: mostra informações de retirada.
- **Hospitais próximos**: abre a busca de unidades de saúde e bancos de leite.
- **Chat**: canal simples para pedir ajuda ou tirar dúvidas.
- **Acessibilidade**: permite ajustar opções como contraste, fonte maior e leitura guiada.

O fluxo principal seria:

1. Entrar como **Preciso receber leite**.
2. Tocar em **Dados do bebê** e conferir as informações.
3. Tocar em **Preciso de leite**.
4. Informar a quantidade necessária.
5. Enviar a solicitação.
6. Acompanhar tudo em **Status da solicitação**.
7. Quando estiver liberado, ver a retirada em **Leite disponível**.

## Perfil: Quero doar leite

Esse fluxo é para a mãe que deseja doar leite.

Na área da doadora, a pessoa pode:

- Ver a tela inicial com os principais atalhos.
- Fazer uma triagem rápida antes da doação.
- Procurar hospitais ou bancos de leite.
- Informar a quantidade de leite para doação.
- Acompanhar o status da coleta.
- Usar o chat para conversar com uma unidade.
- Acessar perfil, suporte e configurações.

O fluxo principal seria:

1. Entrar como **Quero doar leite**.
2. Passar pela **triagem rápida**.
3. Escolher um hospital ou banco de leite.
4. Informar os dados da doação.
5. Confirmar e acompanhar o status da coleta.

## Acessibilidade

O app possui algumas opções pensadas para facilitar o uso:

- **Leitura guiada**: o app mostra e fala orientações curtas sobre a tela atual.
- **Fonte maior**: aumenta o tamanho dos textos.
- **Alto contraste**: muda as cores para melhorar a leitura.

Essas opções ajudam pessoas que têm dificuldade de leitura, visão reduzida ou que precisam de uma navegação mais orientada.

## Observações importantes

- O cadastro e o login ainda são fictícios.
- A solicitação de leite e a doação são simuladas para apresentação.
- Alguns dados podem ser salvos apenas localmente ou enviados para uma API de teste, dependendo da configuração do projeto.
- O app pede permissões como câmera ou localização em partes específicas, por exemplo documentos e hospitais próximos.

## Como abrir o projeto no Android Studio

1. Abra o **Android Studio**.
2. Clique em **File > Open**.
3. Escolha a pasta do projeto: `app em preparo`.
4. Aguarde o Gradle sincronizar.
5. Conecte um celular ou abra um emulador.
6. Clique em **Run** para instalar e testar o aplicativo.

## Organização do código

O projeto foi separado para ficar mais fácil de entender:

- `MainActivity.kt`: inicia o app.
- `navegacao/`: controla as telas e a navegação.
- `modelos/`: guarda dados simples usados no app.
- `ui/componentes/`: botões, menus, fundos e componentes reutilizáveis.
- `ui/telas/`: telas principais do aplicativo.
- `ui/tema/`: cores, acessibilidade e preferências visuais.

Essa organização ajuda a encontrar cada parte do projeto com mais facilidade.
