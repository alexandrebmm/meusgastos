package com.bruthi.aleworld.meusgastos.core.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Versão 1 → 2: cria a tabela de credenciais, sem tocar nos gastos já gravados. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `credentials` (
                `id` INTEGER NOT NULL,
                `login` TEXT NOT NULL,
                `password` TEXT NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent(),
        )
    }
}

/**
 * Versão 2 → 3: coluna `reimbursementOfId` em `expenses`, chave estrangeira para o gasto
 * original de uma linha de ressarcimento. Começa vazia: a ligação das linhas já
 * sincronizadas é refeita na próxima leitura da planilha.
 */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE `expenses` ADD COLUMN `reimbursementOfId` INTEGER " +
                "REFERENCES `expenses`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_expenses_reimbursementOfId` " +
                "ON `expenses` (`reimbursementOfId`)",
        )
    }
}

/**
 * Versão 3 → 4: as constantes de [com.bruthi.aleworld.meusgastos.core.model.ExpenseCategory]
 * e [com.bruthi.aleworld.meusgastos.core.model.PaymentMethod] passaram a ter nomes em inglês.
 * Como o banco guarda o nome da constante, os valores já gravados são convertidos aqui.
 * Os rótulos (o que aparece no app e na planilha) não mudaram.
 */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        renameValues(db, column = "category", renames = CATEGORY_RENAMES_3_4)
        renameValues(db, column = "paymentMethod", renames = PAYMENT_METHOD_RENAMES_3_4)
    }
}

/** Nome antigo (em português) → nome novo (em inglês) das Áreas. */
private val CATEGORY_RENAMES_3_4 = mapOf(
    "ALIMENTACAO" to "FOOD",
    "COMUNICACAO" to "COMMUNICATION",
    "DOCUMENTOS" to "DOCUMENTS",
    "EDUCACAO" to "EDUCATION",
    "ESCRITORIO" to "OFFICE",
    "LANCHE" to "SNACK",
    "LAZER" to "LEISURE",
    "MORADIA" to "HOUSING",
    "OUTRO" to "OTHER",
    "OBJETOS" to "OBJECTS",
    "PRESENTE" to "GIFT",
    "PREVIDENCIA" to "PENSION",
    "SAUDE" to "HEALTH",
    "TRANSPORTE" to "TRANSPORT",
    "VESTUARIO" to "CLOTHING",
    "VIAGEM" to "TRAVEL",
)

/** Nome antigo (em português) → nome novo (em inglês) das Formas. */
private val PAYMENT_METHOD_RENAMES_3_4 = mapOf(
    "DINHEIRO" to "CASH",
)

private fun renameValues(db: SupportSQLiteDatabase, column: String, renames: Map<String, String>) {
    renames.forEach { (old, new) ->
        db.execSQL("UPDATE `expenses` SET `$column` = ? WHERE `$column` = ?", arrayOf(new, old))
    }
}

