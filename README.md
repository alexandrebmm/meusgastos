# MeusGastos

App Android pessoal para registrar gastos no celular e mantê-los numa planilha do Google
Sheets. Funciona offline: tudo é gravado primeiro no aparelho e sincronizado com a
planilha quando houver internet, por meio de um Web App do Google Apps Script.

Para configurar a planilha e compilar o app, veja o [SETUP](SETUP.md).

## Funcionalidades

**Primeiro acesso**
- Sem URL do Apps Script, o guia "Configurar planilha" copia o script para a área de
  transferência, explica como criar a planilha e implantar o script, e leva às
  Configurações para colar a URL.
- Com a URL, o popup "Configurar Credenciais" cria a aba "Configurações" da planilha com
  login e senha. Se a planilha já tiver a aba com o mesmo login e senha, o app só os guarda
  e dá as boas-vindas (Toast); com credenciais diferentes, avisa para fazer login em
  Configurações ("Ir para Configurações").
- Em Configurações, sem senha salva no celular, tocar em Login ou em Senha abre o popup
  "Entrar" (login e senha da planilha, sem os critérios de senha forte). Com a senha
  salva, os dois continuam abrindo "Alterar Login" e "Alterar Senha".

**Adicionar**
- Feita para preencher rápido: o Valor já abre com o cursor e o teclado numérico, em euro
  com máscara de caixa registradora (até € 9.999,99), sem o "0,00" com o campo vazio.
- Data em um toque, com botões grandes: "Hoje" (padrão), "Ontem" ou "Outra data"
  (calendário).
- Forma e Área aparecem como etiquetas coloridas (as cores da planilha): um toque escolhe,
  sem abrir menu. A Forma inicial é a primeira da lista. A Forma mostra só as 3 primeiras
  da lista e "Ver mais" mostra as outras; escolher uma Forma com a lista aberta a recolhe
  na hora. Uma Forma escolhida fora dessas toma o lugar da terceira, então ficam sempre
  só 3 visíveis. A Área mostra só Alimentação, Moradia e
  Transporte (as que existirem na lista) e "Ver mais" mostra as outras; escolher uma Área
  com a lista aberta a recolhe na hora. Uma Área escolhida fora dessas toma o lugar de
  Transporte (ex.: Alimentação, Moradia e Lazer), então ficam sempre só 3 visíveis.
  Escolher a Área não leva o cursor para o Local nem abre o teclado.
- Ao digitar o Local, aparecem os Locais já usados (sem diferenciar maiúsculas nem
  acentos; os que começam com o texto primeiro, depois os mais usados). Cada sugestão
  mostra a Área e a Forma mais usadas com aquele Local, e escolhê-la preenche as duas
  (ex.: "Pingo Doce" → Alimentação e ActivoBank) e leva o cursor para a Descrição. Vale
  também na edição de um gasto.
- "Requer ressarcimento?": cria, junto com o gasto, uma linha de ressarcimento sem valor
  (Local "ressarcimento <nome>", Descrição com o Local do gasto). Marcado, pede só "Quem?";
  o valor a devolver é informado depois, no "Cobrar" (tela "Detalhes") ou ao marcar como
  "Ressarcido". O campo some quando a
  Forma escolhida está marcada como "Esconde ressarcimento".
