
package br.com.calculogasolina

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.TextWatcher
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.asin
import kotlin.math.PI
import kotlin.math.sqrt

class MainActivity : Activity() {

    private lateinit var campoAntes: EditText
    private lateinit var campoDepois: EditText
    private lateinit var resultadoTotal: TextView

    private val azul = Color.rgb(5, 58, 125)
    private val azulEscuro = Color.rgb(7, 45, 94)
    private val azulClaro = Color.rgb(234, 241, 250)
    private val branco = Color.WHITE
    private val cinza = Color.rgb(110, 125, 145)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        montarTela()
    }

    private fun montarTela() {

        val tela = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setBackgroundColor(azul)
            setPadding(22, 24, 22, 24)
        }

        val rolagem = ScrollView(this).apply {
            isFillViewport = true
            addView(tela)
        }

        val icone = TextView(this).apply {
            text = "⛽"
            textSize = 42f
            gravity = Gravity.CENTER
        }

        tela.addView(icone)

        val titulo = TextView(this).apply {
            text = "CÁLCULO GASOLINA"
            textSize = 25f
            setTextColor(branco)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        tela.addView(titulo)

        val subtitulo = TextView(this).apply {
            text = "SISTEMA DE MEDIÇÃO E CÁLCULO"
            textSize = 11f
            setTextColor(Color.rgb(215, 230, 250))
            gravity = Gravity.CENTER
            setPadding(0, 5, 0, 22)
        }

        tela.addView(subtitulo)

        val painel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 24, 22, 22)
            background = fundo(branco, 22)
        }

        tela.addView(
            painel,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        val tituloMedicoes = TextView(this).apply {
            text = "MEDIÇÕES"
            textSize = 19f
            setTextColor(azulEscuro)
            typeface = Typeface.DEFAULT_BOLD
        }

        painel.addView(tituloMedicoes)

        val linha = View(this).apply {
            setBackgroundColor(Color.rgb(220, 228, 238))
        }

        val linhaParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 2
        )
        linhaParams.setMargins(0, 12, 0, 18)
        painel.addView(linha, linhaParams)

        campoAntes = criarCampo("Informe a medição ANTES")
        campoDepois = criarCampo("Informe a medição DEPOIS")

        adicionarCampo(painel, "ANTES", campoAntes)
        adicionarCampo(painel, "DEPOIS", campoDepois)

        val caixaResultado = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(15, 20, 15, 20)
            background = fundo(azulClaro, 16)
        }

        val resultadoTitulo = TextView(this).apply {
            text = "RESULTADO TOTAL"
            textSize = 16f
            setTextColor(azulEscuro)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        caixaResultado.addView(resultadoTitulo)

        resultadoTotal = TextView(this).apply {
            text = "0,00"
            textSize = 34f
            setTextColor(azul)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 5)
        }

        caixaResultado.addView(resultadoTotal)

        val unidade = TextView(this).apply {
            text = "ANTES - DEPOIS"
            textSize = 12f
            setTextColor(cinza)
            gravity = Gravity.CENTER
        }

        caixaResultado.addView(unidade)

        val resultadoParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        resultadoParams.setMargins(0, 20, 0, 18)

        painel.addView(caixaResultado, resultadoParams)

        val botaoLimpar = Button(this).apply {
            text = "LIMPAR CAMPOS"
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(branco)
            background = fundo(azul, 12)
            isAllCaps = false
        }

        painel.addView(
            botaoLimpar,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                55
            )
        )

        val rodape = TextView(this).apply {
            text = "CÁLCULO AUTOMÁTICO\nMEDIÇÃO DE 0 A 0,975"
            textSize = 11f
            setTextColor(Color.rgb(215, 230, 250))
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 0)
        }

        tela.addView(rodape)

        val observador = object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                atualizarCalculo()
            }

            override fun afterTextChanged(s: Editable?) {}
        }

        campoAntes.addTextChangedListener(observador)
        campoDepois.addTextChangedListener(observador)

        botaoLimpar.setOnClickListener {
            campoAntes.text.clear()
            campoDepois.text.clear()
            resultadoTotal.text = "0,00"
            campoAntes.error = null
            campoDepois.error = null
        }

        setContentView(rolagem)
    }

    private fun criarCampo(dica: String): EditText {

        return EditText(this).apply {
            hint = dica
            textSize = 18f
            setTextColor(azulEscuro)
            setHintTextColor(Color.rgb(155, 165, 180))
            inputType =
                InputType.TYPE_CLASS_NUMBER or
                InputType.TYPE_NUMBER_FLAG_DECIMAL
            singleLine = true
            gravity = Gravity.CENTER_VERTICAL
            setPadding(14, 10, 14, 10)
            background = fundo(
                Color.rgb(248, 250, 253), 10,
                Color.rgb(190, 205, 225)
            )
        }
    }

    private fun adicionarCampo(
        painel: LinearLayout,
        nome: String,
        campo: EditText
    ) {

        val rotulo = TextView(this).apply {
            text = nome
            textSize = 15f
            setTextColor(azulEscuro)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 12, 0, 5)
        }

        painel.addView(rotulo)

        painel.addView(
            campo,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                58
            )
        )
    }

    private fun atualizarCalculo() {

        campoAntes.error = null
        campoDepois.error = null

        val textoAntes = campoAntes.text.toString().trim()
        val textoDepois = campoDepois.text.toString().trim()

        val antes = converterEntrada(textoAntes)
        val depois = converterEntrada(textoDepois)

        if (antes == null) {
            campoAntes.error = "Digite um valor entre 0 e 0,975"
            resultadoTotal.text = "—"
            return
        }

        if (depois == null) {
            campoDepois.error = "Digite um valor entre 0 e 0,975"
            resultadoTotal.text = "—"
            return
        }

        // Somente DEPOIS preenchido: total zero.
        // ANTES preenchido: ANTES menos DEPOIS.
        val total = if (textoAntes.isNotEmpty()) {
            val volumeAntes = formula(antes)
            val volumeDepois = formula(depois)

            volumeAntes - volumeDepois
        } else {
            0.0
        }

        val simbolos = DecimalFormatSymbols(Locale("pt", "BR"))
        val formato = DecimalFormat("#,##0.00", simbolos)

        resultadoTotal.text = formato.format(total)
    }

    private fun converterEntrada(texto: String): Double? {

        if (texto.isEmpty()) return 0.0

        val normalizado = texto.replace(",", ".")
        val valor = normalizado.toDoubleOrNull() ?: return null

        if (!valor.isFinite()) return null
        if (valor < 0.0 || valor > 0.975) return null

        return valor
    }

    private fun formula(medicao: Double): Double {

        val x = 2.0 * medicao / 0.975
        val raiz = sqrt(x * (2.0 - x))

        val calculo =
            asin(x - 1.0) +
            PI / 2.0 +
            (x - 1.0) * raiz

        return (
            3.07 * 0.975 * 0.975 / 4.0 * calculo
        ) * 1000.0
    }

    private fun fundo(
        cor: Int,
        raio: Int,
        borda: Int? = null
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(cor)
            cornerRadius = raio * resources.displayMetrics.density
            if (borda != null) {
                setStroke(1, borda)
            }
        }
    }
}