/**
 * Versão 4 → 5: as Áreas deixam de ser fixas no código.
 * - Cria a tabela `categories` com as Áreas iniciais (a primeira sincronização troca pela
 *   lista da coluna C da planilha).
 * - Em `expenses`, a coluna `category` passa a guardar o nome da Área (o mesmo texto da
 *   planilha, ex.: "Alimentação") em vez do nome da antiga constante (ex.: "FOOD").
 */
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `categories` (
                `name` TEXT NOT NULL,
                `backgroundColor` INTEGER NOT NULL,
                `contentColor` INTEGER NOT NULL,
                `position` INTEGER NOT NULL,
                PRIMARY KEY(`name`)
            )
            """.trimIndent(),
        )
        insertDefaultCategories(db)
        CATEGORY_NAMES_4_5.forEach { (constant, name) ->
            db.execSQL(
                "UPDATE `expenses` SET `category` = ? WHERE `category` = ?",
                arrayOf(name, constant),
            )
        }
    }
}

/**
 * Grava as Áreas iniciais na tabela `categories`. Usado pela [MIGRATION_4_5] e na criação
 * do banco (instalação nova), até a primeira sincronização trazer a lista da planilha.
 * Os valores ficam fixos aqui de propósito: uma migração não pode mudar depois de publicada.
 */
fun insertDefaultCategories(db: SupportSQLiteDatabase) {
    DEFAULT_CATEGORIES_4_5.forEachIndexed { position, (name, background, content) ->
        db.execSQL(
            "INSERT OR IGNORE INTO `categories` " +
                "(`name`, `backgroundColor`, `contentColor`, `position`) VALUES (?, ?, ?, ?)",
            arrayOf(name, background, content, position),
        )
    }
}

/** Constante antiga (nome gravado até a versão 4) → nome da Área. */
private val CATEGORY_NAMES_4_5 = mapOf(
    "FOOD" to "Alimentação",
    "COMMUNICATION" to "Comunicação",
    "DOCUMENTS" to "Documentos",
    "EDUCATION" to "Educação",
    "OFFICE" to "Escritório",
    "SNACK" to "Lanche",
    "LEISURE" to "Lazer",
    "HOUSING" to "Moradia",
    "OBJECTS" to "Objetos",
    "OTHER" to "Outro",
    "GIFT" to "Presente",
    "PENSION" to "Previdência",
    "HEALTH" to "Saúde",
    "TRANSPORT" to "Transporte",
    "CLOTHING" to "Vestuário",
    "TRAVEL" to "Viagem",
)

/** Áreas iniciais: nome, fundo e letra (ARGB), em ordem alfabética. */
private val DEFAULT_CATEGORIES_4_5 = listOf(
    Triple("Alimentação", 0xFF3D85C6, 0xFFFFFFFF),
    Triple("Comunicação", 0xFF660000, 0xFFFFFFFF),
    Triple("Documentos", 0xFF783F04, 0xFFFFFFFF),
    Triple("Educação", 0xFF38761D, 0xFFFFFFFF),
    Triple("Escritório", 0xFF134F5C, 0xFFFFFFFF),
    Triple("Lanche", 0xFFCC0000, 0xFFFFFFFF),
    Triple("Lazer", 0xFF00BE00, 0xFFFFFFFF),
    Triple("Moradia", 0xFF7F6000, 0xFFFFFFFF),
    Triple("Objetos", 0xFF6F7E1F, 0xFFFFFFFF),
    Triple("Outro", 0xFFFF9900, 0xFFFFFFFF),
    Triple("Presente", 0xFF00FFFF, 0xFF000000),
    Triple("Previdência", 0xFF674EA7, 0xFFFFFFFF),
    Triple("Saúde", 0xFFCC4125, 0xFFFFFFFF),
    Triple("Transporte", 0xFF073763, 0xFFFFFFFF),
    Triple("Vestuário", 0xFF666666, 0xFFFFFFFF),
    Triple("Viagem", 0xFFFF00FF, 0xFFFFFFFF),
)

/**
 * Versão 5 → 6: as Formas deixam de ser fixas no código.
 * - Cria a tabela `payment_methods` com as Formas iniciais (a primeira sincronização troca
 *   pela lista das colunas F a J da aba Configurações da planilha).
 * - Em `expenses`, a coluna `paymentMethod` passa a guardar o nome da Forma (o mesmo texto
 *   da planilha, ex.: "Dinheiro") em vez do nome da antiga constante (ex.: "CASH").
 */
val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `payment_methods` (
                `name` TEXT NOT NULL,
                `backgroundColor` INTEGER NOT NULL,
                `contentColor` INTEGER NOT NULL,
                `acceptsReimbursement` INTEGER NOT NULL,
                `hidesReimbursement` INTEGER NOT NULL,
                `position` INTEGER NOT NULL,
                PRIMARY KEY(`name`)
            )
            """.trimIndent(),
        )
        insertDefaultPaymentMethods(db)
        PAYMENT_METHOD_NAMES_5_6.forEach { (constant, name) ->
            db.execSQL(
                "UPDATE `expenses` SET `paymentMethod` = ? WHERE `paymentMethod` = ?",
                arrayOf(name, constant),
            )
        }
    }
}

/**
 * Grava as Formas iniciais na tabela `payment_methods`. Usado pela [MIGRATION_5_6] e na
 * criação do banco (instalação nova), até a primeira sincronização trazer a lista da
 * planilha. Valores fixos aqui de propósito: uma migração não pode mudar depois de
 * publicada.
 */
fun insertDefaultPaymentMethods(db: SupportSQLiteDatabase) {
    DEFAULT_PAYMENT_METHODS_5_6.forEachIndexed { position, method ->
        db.execSQL(
            "INSERT OR IGNORE INTO `payment_methods` (`name`, `backgroundColor`, " +
                "`contentColor`, `acceptsReimbursement`, `hidesReimbursement`, `position`) " +
                "VALUES (?, ?, ?, ?, ?, ?)",
            arrayOf(
                method.name,
                method.backgroundColor,
                method.contentColor,
                if (method.acceptsReimbursement) 1 else 0,
                if (method.hidesReimbursement) 1 else 0,
                position,
            ),
        )
    }
}