- Gasto repetido: ao salvar, se já existir um gasto com a mesma data, o mesmo valor e o
  mesmo Local (sem diferenciar maiúsculas), o popup "Gasto repetido?" pergunta antes ("Parece
  repetido: já existe um gasto de € 12,50 em "Pingo Doce" hoje. Salvar mesmo assim?").
  "Cancelar" volta ao formulário sem perder nada. A comparação usa os gastos do celular.
- "Ler recibo" (ícone de câmera na barra superior): tirar foto do recibo ou escolher uma da
  galeria. O app lê o texto no próprio celular (ML Kit, sem internet) e preenche o Valor
  (linha "TOTAL" / "A PAGAR"; sem ela, o maior valor, fora troco e valor entregue), a Data
  (a primeira data do recibo que não seja futura) e o Local (o nome da loja no topo, do jeito
  que foi lido). O que não encontrar fica como estava, e um aviso mostra o que foi lido
  ("Lido do recibo: € 12,50 · 05/12/2026 · "Pingo Doce". Confira antes de salvar.").
  Forma, Área e Descrição continuam por conta do usuário.
- O botão "Salvar" fica fixo embaixo (acima do teclado) e só ativa com tudo preenchido;
  "Concluir" no teclado da Descrição também salva.
- Depois de salvar, o formulário é limpo, mas a Data e a Forma continuam (para lançar
  vários gastos seguidos), e o cursor volta para o Valor.

**Atalhos para "Adicionar"**
- Tocar e segurar no ícone do app mostra o atalho "Novo gasto", que abre direto em
  "Adicionar" (o atalho também pode ser arrastado para a tela inicial).
- Widget "Novo gasto" (1x1, verde, com "+"): na tela inicial, tocar e segurar num espaço
  vazio → Widgets → MeusGastos. Tocar nele abre o app em "Adicionar", mesmo que estivesse
  em outra aba.

**Listar**
- Menu com os meses que têm gastos no celular ou uma aba na planilha (escolher um mês
  que só está na planilha baixa a aba inteira) e a lista do mês escolhido, em duas linhas por gasto
  (dia, Forma, Área, Local, Descrição e Valor).
- Ressarcimentos ficam sempre logo abaixo do gasto original, com fundo diferente.
- Barra superior: sincronizar, mostrar/ocultar valores (olho) e filtrar.
- Gastos (ou edições) ainda não enviados à planilha aparecem com uma nuvem com seta. Com
  algum pendente, ou se a última sincronização falhou, um aviso acima da lista mostra
  quantos são, o que está acontecendo (enviando, esperando a internet ou o motivo da falha,
  ex.: senha errada, URL não configurada) e o botão "Tentar agora".
- Se a planilha recusar uma alteração da fila (ex.: a linha do ressarcimento não existe
  mais, ou uma Forma removida ainda tem gastos lá), aparece uma notificação e, acima da
  lista, um aviso em vermelho com o motivo, "Tentar agora" (volta para a fila) e
  "Descartar" (a próxima leitura da planilha volta a mandar).
- Filtro por Forma e/ou Área (várias opções) e "Ver ressarcimentos pendentes" (só os
  ressarcimentos ainda sem Valor ou sem Forma, cada um com o gasto logo acima).
- Rodapé com o total do mês e, com filtro, a soma filtrada e o percentual do total.
- Tocar num gasto abre os detalhes. Num ressarcimento sem valor, dá para informar Valor e
  Forma e marcá-lo como **Ressarcido**: o valor sugerido é metade do gasto original, a
  Forma só pode ser uma das marcadas como "Aceita ressarcimento", e a data passa a ser a de hoje (no
  celular e na planilha). Funciona sem internet: grava no celular na hora e, se a linha já
  estava na planilha, a mudança entra na fila de envio. O valor do ressarcimento é **sempre gravado negativo** (é dinheiro
  que volta): digitado 3,00, vai para a planilha e para o celular como -3,00, e desconta do
  total do mês e da Área. Editar um ressarcimento mantém o sinal negativo.
- Nos detalhes de um gasto com valor, **Editar** abre a tela "Editar despesa" (o mesmo
  formulário de Adicionar, já preenchido). A Data só pode mudar dentro do mesmo mês. A
  edição vale no celular na hora; se o gasto já estava na planilha, ela vai para lá na
  próxima sincronização (sem internet, fica na fila). A linha é achada pelo ID da coluna H
  (oculta) das abas dos meses.

**Detalhes**
- "A receber" (no topo, se houver ressarcimentos pendentes): uma linha por pessoa, por
  exemplo "Thiago te deve € 5,25 · 2 ressarcimentos pendentes". O valor é a soma do que a
  pessoa deve devolver em cada ressarcimento ainda não recebido ("ressarcimento <nome>"),
  de todos os meses que estão no celular. Esse valor é sempre informado em euros (nunca em
  %), no "Cobrar". Ressarcimentos sem valor
  informado (os antigos e os que vêm da planilha) aparecem como "a confirmar" e não
  entram na soma. Tocar na pessoa mostra cada ressarcimento (data, Local e "€ -3,25 de
  € 6,50": como todo valor de ressarcimento, digitado positivo e exibido e gravado
  negativo; a frase "te deve" continua positiva). "Cobrar" abre um popup para confirmar o valor de cada ressarcimento (com o
  atalho "Metade"; no máximo o valor do gasto) e, em "Enviar pelo WhatsApp", grava os
  valores e abre o WhatsApp com a mensagem pronta (a lista e o total) para escolher o
  contato; sem WhatsApp, abre o "Compartilhar" do Android. Quando o ressarcimento é
  marcado como recebido na "Listar", ele sai da conta.
- Resumo mês a mês: uma linha por mês ("Janeiro/2026" e o total do mês), do mais recente
  para o mais antigo.
- Meses com gastos no celular: o total segue as mesmas regras do rodapé da "Listar" (o
  ressarcimento conta no mês do gasto original), e tocar no mês abre o "Resumo do mês":
  - o total, com o total do mês anterior e a variação ("+12%" em vermelho, "−5%" em
    verde). Se o mês anterior só estiver na planilha, vale o total da aba já trazido em
    "Sincronizar";
  - "Por Área": um gráfico de barras horizontais, uma barra por Área na cor dela, com o
    valor, a % do mês e a variação em relação ao mês anterior ("novo" se não houve gasto
    nela; Áreas que só tiveram gasto no mês anterior aparecem com "−100%"). A variação
    por Área precisa dos gastos do mês anterior no celular. Tocar numa Área abre a
    "Evolução por Área" dela;
  - "Orçamentos" (se alguma Área tiver limite): a barra de progresso de cada uma no mês;
  - "Por Forma": o mesmo gráfico, por Forma, sem a variação;
  - "Ver gastos de <mês>" abre a "Listar" com aquele mês. O botão de olho também vale aqui.
- Abas de mês da planilha que não estão no celular: aparecem com o nome mais apagado e
  o botão "Sincronizar" no lugar do valor. Ele traz só o total da aba (célula B1, mesclada
  com C1), sem os gastos; depois, um botão ao lado do valor o atualiza. Tocar no mês abre
  a "Listar", que baixa a aba inteira para o celular.
- A lista de abas da planilha é atualizada a cada vez que a tela abre (com internet).
- "Finalizar" (meses anteriores ao atual que estão no celular): depois de confirmar, o mês
  fica encerrado — só para consulta. A aba do mês na planilha ganha, no fim, a linha
  "encerrado" (colunas A a G mescladas, fundo preto, letra branca em Courier New
  negrito), e as linhas abaixo dela são excluídas: ela fica sendo a última linha da aba. É offline-first: o mês fica encerrado no celular na hora e a linha vai para a
  planilha pela fila de envio (`SheetsSyncWorker`); se a planilha recusar, o mês volta a
  ficar aberto e o motivo aparece no aviso de sincronização. Só é possível finalizar um
  mês sincronizado (no celular, sem gastos, edições ou ressarcimentos esperando envio) e
  sem ressarcimentos pendentes. Um mês encerrado mostra o cadeado e "encerrado!"; não
  aceita gastos novos (a "Adicionar" avisa na Data), edições nem ressarcimentos, no app e
  na planilha (o script recusa). Um mês encerrado na planilha (por outro celular ou à
  mão) passa a aparecer como encerrado na próxima leitura.
- Botão de olho na barra superior, o mesmo "Ocultar valores" da "Listar".
- "Evolução por Área" (botão no topo da tela, ou tocando numa Área no "Resumo do mês"):
  - escolha da Área (as etiquetas coloridas, em linha rolável) e do período: "6 meses"
    (padrão) ou "12 meses", sempre até o mês atual;
  - a frase da tendência, a partir dos meses completos (o mês atual não entra): "Alimentação
    subindo desde agosto" (2 ou mais meses seguidos subindo), "... caindo desde ...",
    "<mês> acima/abaixo da média dos meses anteriores" (mais de 15% de diferença) ou
    "estável". Precisa de pelo menos 3 meses completos com dados;
  - o gráfico de linhas, na cor da Área. O mês atual é um círculo vazado; o orçamento da
    Área, se houver, é uma linha tracejada vermelha. Os valores vêm dos gastos do celular
    (ressarcimentos inclusive, que descontam);
  - meses que só estão na planilha ficam sem dados (a linha é interrompida), com um aviso;
    tocar neles na lista abre a "Listar" para sincronizá-los;
  - a lista mês a mês (o mais recente em cima), com o valor em vermelho quando passou do
    orçamento. O botão de olho também vale aqui.

**Configurações**
- Tema do app (claro, escuro ou do sistema).
- Login e senha (alterados também na planilha).
- URL do Apps Script: o Web App da planilha usada. Guardada no aparelho; sem ela, vale a
  do `local.properties`. O popup também tem "Copiar script", para criar a planilha depois.
- Áreas: abre a tela "Áreas", com a lista das Áreas e a cor de cada uma. O botão "Nova
  Área" abre um popup que pede o nome, a cor de fundo (paleta de 80 cores do Google
  Planilhas ou código hexadecimal) e a cor da letra (branca ou preta), com prévia da
  etiqueta. Arrastar uma Área para a esquerda pede a confirmação e, confirmada, a remove,
  desde que nenhum gasto a use. As Áreas ficam na aba "Configurações" da planilha
  (colunas C, D e E), que manda na lista: adicionar e remover precisam de internet, e a
  sincronização traz o que for editado à mão.
