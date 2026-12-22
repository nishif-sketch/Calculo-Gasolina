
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
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.sqrt

class MainActivity : Activity() {

    private lateinit var campoAntes: EditText
    private lateinit var campoDepois: EditText
    private lateinit var resultado: TextView
    private lateinit var mensagemErro: TextView

    private val azul = Color.rgb(5, 58, 125)
    private val azulClaro = Color.rgb(35, 105, 190)
    private val branco = Color.WHITE
    private val cinza = Color.rgb(90, 100, 115)
    private val vermelho = Color.rgb(190, 35, 35)

    private val formato = DecimalFormat(
        "#,##0.00",
        DecimalFormatSymbols(Locale("pt", "BR"))
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        criarTela()
    }

    private fun criarTela() {

        val rolagem = ScrollView(this).apply {
            setBackgroundColor(azul)
            isFillViewport = true
        }

        val principal = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(20), dp(28), dp(20), dp(28))
        }

        val titulo = TextView(this).apply {
            text = "CÁLCULO GASOLINA"
            textSize = 25f
            setTextColor(branco)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, dp(25))
        }

        principal.addView(
            titulo,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        val painel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(25), dp(20), dp(25))
            background = fundo(branco, 22)
            elevation = dp(5).toFloat()
        }

        val subtitulo = TextView(this).apply {
            text = "CONTROLE DE VOLUME"
            textSize = 17f
            setTextColor(azul)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        painel.addView(subtitulo)
        adicionarEspaco(painel, 25)

        painel.addView(rotulo("ANTES"))
        campoAntes = criarCampo("Informe a medição ANTES")
        painel.addView(campoAntes)

        adicionarEspaco(painel, 20)

        painel.addView(rotulo("DEPOIS"))
        campoDepois = criarCampo("Informe a medição DEPOIS")
        painel.addView(campoDepois)

        adicionarEspaco(painel, 25)

        val tituloResultado = TextView(this).apply {
            text = "RESULTADO TOTAL"
            textSize = 17f
            setTextColor(azul)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        painel.addView(tituloResultado)
        adicionarEspaco(painel, 10)

        val caixaResultado = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(20), dp(12), dp(20))
            background = fundo(Color.rgb(230, 240, 252), 15)
        }

        resultado = TextView(this).apply {
            text = "0,00"
            textSize = 34f
            setTextColor(azul)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val unidade = TextView(this).apply {
            text = "VOLUME TOTAL"
            textSize = 12f
            setTextColor(cinza)
            gravity = Gravity.CENTER
        }

        caixaResultado.addView(resultado)
        caixaResultado.addView(unidade)

        painel.addView(
            caixaResultado,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        adicionarEspaco(painel, 12)

        mensagemErro = TextView(this).apply {
            text = ""
            textSize = 13f
            setTextColor(vermelho)
            gravity = Gravity.CENTER
        }

        painel.addView(mensagemErro)

        adicionarEspaco(painel, 20)

        val botaoLimpar = Button(this).apply {
            text = "LIMPAR CAMPOS"
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(branco)
            background = fundo(azul, 12)
            backgroundTintList = null
            isAllCaps = false
            setPadding(dp(10), dp(12), dp(10), dp(12))
            setOnClickListener {
                campoAntes.text.clear()
                campoDepois.text.clear()
                mensagemErro.text = ""
                resultado.text = "0,00"
            }
        }

        painel.addView(
            botaoLimpar,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        adicionarEspaco(painel, 15)

        val informacao = TextView(this).apply {
            text = "Digite as medições entre 0 e 0,975.\nO cálculo é atualizado automaticamente."
            textSize = 12f
            setTextColor(cinza)
            gravity = Gravity.CENTER
        }

        painel.addView(informacao)

        principal.addView(
            painel,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        rolagem.addView(principal)
        setContentView(rolagem)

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
                atualizarResultado()
            }

            override fun afterTextChanged(s: Editable?) {}
        }

        campoAntes.addTextChangedListener(observador)
        campoDepois.addTextChangedListener(observador)
    }

    private fun criarCampo(dica: String): EditText {

        return EditText(this).apply {
            hint = dica
            textSize = 18f
            setTextColor(Color.BLACK)
            setHintTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            isSingleLine = true
            inputType =
                InputType.TYPE_CLASS_NUMBER or
                InputType.TYPE_NUMBER_FLAG_DECIMAL

            imeOptions = EditorInfo.IME_ACTION_NEXT

            setPadding(dp(12), dp(12), dp(12), dp(12))
            background = fundo(
                Color.rgb(245, 247, 250),
                12
            )
        }
    }

    private fun rotulo(texto: String): TextView {
        return TextView(this).apply {
            text = texto
            textSize = 16f
            setTextColor(azul)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.START
        }
    }

    private fun adicionarEspaco(
        layout: LinearLayout,
        altura: Int
    ) {
        val espaco = View(this)
        layout.addView(
            espaco,
            LinearLayout.LayoutParams(
                1,
                dp(altura)
            )
        )
    }

    private fun fundo(
        cor: Int,
        raio: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(cor)
            cornerRadius = dp(raio).toFloat()
        }
    }

    private fun dp(valor: Int): Int {
        return (valor * resources.displayMetrics.density).toInt()
    }

    // Fórmula original da planilha Excel
    private fun formula(medicao: Double): Double {

        val x = 2.0 * medicao / 0.975

        val raiz = sqrt(x * (2.0 - x))

        val calculo =
            asin(x - 1.0) +
            PI / 2.0 +
            (x - 1.0) * raiz

        return (
            3.07 *
            0.975 *
            0.975 /
            4.0 *
            calculo
        ) * 1000.0
    }

    private fun atualizarResultado() {

        val textoAntes = campoAntes.text.toString()
            .trim()
            .replace(",", ".")

        val textoDepois = campoDepois.text.toString()
            .trim()
            .replace(",", ".")

        mensagemErro.text = ""

        val antes: Double? = if (textoAntes.isEmpty()) {
            null
        } else {
            textoAntes.toDoubleOrNull()
        }

        val depois: Double? = if (textoDepois.isEmpty()) {
            null
        } else {
            textoDepois.toDoubleOrNull()
        }

        if (textoAntes.isNotEmpty() && antes == null) {
            mensagemErro.text = "Valor inválido no campo ANTES."
            resultado.text = "0,00"
            return
        }

        if (textoDepois.isNotEmpty() && depois == null) {
            mensagemErro.text = "Valor inválido no campo DEPOIS."
            resultado.text = "0,00"
            return
        }

        if (antes != null && (antes < 0.0 || antes > 0.975)) {
            mensagemErro.text = "ANTES deve estar entre 0 e 0,975."
            resultado.text = "0,00"
            return
        }

        if (depois != null && (depois < 0.0 || depois > 0.975)) {
            mensagemErro.text = "DEPOIS deve estar entre 0 e 0,975."
            resultado.text = "0,00"
            return
        }

        val total = if (antes != null) {
            val volumeAntes = formula(antes)
            val volumeDepois = depois?.let { formula(it) } ?: 0.0

            volumeAntes - volumeDepois
        } else {
            0.0
        }

        resultado.text = formato.format(total)
    }
}