/** Constante antiga (nome gravado até a versão 5) → nome da Forma. */
private val PAYMENT_METHOD_NAMES_5_6 = mapOf(
    "ACTIVOBANK" to "ActivoBank",
    "REVOLUT" to "Revolut",
    "COVERFLEX" to "Coverflex",
    "THIAGO" to "Thiago",
    "MONTEPIO" to "Montepio",
    "CASH" to "Dinheiro",
)

/** Uma Forma inicial, com cores ARGB e as duas regras de ressarcimento. */
private class DefaultPaymentMethod5To6(
    val name: String,
    val backgroundColor: Long,
    val contentColor: Long,
    val acceptsReimbursement: Boolean = false,
    val hidesReimbursement: Boolean = false,
)

/** Formas iniciais, na ordem da planilha (a primeira vem marcada ao adicionar um gasto). */
private val DEFAULT_PAYMENT_METHODS_5_6 = listOf(
    DefaultPaymentMethod5To6("ActivoBank", 0xFFC9DAF8, 0xFF000000, acceptsReimbursement = true),
    DefaultPaymentMethod5To6("Revolut", 0xFFB7B7B7, 0xFF000000, acceptsReimbursement = true),
    DefaultPaymentMethod5To6("Coverflex", 0xFFE06666, 0xFFFFFFFF),
    DefaultPaymentMethod5To6("Thiago", 0xFFFCE8B2, 0xFF000000, hidesReimbursement = true),
    DefaultPaymentMethod5To6("Montepio", 0xFFFFD966, 0xFF000000, acceptsReimbursement = true),
    DefaultPaymentMethod5To6("Dinheiro", 0xFF93C47D, 0xFF000000),
)

/**
 * Versão 6 → 7: tabela `sheet_months`, com as abas de mês da planilha e o total (célula
 * B1) de cada uma, para a tela "Detalhes" listar os meses que não estão no celular.
 */
val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `sheet_months` (
                `month` TEXT NOT NULL,
                `total` TEXT,
                PRIMARY KEY(`month`)
            )
            """.trimIndent(),
        )
    }
}

/**
 * Versão 7 → 8: colunas `remoteId` (ID da linha na planilha, coluna H) e `editPending`
 * (edição ainda não enviada) em `expenses`. Os gastos já sincronizados recebem o ID na
 * próxima leitura da aba do mês.
 */
val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `expenses` ADD COLUMN `remoteId` TEXT")
        db.execSQL("ALTER TABLE `expenses` ADD COLUMN `editPending` INTEGER NOT NULL DEFAULT 0")
    }
}

/**
 * Versão 8 → 9: a coluna `date` de `expenses` passa de epoch-day (INTEGER, ex.: 20797) para
 * texto "yyyy-MM-dd" (ex.: "2026-12-10"). O SQLite não muda o tipo de uma coluna, então a
 * tabela é recriada: cria `expenses_new` com a estrutura nova, copia os gastos convertendo a
 * data, apaga a antiga e renomeia. Os ids são mantidos, então as ligações de ressarcimento
 * (`reimbursementOfId`) continuam valendo. As chaves estrangeiras ficam desligadas durante
 * as migrações (o Room só as liga ao abrir o banco).
 */
val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `expenses_new` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `date` TEXT NOT NULL,
                `amount` TEXT,
                `paymentMethod` TEXT,
                `category` TEXT NOT NULL,
                `place` TEXT NOT NULL,
                `description` TEXT NOT NULL,
                `synced` INTEGER NOT NULL,
                `createdAt` INTEGER NOT NULL,
                `reimbursementOfId` INTEGER,
                `remoteId` TEXT,
                `editPending` INTEGER NOT NULL,
                FOREIGN KEY(`reimbursementOfId`) REFERENCES `expenses`(`id`)
                    ON UPDATE NO ACTION ON DELETE SET NULL
            )
            """.trimIndent(),
        )
        // date(epochDay * 86400, 'unixepoch') devolve "yyyy-MM-dd".
        db.execSQL(
            """
            INSERT INTO `expenses_new` (`id`, `date`, `amount`, `paymentMethod`, `category`,
                `place`, `description`, `synced`, `createdAt`, `reimbursementOfId`, `remoteId`,
                `editPending`)
            SELECT `id`, date(`date` * 86400, 'unixepoch'), `amount`, `paymentMethod`,
                `category`, `place`, `description`, `synced`, `createdAt`, `reimbursementOfId`,
                `remoteId`, `editPending`
            FROM `expenses`
            """.trimIndent(),
        )
        db.execSQL("DROP TABLE `expenses`")
        db.execSQL("ALTER TABLE `expenses_new` RENAME TO `expenses`")
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_expenses_reimbursementOfId` " +
                "ON `expenses` (`reimbursementOfId`)",
        )
    }
}

/**
 * Versão 9 → 10: a coluna `createdAt` de `expenses` passa de milissegundos (INTEGER) para
 * texto "yyyy-MM-dd HH:mm:ss.SSS" na hora local do celular (ex.: "2026-12-10 01:13:05.123").
 * Mesmo esquema da [MIGRATION_8_9]: recria a tabela, copiando os gastos com a conversão.
 * Esta migração não pode mudar depois de publicada: por isso o SQL fica todo aqui.
 */
val MIGRATION_9_10 = object : Migration(9, 10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `expenses_new` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `date` TEXT NOT NULL,
                `amount` TEXT,
                `paymentMethod` TEXT,
                `category` TEXT NOT NULL,
                `place` TEXT NOT NULL,
                `description` TEXT NOT NULL,
                `synced` INTEGER NOT NULL,
                `createdAt` TEXT NOT NULL,
                `reimbursementOfId` INTEGER,
                `remoteId` TEXT,
                `editPending` INTEGER NOT NULL,
                FOREIGN KEY(`reimbursementOfId`) REFERENCES `expenses`(`id`)
                    ON UPDATE NO ACTION ON DELETE SET NULL
            )
            """.trimIndent(),
        )
        // %f = segundos com milissegundos ("05.123"); 'localtime' porque o app grava
        // LocalDateTime.now(), a hora local.
        db.execSQL(
            """
            INSERT INTO `expenses_new` (`id`, `date`, `amount`, `paymentMethod`, `category`,
                `place`, `description`, `synced`, `createdAt`, `reimbursementOfId`, `remoteId`,
                `editPending`)
            SELECT `id`, `date`, `amount`, `paymentMethod`, `category`, `place`, `description`,
                `synced`, strftime('%Y-%m-%d %H:%M:%f', `createdAt` / 1000.0, 'unixepoch', 'localtime'),
                `reimbursementOfId`, `remoteId`, `editPending`
            FROM `expenses`
            """.trimIndent(),
        )
        db.execSQL("DROP TABLE `expenses`")
        db.execSQL("ALTER TABLE `expenses_new` RENAME TO `expenses`")
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_expenses_reimbursementOfId` " +
                "ON `expenses` (`reimbursementOfId`)",
        )
    }
}