- Formas: abre a tela "Formas", igual à "Áreas" (lista, arrastar para remover com
  confirmação, botão "Nova Forma"), nas colunas F, G e H. "Nova Forma" tem duas opções a
  mais: "Aceita ressarcimento" (coluna I) e "Esconde ressarcimento" (coluna J). Uma Forma
  usada em algum gasto não pode ser removida. Ao contrário das Áreas, adicionar e remover
  Formas funciona sem internet: vale na hora no celular e vai para a planilha pela fila
  de envio (se lá ainda houver gastos com a Forma removida, a planilha recusa e o app
  avisa).
- Gastos recorrentes: abre a tela "Gastos recorrentes" (renda, internet, ginásio...), com
  o dia do mês, o Local, a Descrição, a Área, a Forma, o valor e o que o app faz no dia.
  O "+" cadastra um; tocar num item edita (o ícone de lixeira exclui, com confirmação).
  Cada um escolhe o que acontece no dia:
  - "Lançar sozinho": o gasto (com valor obrigatório) é gravado e enviado à planilha como
    qualquer outro, e uma notificação avisa;
  - "Só lembrar": uma notificação lembra, e tocar nela abre "Adicionar" já preenchida (a
    data dele neste mês, o valor, se tiver, Forma, Área, Local e Descrição) para conferir
    e salvar. Bom para contas cujo valor muda (luz, água).

  O app confere uma vez por dia (mesmo fechado, pelo WorkManager), ao abrir e ao salvar
  um gasto recorrente. Só o mês atual conta: meses que passaram sem o celular conferir
  (desligado, por exemplo) não são lançados depois. Dias 29 a 31 caem no último dia nos
  meses mais curtos. Um gasto recorrente novo cujo dia já passou neste mês só começa no
  mês que vem. Os gastos recorrentes ficam só no celular (não vão para a planilha); os
  gastos lançados por eles vão. Ao salvar o primeiro, o app pede a permissão de
  notificações (Android 13+); sem ela, os automáticos são lançados mesmo assim, só sem
  aviso.
