# MeusGastos — Setup

App Android (Kotlin + Jetpack Compose) para registo de despesas, offline-first,
com sincronização direta para uma planilha do Google Sheets.

## Arquitetura

Multi-módulo. `app` só inicializa (Application, MainActivity com a bottom bar + NavHost) -
nenhuma lógica de domínio/dados vive lá.

```
app                  - Application, MainActivity (Scaffold + NavHost + BottomBar)
core:domain          - Kotlin puro: Expense, PaymentMethod, ExpenseCategory, ExpenseRepository
core:data            - Android lib: Room, Retrofit/OAuth, ExpenseRepositoryImpl,
                        SheetsSyncWorker, módulos Hilt (Database/Network/Repository/Work)
core:ui              - Android lib: tema Compose + componentes de formulário genéricos
                        (CurrencyTextField, DatePickerField, LabeledDropdown)
feature:add          - tela "Adicionar" (o formulário original)
feature:list         - tela "Listar" (placeholder por enquanto)
feature:details      - tela "Detalhes" (placeholder por enquanto)
feature:settings     - tela "Configurações": conectar/desconectar a conta Google
```

Dentro de `feature:add`, a cadeia de camadas é a mesma de antes:

```
ui (Compose)  →  ViewModel  →  Repository (core:domain)  →  DataSource (core:data)
                                                               ├── local: Room (fonte única de verdade)
                                                               └── remote: Retrofit → Google Sheets API v4
```

- Toda gravação vai primeiro para o Room (offline-first). A tela nunca espera pela rede.
- Após gravar localmente, um `WorkManager` (`SheetsSyncWorker`) é acionado para enviar os
  registros pendentes (`synced = false`) para a planilha assim que houver conexão.
- Sem credenciais do Google configuradas, o app funciona normalmente offline; só a
  sincronização remota fica pendente até a configuração ser feita.
- Cada feature depende só de `core:domain` (abstrações) e `core:ui` (componentes) -
  exceto `feature:settings`, que depende de `core:data` diretamente para acessar
  `GoogleAuthTokenProvider`. É uma exceção deliberada: sign-in do Google exige tipos do
  Android (`Intent`, `GoogleSignInAccount`) que não fariam sentido expostos por uma
  interface em `core:domain` (módulo Kotlin puro, sem Android).

## Passos obrigatórios para a sincronização com o Google Sheets funcionar

O app compila e roda sem isso (o formulário salva localmente), mas a sincronização com
a planilha só funciona depois de:

1. **Google Cloud Console** (https://console.cloud.google.com):
   - Criar/selecionar um projeto e ativar a **Google Sheets API**.
   - Em "Credenciais", criar um **OAuth Client ID do tipo Android**, informando:
     - `applicationId`: `com.bruthi.aleworld.meusgastos`
     - SHA-1 do keystore de debug (obtenha com o comando abaixo).
   - Não é necessário client secret — o app usa o fluxo de conta já autenticada no
     dispositivo (`GoogleSignIn` + `GoogleAuthUtil`), sem client Web.

   ```bash
   keytool -list -v -keystore %USERPROFILE%\.android\debug.keystore -alias androiddebugkey -storepass android -keypass android
   ```

2. **Planilha do Google Sheets**:
   - Criar a planilha no Google Drive e adicionar a primeira linha (cabeçalho):
     `Data | Valor | Forma | Área | Local | Descrição`
   - Copiar o `spreadsheetId` da URL:
     `https://docs.google.com/spreadsheets/d/ESTE_TRECHO_AQUI/edit`
   - A conta Google usada para autorizar o app no dispositivo precisa ter acesso de
     edição a essa planilha.

3. **`local.properties`** (na raiz do projeto, já ignorado pelo git):
   ```properties
   sdk.dir=C:\\Users\\<usuario>\\AppData\\Local\\Android\\Sdk
   SHEETS_SPREADSHEET_ID=coloque_aqui_o_spreadsheetId
   ```
   Um exemplo está em [local.properties.example](local.properties.example).

4. **Conectar a conta no app**: abra a aba **Configurações** e toque em
   "Conectar ao Google". Sem esse passo manual, `GoogleSignIn.getLastSignedInAccount`
   sempre retorna null, nenhum token é enviado, e a sincronização falha com **401** -
   esse é o erro mais comum de "configurei tudo e não funciona".

## Autenticação

A conexão com o Google é feita na aba **Configurações** (`feature:settings` →
`SettingsScreen`/`SettingsViewModel`), que dispara `GoogleAuthTokenProvider.signInClient()`
via `ActivityResultContracts.StartActivityForResult`. A tela mostra a conta conectada (ou
não) e permite desconectar. Sem essa conta conectada com a permissão
`https://www.googleapis.com/auth/spreadsheets`, a sincronização falha (401) e tenta de
novo mais tarde — os dados continuam seguros no Room enquanto isso.

## Localização do projeto

O projeto vive em `C:\Users\<usuario>\AndroidStudioProjects\MeusGastos` (local padrão
do Android Studio no Windows), e não dentro de `CLAUDINHO`/`Área de Trabalho`. Isso não
foi só estética: com o projeto num caminho com acento, `./gradlew test` falhava com
`ClassNotFoundException` (bug de resolução de classpath do Gradle/JVM no Windows com
caminhos não-ASCII) mesmo com `assembleDebug` funcionando normalmente. Mover para um
caminho 100% ASCII resolveu.

## Build e testes

```bash
./gradlew assembleDebug
./gradlew test
```

## Fora do escopo desta entrega

- Conteúdo real nas telas "Listar" e "Detalhes" - continuam placeholders navegáveis,
  aguardando os próximos requisitos.
- Suíte de testes completa (há um exemplo em
  `feature/add/src/test/java/.../feature/add/AddExpenseViewModelTest.kt` mostrando o padrão).