/** Versão 10 → 11: tabela `recurring_expenses`, dos gastos recorrentes (só no celular). */
val MIGRATION_10_11 = object : Migration(10, 11) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `recurring_expenses` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `dayOfMonth` INTEGER NOT NULL,
                `amount` TEXT,
                `paymentMethod` TEXT NOT NULL,
                `category` TEXT NOT NULL,
                `place` TEXT NOT NULL,
                `description` TEXT NOT NULL,
                `mode` TEXT NOT NULL,
                `lastHandledMonth` TEXT
            )
            """.trimIndent(),
        )
    }
}

/** Versão 11 → 12: tabela `budgets`, do orçamento mensal por Área (só no celular). */
val MIGRATION_11_12 = object : Migration(11, 12) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `budgets` (" +
                "`category` TEXT NOT NULL, `monthlyLimit` TEXT NOT NULL, PRIMARY KEY(`category`))",
        )
    }
}

/**
 * Versão 12 → 13: coluna `expectedReimbursement` em `expenses`, com quanto a pessoa deve
 * devolver num ressarcimento. Os ressarcimentos que já existiam ficam sem valor (a
 * confirmar).
 */
val MIGRATION_12_13 = object : Migration(12, 13) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `expenses` ADD COLUMN `expectedReimbursement` TEXT")
    }
}

/**
 * Versão 13 → 14: tabela `pending_operations`, a fila de operações feitas no celular que
 * ainda vão para a planilha (ressarcimentos e Formas). Começa vazia.
 */
val MIGRATION_13_14 = object : Migration(13, 14) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `pending_operations` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `type` TEXT NOT NULL,
                `createdAt` TEXT NOT NULL,
                `sheetMonth` TEXT,
                `originalDate` TEXT,
                `category` TEXT,
                `place` TEXT,
                `description` TEXT,
                `amount` TEXT,
                `paymentMethod` TEXT,
                `newDate` TEXT,
                `name` TEXT,
                `failed` INTEGER NOT NULL,
                `errorCode` TEXT
            )
            """.trimIndent(),
        )
    }
}

/**
 * Versão 14 → 15: coluna `closed` em `sheet_months`, que marca os meses encerrados
 * (finalizados). Nenhum mês começa encerrado: a próxima leitura da planilha traz os que já
 * estiverem.
 */
val MIGRATION_14_15 = object : Migration(14, 15) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `sheet_months` ADD COLUMN `closed` INTEGER NOT NULL DEFAULT 0")
    }
}