- Orçamentos: abre a tela "Orçamentos", com todas as Áreas. Tocar numa Área abre um popup
  para definir o limite mensal dela (vazio ou "Remover" tira o limite). As Áreas com limite
  mostram uma barra de progresso do mês atual ("€ 344,00 de € 400,00", a %, e quanto falta
  ou quanto passou): na cor do tema abaixo de 80%, laranja de 80% a 100% e vermelha acima.
  Ao salvar um gasto numa Área que chegou a 80% do limite do mês (ou passou dele), o aviso
  "Despesa salva. Alimentação: 86% do orçamento do mês (€ 344,00 de € 400,00)." aparece no
  lugar do "Despesa salva!". Os limites ficam só no celular. O "Resumo do mês" também mostra
  os orçamentos daquele mês.
- Backup: abre a tela "Backup". "Exportar backup" cria um arquivo JSON
  (`meusgastos-backup-AAAA-MM-DD.json`) no lugar escolhido no seletor do Android (no
  celular, no Google Drive...), com tudo o que só existe no celular: gastos (com as
  ligações de ressarcimento, os não enviados, as edições pendentes e quanto cada pessoa deve
  devolver), gastos recorrentes e orçamentos. Áreas e Formas não vão (vêm da planilha), nem
  a senha. "Importar backup" lê o arquivo, mostra o resumo (data, quantos gastos,
  recorrentes e orçamentos, e um alerta se há gastos deste celular ainda não enviados, que
  se perdem) e, confirmado, troca esses dados pelos do backup e sincroniza.
