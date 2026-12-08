# MeusGastos — Setup

Passo a passo para compilar o app e ligá-lo à sua planilha do Google Sheets. Para uma
visão geral do projeto, veja o [README](README.md).

## Como a integração funciona

```
App (Room, offline-first)  ──HTTP──▶  Web App do Google Apps Script  ──▶  Planilha
```

- Toda gravação vai primeiro para o Room. A tela nunca espera pela rede.
- Um `WorkManager` (`SheetsSyncWorker`) envia os gastos pendentes num único POST e depois
  lê a aba do mês, quando houver internet.
- O Apps Script roda com a identidade do dono da planilha (`Executar como: Eu`), então o
  app não autentica com o Google: ele só faz requisições HTTP comuns.
- Toda requisição leva, como `token`, a **senha da célula B3 da aba "Configurações"**. A
  única exceção é a configuração inicial, que cria essa aba.
- Sem a URL do Web App configurada, o app funciona normalmente offline; só a
  sincronização fica pendente.

## 1. Planilha e Apps Script

1. **Crie a planilha** no Google Sheets, se ainda não existir.
2. **Cole o script**: na planilha, `Extensões > Apps Script`. Apague o conteúdo padrão de
   `Code.gs` e cole o conteúdo de [apps-script/Code.gs](apps-script/Code.gs).
3. **Implante como Web App**: `Implantar > Nova implantação` → tipo **App da Web**:
   - "Executar como": **Eu**
   - "Quem tem acesso": **Qualquer pessoa**

   Autorize as permissões pedidas (é o seu próprio script acessando a sua própria
   planilha) e copie a **URL do Web App**, que termina em `/exec`.

> **Sempre que o `Code.gs` mudar**, cole a versão nova no editor e publique uma **nova
> versão** da mesma implantação (`Implantar > Gerenciar implantações > editar > Nova
> versão`). Assim a URL continua a mesma e as mudanças passam a valer.

Não é preciso criar abas à mão: as abas de cada mês (ex.: `dezembro/2026`) são criadas a
partir de uma aba oculta `modelo`, que o próprio script cria na primeira vez.

## 2. `local.properties`

Na raiz do projeto (o arquivo já é ignorado pelo git):

```properties
sdk.dir=C\:\\Users\\<usuario>\\AppData\\Local\\Android\\Sdk
APPS_SCRIPT_EXEC_URL=https://script.google.com/macros/s/SEU_ID_AQUI/exec
```

Há um modelo em [local.properties.example](local.properties.example). A antiga chave
`APPS_SCRIPT_SHARED_SECRET` não é mais usada e pode ser apagada.

## 3. Login e senha

Login e senha ficam na aba **"Configurações"** da planilha:

| Célula | Conteúdo |
| ------ | -------- |
| A1 / B1 | `Chave` / `Valor` (cabeçalho) |
| A2 / B2 | `Login` / o login |
| A3 / B3 | `Password` / a senha usada para autorizar o app |

- **Planilha nova (sem a aba):** ao abrir o app pela primeira vez, aparece o popup
  "Configurar Credenciais". Ao confirmar, o script cria a aba com o login e a senha
  informados, e o app guarda os dois no celular.
- **Planilha que já tem a aba:** o popup avisa que as credenciais já estão configuradas.
  Em **Configurações** no app, informe o Login e use "Alterar Senha" com a senha que está
  em B3 (sem senha salva no celular, o app só confere se ela é igual à da planilha).
- **Depois disso**, alterar o login ou a senha no app também altera B2/B3 na planilha. Se
  B3 for alterada à mão, o app para de sincronizar até a senha ser atualizada nele.

Funções que podem ser rodadas à mão no editor do Apps Script (selecione a função e clique
em **Executar**):

- `criarAbaConfiguracoes`: cria a aba "Configurações" vazia, se ela não existir.
- `ajustarLargurasDoModelo`: aplica as larguras atuais das colunas Local e Descrição numa
  aba `modelo` criada por uma versão anterior do script.

## 4. Testando

- Abra a URL do Web App no navegador: deve aparecer "MeusGastos Apps Script está no ar."
  (um simples health-check, que não altera nada).
- No app, salve um gasto. Com internet, ele aparece no fim da aba do mês.
- Na aba **Listar**, o botão de sincronizar força a leitura do mês exibido.
- Se não sincronizar, veja no Logcat os erros do OkHttp/Retrofit (o log de rede fica
  ativo em builds debug) e o campo `error` devolvido pelo script.

## Segurança

Proteção pensada para uso pessoal, não para um app distribuído publicamente:

- A senha fica em texto puro na célula B3 e no banco do celular, porque precisa ser
  enviada em cada requisição.
- `GET ?login=<login>` devolve a senha para quem souber a URL e o login. Trate os dois
  como segredos.
- A configuração inicial funciona sem senha, mas só enquanto a aba "Configurações" não
  existir.

## Localização do projeto

O projeto vive em `D:\Github\MeusGastos\meusgastos`, um caminho só com caracteres ASCII.
Isso é importante no Windows: um caminho com acentos (como `Área de Trabalho`) fazia
`./gradlew test` falhar com `ClassNotFoundException`, mesmo com `assembleDebug`
funcionando.

## Build e testes

```bash
./gradlew assembleDebug
./gradlew test
```
