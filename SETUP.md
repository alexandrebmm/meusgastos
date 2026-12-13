# MeusGastos — Setup

Passo a passo para compilar o app e ligá-lo à sua planilha do Google Sheets. Para uma
visão geral do projeto, veja o [README](README.md).

## Como a integração funciona

```
App (Room, offline-first)  ──HTTP──▶  Web App do Google Apps Script  ──▶  Planilha
```

- Toda gravação vai primeiro para o Room. A tela nunca espera pela rede.
- Um `WorkManager` (`SheetsSyncWorker`) envia os gastos pendentes num único POST, as
  edições, a fila de operações (ressarcimentos marcados como "Ressarcido" e Formas
  adicionadas/removidas, tabela `pending_operations`) e depois lê a aba do mês, quando
  houver internet. Nada que mexe em gastos fala com a planilha direto da tela.
- A tela "Detalhes" pede a lista de abas de mês (ação `getMonthSheets`) e, para os meses
  que não estão no celular, só o total da aba (ação `getMonthTotal`, que lê a célula B1,
  mesclada com C1 e com a fórmula `=SUM(B3:B)`).
- Cada linha das abas dos meses tem um ID na coluna **H** (título `ID`, oculta): um número
  inteiro sequencial (1, 2, 3...), único na planilha toda, sempre gerado pelo script. Ao
  gravar um gasto, o script devolve o ID ao app. Uma linha digitada ou colada à mão no
  navegador ganha o ID na hora em que a coluna A recebe uma data (gatilho `onEdit`; se a
  colagem trouxer junto um ID repetido, ele é trocado por um novo). Linhas antigas,
  gravadas por outro script ou com um ID que não é número ganham um na próxima leitura da
  aba. O próximo número fica nas propriedades do documento (`NEXT_ROW_ID`, em
  Configurações do projeto do Apps Script); se ela sumir, o script recomeça depois do
  maior ID que encontrar. A edição de um gasto (ação `updateExpenses`) acha a linha por
  esse ID. Não apague nem altere a coluna H.
- O Apps Script roda com a identidade do dono da planilha (`Executar como: Eu`), então o
  app não autentica com o Google: ele só faz requisições HTTP comuns.
- Toda requisição leva, como `token`, a **senha da célula B2 da aba "Configurações"**. A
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

**Mês encerrado:** ao "Finalizar" um mês na tela Detalhes, o script acrescenta no fim da
aba a linha `encerrado` (A a G mescladas, fundo preto, letra branca em Courier New
negrito). A partir daí a aba fica só para consulta: o script recusa linhas novas, edições
e ressarcimentos nela. As linhas abaixo da `encerrado` são excluídas: ela fica sendo a
última linha da aba (a função `trimClosedMonthSheets` faz isso nas abas que já estavam
encerradas). Para reabrir o mês, apague essa linha à mão na planilha; o app passa
a vê-lo aberto na próxima leitura do mês.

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

## 3. Aba "Configurações": login, senha, Áreas e Formas

Tudo fica na aba **"Configurações"** da planilha. A linha 1 tem os títulos (fundo preto,
letra branca, negrito):

| Coluna | Linha 1 | Da linha 2 em diante |
| ------ | ------- | -------------------- |
| A | `Login` | A2: o login |
| B | `Password` | B2: a senha usada para autorizar o app |
| C | `Áreas` | uma Área por linha (C2, C3, ...) |
| D | `Cor` | a cor de fundo da Área da mesma linha, em hexadecimal (`#3d85c6`) |
| E | `Cor da letra` | a cor da letra da Área da mesma linha (`#ffffff` ou `#000000`) |
| F | `Formas` | uma Forma por linha (F2, F3, ...) |
| G | `Cor` | a cor de fundo da Forma da mesma linha |
| H | `Cor da letra` | a cor da letra da Forma da mesma linha |
| I | `Aceita ressarcimento` | caixa de seleção: a Forma pode receber um ressarcimento |
| J | `Esconde ressarcimento` | caixa de seleção: com essa Forma, o app esconde "Requer ressarcimento?" |

- **Planilha nova (sem a aba):** ao abrir o app pela primeira vez, aparece o popup
  "Configurar Credenciais". Ao confirmar, o script cria a aba com o login e a senha
  informados (e as Áreas e Formas iniciais), e o app guarda login e senha no celular.
- **Planilha que já tem a aba:** se o login e a senha digitados no popup forem os mesmos
  de A2/B2, o app só os guarda no celular (nada muda na planilha) e mostra uma mensagem de
  boas-vindas. Se forem diferentes, o popup avisa que é preciso fazer login em
  **Configurações**: lá, enquanto não houver senha salva no celular, tocar em Login ou em
  Senha abre o popup "Entrar", que confere login e senha com A2/B2 e os guarda no celular.
- **Depois disso**, alterar o login ou a senha no app também altera A2/B2 na planilha. Se
  B2 for alterada à mão, o app para de sincronizar até a senha ser atualizada nele.
- **Planilhas do formato antigo** (A1 `Chave` / B1 `Valor`, login em B2, senha em B3 e
  Áreas em B4) são convertidas sozinhas para este formato na primeira chamada do app,
  mantendo login, senha e Áreas. Uma aba sem as colunas F a J ganha os títulos e as Formas
  iniciais sozinha.