- "Exibir valores": desligado, os valores exibidos aparecem como `€ •,••`.
- "Biometria": ligada, "Listar" e "Detalhes" mostram uma tela de bloqueio e pedem a
  biometria (digital ou rosto) ou o bloqueio de tela do celular (PIN, padrão ou senha).
  O desbloqueio vale para as duas telas até o app sair da tela (Home, outro app, tela
  apagada); girar o celular não bloqueia. Ligar e desligar também pedem a identificação.
  Sem biometria nem bloqueio de tela no celular, a opção fica desativada.

## Como funciona a sincronização

Tudo o que mexe em gastos é **offline-first**: grava no Room na hora e quem fala com a
planilha é sempre o `SheetsSyncWorker` (um `CoroutineWorker` do WorkManager), que só roda
com internet e tenta de novo sozinho se a rede cair.

1. Gastos novos ficam marcados como pendentes no Room.
2. O `SheetsSyncWorker` envia os pendentes num único POST; o script grava cada um no fim
   da aba do mês (`dezembro/2026`), criando a aba a partir do modelo se preciso.
   Em seguida, envia as edições pendentes (gastos já na planilha editados no celular),
   achando cada linha pelo ID da coluna H.
3. Depois, envia a fila de operações (tabela `pending_operations`), na ordem em que foram
   feitas: os ressarcimentos marcados como "Ressarcido" e as Formas adicionadas ou
   removidas (a lista inteira do celular vai para as colunas F a J). O que a planilha
   recusar de vez fica marcado como recusado, com o motivo, e o app avisa (notificação e
   aviso na "Listar").
4. Depois, lê as Áreas (colunas C a E) e as Formas (colunas F a J) da aba "Configurações"
   e substitui as tabelas de Áreas e de Formas do Room.
5. Por fim, lê a aba do mês e substitui, no Room, os gastos já sincronizados daquele mês.
   Os pendentes nunca são apagados.

A sincronização roda ao abrir o app, depois de salvar um gasto, ao abrir/trocar o mês na
lista e pelo botão de sincronizar.

As linhas da planilha não têm um identificador. Por isso:
- a ligação entre um ressarcimento e o seu gasto (chave estrangeira `reimbursementOfId`
  no Room) é refeita a cada leitura pela posição: o ressarcimento é a linha logo abaixo
  do gasto;
- marcar um ressarcimento como ressarcido localiza a linha na planilha pelo conteúdo
  (Data, Área, Local e Descrição, com Preço e Forma vazios).

## Tecnologias

Kotlin · Jetpack Compose (Material 3) · Navigation 3 · Hilt · Room · DataStore · Biometric ·
Retrofit/OkHttp · WorkManager (CoroutineWorker) · ML Kit (reconhecimento de texto) ·
Google Apps Script.

Single Activity, offline-first, `minSdk` 26, `compileSdk` 36, JVM 17.

## Módulos

