package com.bruthi.aleworld.meusgastos.core.ui.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Ícones dos gastos que não existem na material-icons-core. Desenhos copiados do Material
 * ("Description": folha com linhas; "FilterList": filtro), para não depender da
 * material-icons-extended.
 */
object ExpenseIcons {

    /** Folha com linhas de texto: usado antes da descrição do gasto. */
    val Description: ImageVector by lazy {
        ImageVector.Builder(
            name = "Description",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).addPath(
            pathData = addPathNodes(
                "M14,2L6,2c-1.1,0 -1.99,0.9 -1.99,2L4,20c0,1.1 0.89,2 1.99,2L18,22" +
                    "c1.1,0 2,-0.9 2,-2L20,8l-6,-6zM16,18L8,18v-2h8v2zM16,14L8,14v-2h8v2z" +
                    "M13,9L13,3.5L18.5,9L13,9z",
            ),
            fill = SolidColor(Color.Black),
        ).build()
    }

    /** Três linhas decrescentes: botão de filtrar a lista. */
    val FilterList: ImageVector by lazy {
        ImageVector.Builder(
            name = "FilterList",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).addPath(
            pathData = addPathNodes("M10,18h4v-2h-4v2zM3,6v2h18L21,6L3,6zM6,13h12v-2L6,11v2z"),
            fill = SolidColor(Color.Black),
        ).build()
    }
}
