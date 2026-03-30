package com.example.intelliclass

import android.text.Html
import android.text.Spanned
import androidx.core.text.HtmlCompat

object QuestionFormatter {

    // For question bodies (multi-line, bold numbers etc.)
    fun renderQuestion(raw: String): Spanned {
        val safe = escape(raw)
            .replace("\r\n", "\n")
            .replace("\r", "\n")
            .replace("\n\n", "<br/><br/>")
            .replace("\n", "<br/>")
            .pipe(::symbols)
            .pipe(::exponents)
        return HtmlCompat.fromHtml(safe, HtmlCompat.FROM_HTML_MODE_LEGACY)
    }

    // For options and short inline parts
    fun renderInline(raw: String): Spanned {
        val safe = escape(raw).pipe(::symbols).pipe(::exponents)
        return HtmlCompat.fromHtml(safe, HtmlCompat.FROM_HTML_MODE_LEGACY)
    }

    // For teacher preview card
    fun renderPreview(index: Int, q: QuestionModel): Spanned {
        val body = renderQuestion("${index}. ${q.question}")
        val opt = """
            <br/>A) ${escape(q.optiona)}&nbsp;&nbsp;&nbsp;B) ${escape(q.optionb)}<br/>
            C) ${escape(q.optionc)}&nbsp;&nbsp;&nbsp;D) ${escape(q.optiond)}<br/>
            <b>✔ Correct: ${q.answer}</b>
        """.trimIndent()
        return HtmlCompat.fromHtml(body.toString() + opt, HtmlCompat.FROM_HTML_MODE_LEGACY)
    }

    // ---------- helpers ----------
    private fun escape(s: String): String = Html.escapeHtml(s)

    // replace symbols like * with ×, / with ÷, ->≥≤ etc.
    private fun symbols(s: String): String = s
        .replace("&ast;".toRegex(), "×")
        .replace("\\*".toRegex(), "×")
        .replace("/".toRegex(), "÷")
        .replace("-->".toRegex(), "→")
        .replace(">=".toRegex(), "≥")
        .replace("<=".toRegex(), "≤")
        .replace("&lt;=&gt;".toRegex(), "⇔")

    // x^2 -> x², y^3 -> y³ (simple superscript mapping)
    private fun exponents(s: String): String {
        val sup = mapOf('0' to '⁰','1' to '¹','2' to '²','3' to '³','4' to '⁴',
            '5' to '⁵','6' to '⁶','7' to '⁷','8' to '⁸','9' to '⁹')
        val regex = Regex("""\^(\d)""")
        return s.replace(regex) { m -> sup[m.groupValues[1][0]]?.toString() ?: m.value }
    }

    // tiny pipe util for readability
    private inline fun String.pipe(f: (String) -> String) = f(this)
}