| Módulo | Conteúdo |
| ------ | -------- |
| `:app` | `Application`, `MainActivity`, widget, e em `presentation/` a navegação (barra inferior + `NavDisplay`) e o bloqueio por biometria de "Listar" e "Detalhes" |
| `:core:model` | Modelos puros em Kotlin (`Expense`, `PaymentMethod`, `ExpenseCategory`, `MonthlyTotal`, `CategoryBudget`, `BudgetProgress`, `ThemeMode`, `Credentials`, `AppError`) |
| `:core:database` | Room: gastos, credenciais, Áreas, Formas, abas de mês da planilha, gastos recorrentes e orçamentos, DAOs e migrações |
| `:core:network` | Retrofit: API do Apps Script e DTOs; URL das Configurações ou do `local.properties` |
| `:core:data` | Camadas domain (interfaces dos repositórios, resultados e casos de uso compartilhados) e data (repositórios, mappers), `SheetsSyncWorker`, preferências (DataStore: tema, exibir valores, URL do Apps Script), cifragem da senha da planilha (Android Keystore) |
| `:core:ui` | Todos os textos do app (`strings.xml`) e o `UiText`, tema, componentes compartilhados (campo de valor, menus, popup que respeita o teclado, cores de Forma/Área, botão de olho, formato dos valores em euro, pedido de biometria, barra de orçamento, ícones) |
| `:feature:add` | Telas "Adicionar", "Editar despesa" e "Gastos recorrentes" (lista e formulário), sugestões de Local, gastos recorrentes (`RecurringExpensesWorker` diário e notificações), detecção de gasto repetido e leitura da foto do recibo (ML Kit) |
| `:feature:list` | Tela "Listar" (filtro, detalhes, ressarcimento) |
| `:feature:details` | Telas "Detalhes" (total de cada mês e "A receber": ressarcimentos por pessoa e cobrança), "Resumo do mês" (gráficos por Área e Forma, comparação com o mês anterior) e "Evolução por Área" (gráfico de linhas de 6 ou 12 meses, tendência) |
| `:feature:settings` | Tela "Configurações" (e "Áreas", "Formas", "Orçamentos" e "Backup"), popup de configuração inicial e o backup local em JSON (exportar e importar) |

O script da planilha fica em [apps-script/Code.gs](apps-script/Code.gs) e é colado
manualmente no editor do Apps Script. O `:feature:settings` também o empacota como asset,
para o guia do primeiro acesso copiá-lo para o usuário.

## Arquitetura

Arquitetura limpa, com as camadas **data**, **domain** e **presentation** organizadas em
pacotes dentro de cada módulo (a refatoração foi feita por etapas; ver abaixo):

- **domain** — o que o app faz, sem saber de Room, Retrofit nem Compose:
  - `domain.repository`: as interfaces dos repositórios;
  - `domain.model`: resultados e estados das operações (`EditExpenseResult`,
    `SyncStatus`, `ConfigListChangeResult`...); os modelos puros continuam no `:core:model`;
  - `domain.usecase`: um caso de uso por ação (`AddExpenseUseCase`,
    `ObserveCategoriesUseCase`, `SetBudgetUseCase`...), classes com
    `operator fun invoke`, injetadas pelo Hilt.
- **data** — como o app faz: implementações dos repositórios (`repository`), conversões
  entre entidades, DTOs e modelos (`mapper`), sincronização (`sync`), segurança
  (`security`) e módulos do Hilt (`di`).
- **presentation** — telas, ViewModels, estados de tela e navegação de cada feature. Os
  ViewModels falam só com casos de uso, nunca direto com os repositórios.

Dentro de uma feature (ex.: `:feature:add`):

```
feature/add/
  domain/     model/ (PlaceSuggestion, RecurringExpense), repository/ (interfaces), usecase/
  data/       repository/ (implementações com Room), mapper/, recurring/ (worker e notificações)
  di/         módulo do Hilt que liga as interfaces às implementações
  presentation/
              add/, edit/, recurring/ (telas, ViewModels, estados), component/ (campos
              compartilhados), navigation/
```

Quando algo do `:core:data` precisa pedir uma ação de uma feature (ex.: a restauração do
backup pede a conferência dos gastos recorrentes), a interface fica no `:core:data`
(`domain.service`) e a feature a implementa no módulo do Hilt dela.

O que é usado por mais de uma feature fica no `:core:data` (gastos, Áreas, Formas,
credenciais, preferências, totais por mês e orçamentos). O que é de uma feature só fica
no módulo dela.