### Áreas (colunas C, D e E)

- A planilha manda na lista: o app adiciona e remove Áreas na tela **Configurações > Áreas**
  (gravando nas colunas C/D/E) e, a cada sincronização, troca a lista do celular pela da
  planilha.
- No app, "Nova Área" oferece a paleta do Google Planilhas (80 cores) ou o código
  hexadecimal do fundo, e a cor da letra (branca ou preta, com a de maior contraste
  sugerida).
- Sem cor em D (ou com uma cor inválida), o fundo é cinza. Sem cor em E, a letra é branca
  ou preta, a que contrastar mais com o fundo (mesma regra no script e no app). Uma aba
  criada antes da coluna E ganha o título `Cor da letra` sozinha.
- Cada nome da coluna C fica pintado com as suas cores, como uma legenda.
- A coluna Área do `modelo` e das abas dos meses tem uma **lista suspensa** que lê
  `Configurações!C2:C`: uma Área acrescentada à mão aparece no menu na hora.
- As **cores** da coluna Área vêm da formatação condicional (uma regra por Área), que o
  script refaz ao mudar as Áreas pelo app e, via o gatilho simples `onEdit`, sempre que
  as colunas C/D/E forem editadas à mão. As cores das "fichas" do menu suspenso não podem
  ser definidas por script.
- Se as colunas C/D/E ficarem vazias, o script grava as Áreas iniciais na próxima leitura.
- Uma Área usada em algum gasto (no celular ou em qualquer aba de mês) não pode ser
  removida pelo app.

### Formas (colunas F a J)

- Funcionam como as Áreas: a planilha manda na lista, o app adiciona e remove na tela
  **Configurações > Formas**, e a sincronização traz o que for editado à mão. A diferença
  é que, no app, adicionar e remover Formas vale na hora (sem internet) e a lista vai para
  a planilha pela fila de envio; se a planilha recusar (Forma com gastos lá), o app
  avisa e volta a seguir a lista da planilha.
- F, G e H seguem as mesmas regras de C, D e E (cores, legenda pintada, formatação
  condicional da coluna Forma das abas dos meses e lista suspensa que lê
  `Configurações!F2:F`).
- I (`Aceita ressarcimento`): só as Formas marcadas aparecem ao marcar um ressarcimento
  como **Ressarcido**.
- Valor de ressarcimento: o script grava sempre negativo o Preço de uma linha cujo Local
  começa com "ressarcimento" (3,00 vira -3,00), ao inserir, ao editar e ao marcar como
  ressarcido. Assim o total da aba (B1) já desconta o que voltou.
- J (`Esconde ressarcimento`): com uma Forma marcada, a tela Adicionar esconde "Requer
  ressarcimento?" (ex.: a Forma de quem já vai pagar o gasto).
- A primeira Forma da lista é a Forma inicial da tela Adicionar.
- Se as colunas F a J ficarem vazias, o script grava as Formas iniciais (ActivoBank,
  Revolut, Coverflex, Thiago, Montepio e Dinheiro).
- Uma Forma usada em algum gasto não pode ser removida pelo app.

Funções que podem ser rodadas à mão no editor do Apps Script (selecione a função e clique
em **Executar**):

- `createConfigSheet`: cria a aba "Configurações" (com as Áreas e Formas iniciais), se ela não
  existir, ou converte uma aba do formato antigo.
- `applyListsToAllSheets`: repinta os nomes das Áreas e das Formas e aplica as listas
  suspensas e as cores no `modelo` e em todas as abas dos meses (o `onEdit` já faz isso a cada edição).
- `applyTemplateColumnWidths`: aplica as larguras atuais das colunas Local e Descrição numa
  aba `modelo` criada por uma versão anterior do script.
- `removeDefaultSheet`: remove a aba padrão vazia ("Página1", "Sheet1" etc.) que o Google cria
  junto com a planilha. Planilhas novas não precisam: o script já a remove ao criar a aba
  "Configurações" e cada aba de mês. Só abas totalmente vazias, que não sejam Configurações,
  `modelo` nem de mês, são removidas.
- `trimClosedMonthSheets`: nas abas de meses encerrados, exclui as linhas abaixo da
  `encerrado`, deixando-a como a última linha da aba.
- `sortAllSheets`: coloca as abas em ordem, da esquerda para a direita: os meses do mais
  recente para o mais antigo (dezembro/2026, novembro/2026, ..., janeiro/2026), depois o
  `modelo` (oculto) e, por último, "Configurações". Planilhas novas não precisam: o script
  já ordena ao criar a aba "Configurações" e cada aba de mês.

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

- A senha fica em texto puro na célula B2, porque o script compara com ela a cada
  requisição. No celular ela é gravada **cifrada** (AES-256-GCM) com uma chave do Android
  Keystore, que não sai do aparelho; uma senha salva por uma versão anterior do app é
  cifrada na primeira leitura.
- Se o banco do app for restaurado noutro celular (ou a chave for apagada), a senha salva
  não pode ser decifrada: o app passa a tratá-la como não configurada. Em
  **Configurações**, use "Alterar Senha" com a senha da célula B2 para salvá-la de novo.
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
