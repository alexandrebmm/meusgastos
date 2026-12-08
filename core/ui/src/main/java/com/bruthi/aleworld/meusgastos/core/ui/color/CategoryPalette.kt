package com.bruthi.aleworld.meusgastos.core.ui.color

/**
 * Cores de fundo oferecidas ao criar uma Área (ARGB): a paleta padrão do Google Planilhas,
 * em 8 linhas de 10 cores (cinzas, cores vivas e três tons mais claros e três mais escuros
 * de cada uma), na mesma ordem do seletor de cores da planilha. Outras cores podem ser
 * digitadas em hexadecimal no próprio popup.
 */
val CategoryPalette: List<Long> = listOf(
    // cinzas, do preto ao branco
    0xFF000000, 0xFF434343, 0xFF666666, 0xFF999999, 0xFFB7B7B7,
    0xFFCCCCCC, 0xFFD9D9D9, 0xFFEFEFEF, 0xFFF3F3F3, 0xFFFFFFFF,
    // cores vivas
    0xFF980000, 0xFFFF0000, 0xFFFF9900, 0xFFFFFF00, 0xFF00FF00,
    0xFF00FFFF, 0xFF4A86E8, 0xFF0000FF, 0xFF9900FF, 0xFFFF00FF,
    // claro 3
    0xFFE6B8AF, 0xFFF4CCCC, 0xFFFCE5CD, 0xFFFFF2CC, 0xFFD9EAD3,
    0xFFD0E0E3, 0xFFC9DAF8, 0xFFCFE2F3, 0xFFD9D2E9, 0xFFEAD1DC,
    // claro 2
    0xFFDD7E6B, 0xFFEA9999, 0xFFF9CB9C, 0xFFFFE599, 0xFFB6D7A8,
    0xFFA2C4C9, 0xFFA4C2F4, 0xFF9FC5E8, 0xFFB4A7D6, 0xFFD5A6BD,
    // claro 1
    0xFFCC4125, 0xFFE06666, 0xFFF6B26B, 0xFFFFD966, 0xFF93C47D,
    0xFF76A5AF, 0xFF6D9EEB, 0xFF6FA8DC, 0xFF8E7CC3, 0xFFC27BA0,
    // escuro 1
    0xFFA61C00, 0xFFCC0000, 0xFFE69138, 0xFFF1C232, 0xFF6AA84F,
    0xFF45818E, 0xFF3C78D8, 0xFF3D85C6, 0xFF674EA7, 0xFFA64D79,
    // escuro 2
    0xFF85200C, 0xFF990000, 0xFFB45F06, 0xFFBF9000, 0xFF38761D,
    0xFF134F5C, 0xFF1155CC, 0xFF0B5394, 0xFF351C75, 0xFF741B47,
    // escuro 3
    0xFF5B0F00, 0xFF660000, 0xFF783F04, 0xFF7F6000, 0xFF274E13,
    0xFF0C343D, 0xFF1C4587, 0xFF073763, 0xFF20124D, 0xFF4C1130,
)

/** Quantas cores por linha a paleta tem (como no Google Planilhas). */
const val CATEGORY_PALETTE_COLUMNS = 10
