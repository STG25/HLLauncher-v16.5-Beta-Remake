package com.stg.hllauncher

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*
import org.json.JSONArray

class GamesActivity : Activity() {
    private val bg = Color.rgb(5,9,20)
    private val panel = Color.rgb(12,22,42)
    private val blue = Color.rgb(0,180,255)
    private val white = Color.rgb(235,245,255)
    private lateinit var list: LinearLayout
    private lateinit var search: EditText
    private lateinit var games: JSONArray
    private val prefs by lazy { getSharedPreferences("hl_games", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor=bg; window.navigationBarColor=bg
        games = JSONArray(assets.open("games.json").bufferedReader().use { it.readText() })
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setBackgroundColor(bg); setPadding(12,12,12,12) }
        root.addView(TextView(this).apply { text="🎮 GAME LIBRARY  •  55 GAMES"; setTextColor(blue); textSize=21f; typeface=Typeface.DEFAULT_BOLD; setPadding(4,10,4,14) })
        search=EditText(this).apply { hint="Search games…"; setSingleLine(true); setTextColor(white); setHintTextColor(Color.LTGRAY); setBackgroundColor(panel) }
        root.addView(search, LinearLayout.LayoutParams(-1,50))
        val filters=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
        val all=Button(this).apply { text="ALL"; setOnClickListener { render("all") } }
        val fav=Button(this).apply { text="FAVOURITES"; setOnClickListener { render("fav") } }
        filters.addView(all,LinearLayout.LayoutParams(0,48,1f)); filters.addView(fav,LinearLayout.LayoutParams(0,48,1f))
        root.addView(filters)
        val scroll=ScrollView(this)
        list=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        scroll.addView(list); root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        search.addTextChangedListener(object: android.text.TextWatcher {
            override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){}
            override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){render("all")}
            override fun afterTextChanged(s:android.text.Editable?){}
        })
        setContentView(root); render("all")
    }

    private fun render(filter:String) {
        list.removeAllViews()
        val q=search.text?.toString()?.trim()?.lowercase() ?: ""
        for(i in 0 until games.length()) {
            val name=games.getJSONObject(i).getString("name")
            val isFav=prefs.getBoolean(name,false)
            if(!name.lowercase().contains(q) || (filter=="fav" && !isFav)) continue
            val row=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL; setPadding(12,10,8,10); setBackgroundColor(panel) }
            val title=TextView(this).apply { text=name; textSize=15f; setTextColor(white); typeface=Typeface.DEFAULT_BOLD }
            row.addView(title,LinearLayout.LayoutParams(0,-2,1f))
            val star=Button(this).apply { text=if(isFav) "★" else "☆"; setTextColor(blue); setOnClickListener { prefs.edit().putBoolean(name,!isFav).apply(); render(filter) } }
            row.addView(star)
            row.setOnClickListener { showDetails(name) }
            list.addView(row,LinearLayout.LayoutParams(-1,-2).apply { setMargins(0,3,0,3) })
        }
    }

    private fun showDetails(name:String) {
        val box=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(22,18,22,12); setBackgroundColor(panel) }
        box.addView(TextView(this).apply { text=name; textSize=20f; typeface=Typeface.DEFAULT_BOLD; setTextColor(blue) })
        listOf("Game version: Not verified","Mod version: Not available","Mod compatibility: Not verified","Screenshots and videos: Not yet bundled","Comments: Community backend not connected").forEach {
            box.addView(TextView(this).apply { text=it; setTextColor(white); setPadding(0,8,0,8) })
        }
        AlertDialogBuilder.show(this, box)
    }
}

private object AlertDialogBuilder {
    fun show(activity:Activity, view:android.view.View) {
        android.app.AlertDialog.Builder(activity).setView(view).setPositiveButton("CLOSE",null).show()
    }
}
