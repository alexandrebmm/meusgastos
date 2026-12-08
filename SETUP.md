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
  sincronização fica pendente (e o popup de configuração inicial não aparece).

## 1. Planilha e Apps Script

> **Pelo app:** se o app for aberto sem nenhuma URL configurada (nem no `local.properties`
> nem nas Configurações), ele mostra o guia **"Configurar planilha"**: copia o script
> inteiro para a área de transferência do celular e lista estes mesmos passos. Ao tocar
> em **"Já tenho a URL"**, ele abre as Configurações com o popup da URL pronto para colar.
> O script vem do próprio `apps-script/Code.gs`, empacotado no app como asset.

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

## 2. URL do Web App

O app precisa da URL copiada no passo anterior. Ela pode ser informada de duas formas:

- **No app**: em **Configurações > URL do Apps Script**, toque no lápis e cole a URL. Ela
  fica guardada no aparelho (DataStore) e passa a valer na hora. "Restaurar padrão"
  apaga essa URL e volta a usar a do `local.properties`. O mesmo popup tem o botão
  **"Copiar script"**, para pegar o `Code.gs` de novo a qualquer momento.
- **No `local.properties`** (padrão usado enquanto nada for informado no app), na raiz do
  projeto (o arquivo já é ignorado pelo git):

  ```properties
  sdk.dir=C\:\\Users\\<usuario>\\AppData\\Local\\Android\\Sdk
  APPS_SCRIPT_EXEC_URL=https://script.google.com/macros/s/SEU_ID_AQUI/exec
  ```

  Há um modelo em [local.properties.example](local.properties.example).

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

- `createConfigSheet`: cria a aba "Configurações" vazia, se ela não existir.
- `applyTemplateColumnWidths`: aplica as larguras atuais das colunas Local e Descrição numa
  aba `modelo` criada por uma versão anterior do script.

## 4. Testando

- Abra a URL do Web App no navegador: deve aparecer "MeusGastos Apps Script está no ar."
  (um simples health-check, que não altera nada).
- No app, salve um gasto. Com internet, ele aparece no fim da aba do mês.
- Na aba **Listar**, o botão de sincronizar força a leitura do mês exibido.
- Se não sincronizar, veja no Logcat os erros do OkHttp/Retrofit (o log de rede fica
  ativo em builds debug) e o campo `error` devolvido pelo script.
- Se o app disser **"A planilha respondeu com uma página em vez de dados"**, o Google
  devolveu HTML em vez do JSON do script. Abra a URL numa janela anônima do navegador:
  - tela de login do Google → a implantação não está com acesso para **Qualquer pessoa**;
  - "Autorização necessária" → execute uma função qualquer no editor do Apps Script e
    aceite as permissões;
  - "Não foi possível abrir o arquivo" / 404 → a URL é de uma implantação que não existe
    mais; copie a URL atual e cole em **Configurações > URL do Apps Script**.

  Nesse caso a sincronização não fica tentando de novo sozinha (não resolveria); depois
  de corrigir, salve um gasto ou toque em sincronizar na aba **Listar**.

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