Etapas da refatoração:

1. `:core:data` em `domain` / `data` e casos de uso compartilhados — **feita**.
2. `:feature:add` (inclui sugestões de Local e gastos recorrentes) — **feita**.
3. `:feature:list` — **feita**. Não tem camada data própria: usa os repositórios do `:core:data`.
4. `:feature:details` (inclui ressarcimentos por pessoa) — **feita**.
5. `:feature:settings` (inclui backup) — **feita**.
6. `:app` — **feita**. A `MainActivity`, o `MeusGastosApp` e o widget continuam no pacote
   raiz (os nomes estão no `AndroidManifest.xml`; mudá-los quebraria atalhos e widgets já
   colocados na tela inicial); a navegação e o bloqueio por biometria foram para
   `presentation/`.

## Convenções do código

- Comentários, textos e formatos sempre em **português do Brasil** (`Locale("pt", "BR")`).
- Identificadores (classes, funções, variáveis, constantes de enum, nomes de testes)
  sempre em **inglês**, no app e no `Code.gs`. As constantes de enum gravadas no Room
  (`ExpenseCategory`, `PaymentMethod`) só mudam de nome com uma migração que converta os
  valores já gravados (ex.: `MIGRATION_3_4`); os rótulos em pt-BR continuam os mesmos.
- Datas no Room são `LocalDate` no código e texto `yyyy-MM-dd` no banco (ex.:
  `2026-12-10`), pelo `LocalDateConverter` do `:core:database`. Nesse formato a ordem do
  texto é a das datas, então `ORDER BY` e `BETWEEN` funcionam direto, e o mês é
  `substr(date, 1, 7)`.
- Data e hora no Room são `LocalDateTime` no código e texto `yyyy-MM-dd HH:mm:ss.SSS` no
  banco, na hora local (ex.: `createdAt` = `2026-12-10 01:13:05.123`), pelo
  `LocalDateTimeConverter`.
- Forma e Área aparecem sempre como etiquetas coloridas (`PaymentMethodTag` /
  `CategoryTag`, no `:core:ui`), com o fundo e a cor da letra da planilha, em qualquer
  tela ou popup; nunca como texto simples.
- Todo composable tem `@Preview` no fim do arquivo, entre `// region Preview` e
  `// endregion`, recebendo os dados por `@PreviewParameter`. Os
  `PreviewParameterProvider` ficam num pacote `dataprovider` ao lado do composable.
- Telas divididas em `XxxScreen` (com ViewModel) e `XxxContent` (sem ViewModel, usado
  nos previews).
- Nenhum texto exibido fica no código: todos estão num único arquivo,
  `core/ui/src/main/res/values/strings.xml` (inclusive o nome do app, o atalho e o widget),
  e os módulos usam `com.bruthi.aleworld.meusgastos.core.ui.R`. Contagens usam `<plurals>`
  (em pt-BR o Android trata o zero como singular; onde isso importa, o código escolhe a
  forma). Fora das telas:
  - ViewModels e formatadores devolvem `UiText` (`core.ui.text`), resolvido na tela com
    `asString()`;
  - domínio e dados devolvem só o motivo das falhas (`AppError` no `:core:model`, e tipos
    próprios como `BackupError` e `ReceiptReadFailure`), e a apresentação escolhe o texto
    (`AppError.toUiText()`);
  - nos testes de unidade, `resolveForTest()` lê o `strings.xml` para conferir o texto real.
  Ficam no código só formatos e símbolos (`€`, `%`, padrões de data), os dados de exemplo
  dos previews e as palavras usadas para ler recibos.

## Testes

```bash
./gradlew test
```

Testes unitários em `core/data` (totais por mês, cifragem da senha, orçamentos, códigos de erro da sincronização), `feature/add` (formulário, gasto repetido, sugestões de Local, regras dos gastos recorrentes, leitura do recibo), `feature/list` (filtro,
totais, ressarcimento, formatação), `feature/details` (nome do mês, resumo do mês, evolução e tendência por Área, ressarcimentos por pessoa, mensagem de cobrança) e `feature/settings`
(regras de senha, configuração inicial, arquivo e textos do backup).
