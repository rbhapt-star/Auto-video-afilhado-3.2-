package com.compraclique.autovideo

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import android.text.InputType

class MainActivity : Activity() {
    private lateinit var productUrl: EditText
    private lateinit var productName: EditText
    private lateinit var script: EditText
    private lateinit var captions: EditText
    private lateinit var status: TextView
    private var originalScript = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(23, 21, 43)
        window.navigationBarColor = android.graphics.Color.rgb(23, 21, 43)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(28))
            setBackgroundColor(0xFFF5F3FA.toInt())
        }
        val scroll = ScrollView(this)
        scroll.addView(page)
        setContentView(scroll)

        page.addView(label("AUTO VÍDEO", 28, 0xFF241B45.toInt(), true))
        page.addView(label("Crie, revise e prepare vídeos de produtos.", 14, 0xFF625B71.toInt()))
        page.addView(space(16))
        page.addView(section("1. Importar produto"))
        productUrl = input("Cole o link do produto (Shopee, Mercado Livre ou outro)")
        page.addView(productUrl)
        productName = input("Nome do produto")
        page.addView(productName)
        val importBtn = button("Analisar produto")
        page.addView(importBtn)
        importBtn.setOnClickListener {
            val url = productUrl.text.toString().trim()
            if (url.isEmpty()) {
                toast("Cole o link do produto primeiro.")
            } else {
                status.text = "Link recebido. A leitura automática do catálogo precisa de uma integração de serviço."
                if (productName.text.isNullOrBlank()) productName.setText("Produto importado")
            }
        }

        page.addView(space(14))
        page.addView(section("2. Geração automática"))
        page.addView(label("Demonstração local do fluxo. A geração real por IA, voz e vídeo exige conectar os serviços descritos no README.", 13, 0xFF625B71.toInt()))
        val generate = button("Gerar roteiro inicial")
        page.addView(generate)
        script = input("Roteiro do vídeo (editável)")
        script.minLines = 5
        script.gravity = Gravity.TOP
        page.addView(script)
        generate.setOnClickListener {
            val name = productName.text.toString().ifBlank { "este produto" }
            val generated = "Conheça $name!\\nVeja os detalhes e confira se ele atende ao que você procura.\\nAcesse o link do produto e confira a oferta disponível.\\nCompra com Clique."
            script.setText(generated)
            originalScript = generated
            status.text = "Roteiro de demonstração criado. Edite o texto antes de compartilhar."
        }

        page.addView(space(14))
        page.addView(section("3. Central de edição"))
        page.addView(label("Texto, legenda e voz podem ser preparados aqui. As opções visuais de avatar e cenas serão conectadas ao motor de vídeo na próxima etapa.", 13, 0xFF625B71.toInt()))
        captions = input("Legendas (editáveis)")
        captions.minLines = 3
        captions.gravity = Gravity.TOP
        page.addView(captions)
        val voice = Spinner(this)
        voice.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
            listOf("Voz feminina 1", "Voz feminina 2", "Voz masculina 1", "Voz masculina 2"))
        page.addView(voice)
        val avatar = Spinner(this)
        avatar.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
            listOf("Avatar apresentador 1", "Avatar apresentador 2", "Sem avatar"))
        page.addView(avatar)
        val restore = button("Restaurar roteiro original")
        page.addView(restore)
        restore.setOnClickListener {
            if (originalScript.isNotEmpty()) script.setText(originalScript)
            status.text = "Versão original do roteiro restaurada."
        }

        page.addView(space(14))
        page.addView(section("4. Prévia e compartilhamento"))
        status = label("Aguardando produto.", 13, 0xFF4D4660.toInt())
        page.addView(status)
        val preview = button("Visualizar texto do vídeo")
        page.addView(preview)
        preview.setOnClickListener {
            val content = script.text.toString()
            if (content.isBlank()) toast("Gere ou escreva um roteiro primeiro.")
            else AlertDialogBuilder.show(this, "Prévia do roteiro", content)
        }
        val export = button("Compartilhar roteiro")
        page.addView(export)
        export.setOnClickListener {
            val content = script.text.toString().trim()
            if (content.isEmpty()) { toast("Não há conteúdo para compartilhar."); return@setOnClickListener }
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, content)
            }
            startActivity(Intent.createChooser(send, "Compartilhar com"))
        }

        page.addView(space(12))
        page.addView(label("Plataformas: Shopee Vídeo • TikTok • Kwai • Instagram • Facebook • YouTube • Mercado Livre", 12, 0xFF625B71.toInt()))
        page.addView(label("Nesta versão inicial, o botão de compartilhar usa o menu do Android. A publicação direta depende de integração/API e autorização de cada plataforma.", 12, 0xFF8A3D2B.toInt()))
    }

    private fun section(text: String) = label(text, 18, 0xFF33265B.toInt(), true)
    private fun label(text: String, size: Int, color: Int, bold: Boolean = false) = TextView(this).apply {
        this.text = text; textSize = size.toFloat(); setTextColor(color)
        if (bold) setTypeface(typeface, Typeface.BOLD)
        setPadding(0, dp(5), 0, dp(7))
    }
    private fun input(hintText: String) = EditText(this).apply {
        hint = hintText; textSize = 15f; setSingleLine(false)
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
        setPadding(dp(12), dp(10), dp(12), dp(10))
        background = android.graphics.drawable.GradientDrawable().apply {
            setColor(0xFFFFFFFF.toInt()); cornerRadius = dp(12).toFloat()
            setStroke(dp(1), 0xFFD9D3E5.toInt())
        }
        layoutParams = LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(8) }
    }
    private fun button(text: String) = Button(this).apply {
        this.text = text; isAllCaps = false; textSize = 15f
        setTextColor(0xFFFFFFFF.toInt())
        backgroundTintList = android.content.res.ColorStateList.valueOf(0xFF6750A4.toInt())
        layoutParams = LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(8) }
    }
    private fun space(n: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(n)) }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
}

private object AlertDialogBuilder {
    fun show(activity: Activity, title: String, message: String) {
        android.app.AlertDialog.Builder(activity).setTitle(title).setMessage(message)
            .setPositiveButton("Fechar", null).show()
    }
}
