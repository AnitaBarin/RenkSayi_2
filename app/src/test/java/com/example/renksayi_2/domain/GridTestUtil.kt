package com.example.renksayi_2.domain

/** Boşlukla ayrılmış sayılardan oluşan çok satırlı metni grid'e çevirir. */
fun parseGrid(text: String): Array<IntArray> =
    text.trimIndent()
        .lines()
        .filter { it.isNotBlank() }
        .map { line -> line.trim().split(Regex("\\s+")).map(String::toInt).toIntArray() }
        .toTypedArray()

/** assertEquals ile okunaklı karşılaştırma ve hata mesajı için. */
fun Array<IntArray>.toRows(): List<List<Int>> = map { it.toList() }
