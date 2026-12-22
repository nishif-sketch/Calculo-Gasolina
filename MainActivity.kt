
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
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.asin
import kotlin.math.sqrt
import kotlin.math.PI

class MainActivity : Activity() {

    private lateinit var campoAntes: EditText
    private lateinit var campoDepois: EditText
    private lateinit var resultadoTotal: TextView

    private val azul = Color.rgb(5, 58, 125)
    private val azulClaro = Color.rgb(20, 112, 220)
    private val fundo = Color.rgb(225, 239, 255)
    private val branco = Color.WHITE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            montarTela()
        } catch (erro: Exception) {
            mostrarErro(erro)
        }
    }

    private fun montarTela() {

        val principal = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(fundo)
            setPadding(dp(16), dp(18), dp(16), dp(18))
        }

        val titulo = TextView(this).apply {
            text = "CÁLCULO\nGASOLINA"
            textSize = 30f
            setTextColor(branco)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(12), dp(28), dp(12), dp(28))
            background = fundoArredondado(azul, 20)
        }

        principal.addView(
            titulo,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(145)
            )
        )

        adicionarEspaco(principal, 18)

        val painel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(18), dp(16), dp(18))
            background = fundoArredondado(branco, 18)
        }

        campoAntes = criarCampo(
            painel,
            "ANTES",
            "Digite o antes"
        )

        adicionarEspaco(painel, 18)

        campoDepois = criarCampo(
            painel,
            "DEPOIS",
            "Digite o depois"
        )

        principal.addView(
            painel,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        adicionarEspaco(principal, 20)

        val tituloTotal = TextView(this).apply {
            text = "TOTAL"
            textSize = 22f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(branco)
            setPadding(dp(12), dp(14), dp(12), dp(14))
            background = fundoArredondado(azul, 14)
        }

        principal.addView(
            tituloTotal,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        resultadoTotal = TextView(this).apply {
            text = "0,000"
            textSize = 34f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(azul)
            setPadding(dp(12), dp(28), dp(12), dp(28))
            background = fundoArredondado(branco, 16)
        }

        principal.addView(
            resultadoTotal,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(105)
            )
        )

        adicionarEspaco(principal, 20)

        val limpar = Button(this).apply {
            text = "LIMPAR CAMPOS"
            textSize = 17f
            setTextColor(branco)
            isAllCaps = false
            background = fundoArredondado(azulClaro, 14)

            setOnClickListener {
                campoAntes.text.clear()
                campoDepois.text.clear()
                resultadoTotal.text = "0,000"
            }
        }

        principal.addView(
            limpar,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(58)
            )
        )

        val observacao = TextView(this).apply {
            text = "Preencha as medições ANTES e DEPOIS. O TOTAL será calculado automaticamente."
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(azul)
            setPadding(dp(10), dp(18), dp(10), dp(10))
        }

        principal.addView(observacao)

        val scroll = ScrollView(this).apply {
            fillViewport = true
            addView(
                principal,
                ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }

        setContentView(scroll)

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

    private fun criarCampo(
        painel: LinearLayout,
        rotulo: String,
        dica: String
    ): EditText {

        val coluna = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val texto = TextView(this).apply {
            text = rotulo
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(azul)
        }

        coluna.addView(texto)

        val entrada = EditText(this).apply {
            hint = dica
            textSize = 20f
            setTextColor(Color.BLACK)
            setHintTextColor(Color.GRAY)
            gravity = Gravity.CENTER

            inputType = InputType.TYPE_CLASS_NUMBER or
                InputType.TYPE_NUMBER_FLAG_DECIMAL or
                InputType.TYPE_NUMBER_FLAG_SIGNED

            singleLine = true

            background = fundoArredondado(
                Color.rgb(245, 249, 255),
                12
            )

            setPadding(dp(12), dp(8), dp(12), dp(8))
        }

        coluna.addView(
            entrada,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(58)
            )
        )

        painel.addView(
            coluna,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        return entrada
    }

    // Fórmula original da planilha Excel
    private fun formula(medicao: Double): Double? {

        if (!medicao.isFinite()) return null

        if (medicao < 0.0 || medicao > 0.975) {
            return null
        }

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

    private fun atualizarResultado() {

        val textoAntes = campoAntes.text.toString()
            .trim()
            .replace(",", ".")

        val textoDepois = campoDepois.text.toString()
            .trim()
            .replace(",", ".")

        val antes = if (textoAntes.isEmpty()) {
            0.0
        } else {
            textoAntes.toDoubleOrNull()
        }

        val depois = if (textoDepois.isEmpty()) {
            0.0
        } else {
            textoDepois.toDoubleOrNull()
        }

        if (antes == null || depois == null) {
            resultadoTotal.text = "Valor inválido"
            return
        }

        val valorAntes = formula(antes)
        val valorDepois = formula(depois)

        if (valorAntes == null || valorDepois == null) {
            resultadoTotal.text = "Medição inválida"
            return
        }

        val total = valorAntes - valorDepois

        val simbolos = DecimalFormatSymbols(
            Locale("pt", "BR")
        )

        val formato = DecimalFormat(
            "#,##0.000",
            simbolos
        )

        resultadoTotal.text = formato.format(total)
    }

    private fun mostrarErro(erro: Exception) {

        val mensagem = TextView(this).apply {
            text = "ERRO AO ABRIR O APLICATIVO\n\n" +
                erro.toString() + "\n\n" +
                erro.stackTraceToString()

            textSize = 14f
            setTextColor(Color.RED)
            setPadding(dp(20), dp(20), dp(20), dp(20))
        }

        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.WHITE)
            addView(mensagem)
        }

        setContentView(scroll)
    }

    private fun fundoArredondado(
        cor: Int,
        raio: Int
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(cor)
            cornerRadius = dp(raio).toFloat()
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

    private fun dp(valor: Int): Int {
        return (
            valor * resources.displayMetrics.density
        ).toInt()
    }
}
