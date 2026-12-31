package com.stg.hllauncher

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.widget.*
import org.json.JSONArray

class MarketplaceActivity : Activity() {
    private val bg=Color.rgb(5,9,20)
    private val panel=Color.rgb(12,22,42)
    private val blue=Color.rgb(0,180,255)
    private val white=Color.rgb(235,245,255)
    private lateinit var list:LinearLayout
    private lateinit var search:EditText
    private lateinit var entries:JSONArray

    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor=bg; window.navigationBarColor=bg
        entries=JSONArray(assets.open("marketplace_demo.json").bufferedReader().use { it.readText() })
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setBackgroundColor(bg); setPadding(14,12,14,12) }
        root.addView(TextView(this).apply { text="🛍 ASSET MARKETPLACE"; textSize=22f; typeface=Typeface.DEFAULT_BOLD; setTextColor(blue); setPadding(2,8,2,10) })
        root.addView(TextView(this).apply { text="Illustrative sample listings — no downloads are available."; setTextColor(Color.LTGRAY); textSize=12f })
        search=EditText(this).apply { hint="Search sample assets…"; setSingleLine(true); setTextColor(white); setHintTextColor(Color.LTGRAY); setBackgroundColor(panel) }
        root.addView(search,LinearLayout.LayoutParams(-1,48).apply { setMargins(0,10,0,8) })
        val scroll=ScrollView(this); list=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        scroll.addView(list); root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        search.addTextChangedListener(object:android.text.TextWatcher {
            override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){}
            override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){ render() }
            override fun afterTextChanged(s:android.text.Editable?){}
        })
        setContentView(root); render()
    }

    private fun render() {
        list.removeAllViews()
        val q=search.text?.toString()?.trim()?.lowercase() ?: ""
        for(i in 0 until entries.length()) {
            val item=entries.getJSONObject(i)
            val name=item.getString("name")
            if(!name.lowercase().contains(q) && !item.getString("category").lowercase().contains(q)) continue
            val card=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(12,10,12,10); setBackgroundColor(panel) }
            card.addView(TextView(this).apply { text=name; textSize=16f; typeface=Typeface.DEFAULT_BOLD; setTextColor(blue) })
            card.addView(TextView(this).apply {
                text="Category: ${item.getString("category")}\n${item.getString("format")} • ${item.getString("license")}"
                setTextColor(white); textSize=12f; setPadding(0,5,0,0)
            })
            list.addView(card,LinearLayout.LayoutParams(-1,-2).apply { setMargins(0,4,0,4) })
        }
    }
}
