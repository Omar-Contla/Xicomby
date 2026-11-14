package com.example.xicomby

import java.text.Normalizer
import java.util.Locale

internal fun TransitRoute.coincide(texto: String): Boolean {
    val query = texto.trim().sinAcentos()
    return (listOf(code, title) + stops).any { query in it.sinAcentos() }
}

private fun String.sinAcentos() = Normalizer.normalize(lowercase(Locale.ROOT), Normalizer.Form.NFD)
    .replace(Regex("\\p{M}+"), "")
