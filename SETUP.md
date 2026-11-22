# MeusGastos — Setup

App Android (Kotlin + Jetpack Compose) para registro de despesas, offline-first,
com sincronização para uma planilha do Google Sheets via um Web App do Google
Apps Script (sem OAuth no app).

## Arquitetura

```
ui (Compose)  →  ViewModel  →  Repository (domain)  →  DataSource
                                                          ├── local: Room (fonte única de verdade)
                                                          └── remote: Retrofit → Web App (Google Apps Script) → SpreadsheetApp
```

- Toda gravação vai primeiro para o Room (offline-first). A tela nunca espera pela rede.
- Após gravar localmente, um `WorkManager` (`SheetsSyncWorker`) é acionado para enviar os
  registros pendentes (`synced = false`) num único POST para o Apps Script assim que
  houver conexão.
- O Apps Script roda com a identidade do dono da planilha (`Executar como: Eu`), então o
  app não precisa autenticar com o Google - só faz um POST HTTP comum com um token
  compartilhado.
- Sem o Web App configurado, o app funciona normalmente offline; só a sincronização
  remota fica pendente até a configuração ser feita.

## Passos obrigatórios para a sincronização funcionar

O app compila e roda sem isso (o formulário salva localmente), mas a sincronização com
a planilha só funciona depois de:

1. **Criar a planilha** no Google Sheets, se ainda não existir.

2. **Colar o script**: na planilha, `Extensões > Apps Script`. Apague o conteúdo padrão
   de `Code.gs` e cole o conteúdo de [apps-script/Code.gs](apps-script/Code.gs) deste
   repositório.

3. **Definir o segredo**: edite a linha `var SHARED_SECRET = '...'` no topo do script,
   trocando pelo mesmo valor que você vai colocar em `APPS_SCRIPT_SHARED_SECRET` no
   passo 5. Pode ser qualquer string aleatória (ex.: gere uma com
   `python -c "import secrets; print(secrets.token_urlsafe(24))"`).

4. **Implantar como Web App**: `Implantar > Nova implantação` → tipo **App da Web** →
   - "Executar como": **Eu**
   - "Quem tem acesso": **Qualquer pessoa**

   Autorize as permissões pedidas (é o seu próprio script acessando sua própria
   planilha). Copie a **URL do Web App** exibida ao final - termina em `/exec`.

   > Sempre que você editar o script depois, precisa criar uma **nova versão** da
   > implantação (`Implantar > Gerenciar implantações > editar > Nova versão`) para as
   > mudanças valerem na URL já em uso.

5. **`local.properties`** (na raiz do projeto, já ignorado pelo git):
   ```properties
   sdk.dir=C:\\Users\\<usuario>\\AppData\\Local\\Android\\Sdk
   APPS_SCRIPT_EXEC_URL=https://script.google.com/macros/s/SEU_ID_AQUI/exec
   APPS_SCRIPT_SHARED_SECRET=o_mesmo_segredo_do_passo_3
   ```
   Um exemplo está em [local.properties.example](local.properties.example).

## Testando a integração manualmente

- Cole a `APPS_SCRIPT_EXEC_URL` no navegador: deve responder o texto
  "MeusGastos Apps Script está no ar." (esse é o `doGet` do script, só um health-check -
  não escreve nada na planilha).
- Rode o app, salve uma despesa e aguarde a sincronização (precisa de rede). A nova linha
  deve aparecer na primeira aba da planilha (ou na aba definida em `SHEET_NAME` no
  script, se você mudou isso).
- Se não sincronizar, confira o Logcat por erros do OkHttp/Retrofit (o interceptor de
  logging está ativo em builds debug) e o campo `error` retornado pelo Apps Script.

## Segurança

O segredo compartilhado (`SHARED_SECRET` / `APPS_SCRIPT_SHARED_SECRET`) é uma proteção
leve, não criptográfica: ele fica embutido no `BuildConfig` do APK, então qualquer pessoa
que descompile o app consegue lê-lo. Isso é aceitável para um app de uso pessoal (evita
escrita acidental/abusiva por quem descobrir só a URL), mas não trate como segredo forte
- não é o suficiente para um app distribuído publicamente.

## Localização do projeto

O projeto vive em `D:\Github\MeusGastos\meusgastos` - um caminho 100% ASCII, requisito
importante no Windows: um caminho com acentos (`Área de Trabalho`, testado
anteriormente) fazia `./gradlew test` falhar com `ClassNotFoundException` (bug de
resolução de classpath do Gradle/JVM), mesmo com `assembleDebug` funcionando.

## Build e testes

```bash
./gradlew assembleDebug
./gradlew test
```

## Fora do escopo desta primeira entrega

- Navegação entre telas / lista de despesas já salvas.
- Suíte de testes completa (há um exemplo em
  `app/src/test/java/.../ui/addexpense/AddExpenseViewModelTest.kt` mostrando o padrão).
- Deploy do Apps Script via `clasp`/CLI - hoje é copiar e colar manualmente no editor
  web, o que é suficiente para um script pequeno como este.
