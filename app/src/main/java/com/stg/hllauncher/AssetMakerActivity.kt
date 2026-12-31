package com.stg.hllauncher

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*

class AssetMakerActivity : Activity() {
    private val bg=Color.rgb(5,9,20)
    private val panel=Color.rgb(12,22,42)
    private val blue=Color.rgb(0,180,255)
    private val white=Color.rgb(235,245,255)
    private val prefs by lazy { getSharedPreferences("hl_asset_projects",MODE_PRIVATE) }
    private lateinit var projects:LinearLayout

    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor=bg; window.navigationBarColor=bg
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setBackgroundColor(bg); setPadding(14,12,14,12) }
        root.addView(TextView(this).apply { text="🧊 3D ASSET MAKER"; textSize=22f; typeface=Typeface.DEFAULT_BOLD; setTextColor(blue); setPadding(2,8,2,12) })
        root.addView(TextView(this).apply { text="Create and organise 3D asset project drafts."; setTextColor(white); textSize=13f })
        val types=listOf("Character","Vehicle","Building","Prop","Environment","Other")
        val type=Spinner(this).apply { adapter=ArrayAdapter(this@AssetMakerActivity,android.R.layout.simple_spinner_dropdown_item,types) }
        root.addView(type,LinearLayout.LayoutParams(-1,48).apply { setMargins(0,10,0,6) })
        val create=Button(this).apply { text="＋ CREATE 3D ASSET PROJECT"; setOnClickListener { createDialog(type.selectedItem.toString()) } }
        root.addView(create,LinearLayout.LayoutParams(-1,50))
        root.addView(TextView(this).apply { text="MY 3D PROJECT DRAFTS"; setTextColor(blue); textSize=16f; typeface=Typeface.DEFAULT_BOLD; setPadding(2,16,2,8) })
        val scroll=ScrollView(this)
        projects=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        scroll.addView(projects); root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        root.addView(TextView(this).apply {
            text="This stage stores project metadata only. Mesh editing, sculpting, materials, animation and 3D export are not implemented yet."
            setTextColor(Color.LTGRAY); textSize=11f; setPadding(3,10,3,4)
        })
        setContentView(root); render()
    }

    private fun createDialog(kind:String) {
        val box=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(18,10,18,4) }
        val name=EditText(this).apply { hint="Asset project name"; setSingleLine(true) }
        val notes=EditText(this).apply { hint="What are you making?"; minLines=2 }
        box.addView(name); box.addView(notes)
        android.app.AlertDialog.Builder(this).setTitle("New $kind project").setView(box)
            .setNegativeButton("CANCEL",null).setPositiveButton("SAVE") { _,_ ->
                val n=name.text.toString().trim()
                if(n.isNotEmpty()) {
                    val old=prefs.getString("items","") ?: ""
                    val line="$kind|$n|${notes.text.toString().trim().replace("|"," ")}"
                    prefs.edit().putString("items", if(old.isBlank()) line else "$old\n$line").apply()
                    render()
                } else Toast.makeText(this,"Enter a project name",Toast.LENGTH_SHORT).show()
            }.show()
    }

    private fun render() {
        projects.removeAllViews()
        val lines=(prefs.getString("items","") ?: "").lines().filter { it.isNotBlank() }
        if(lines.isEmpty()) projects.addView(TextView(this).apply { text="No 3D asset drafts yet."; setTextColor(white); setPadding(10,20,10,20) })
        lines.forEachIndexed { index,line ->
            val parts=line.split("|",limit=3)
            val card=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(12,10,12,10); setBackgroundColor(panel) }
            card.addView(TextView(this).apply { text=parts.getOrElse(1){ "Untitled" }; setTextColor(blue); textSize=16f; typeface=Typeface.DEFAULT_BOLD })
            card.addView(TextView(this).apply { text="${parts.getOrElse(0){ "Asset" }} • ${parts.getOrElse(2){ "" }}"; setTextColor(white); textSize=12f; setPadding(0,5,0,5) })
            card.addView(Button(this).apply { text="DELETE DRAFT"; setOnClickListener {
                val next=lines.filterIndexed { i,_ -> i!=index }.joinToString("\n")
                prefs.edit().putString("items",next).apply(); render()
            } })
            projects.addView(card,LinearLayout.LayoutParams(-1,-2).apply { setMargins(0,4,0,4) })
        }
    }
}
