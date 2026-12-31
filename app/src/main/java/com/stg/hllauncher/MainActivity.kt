package com.stg.hllauncher

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONObject

class MainActivity : Activity() {
    private val bg = Color.rgb(5, 9, 20)
    private val panel = Color.rgb(12, 22, 42)
    private val blue = Color.rgb(0, 180, 255)
    private val white = Color.rgb(235, 245, 255)
    private var mode = "general"
    private var selectedGroup = "All"
    private var allItems = mutableListOf<JSONObject>()
    private lateinit var content: LinearLayout
    private lateinit var search: EditText
    private lateinit var tabs: LinearLayout
    private lateinit var groupBar: LinearLayout
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        loadCatalog()
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg) }
        val header = TextView(this).apply {
            text = "👑 HLLauncher\\nREMAKE v16.5 BETA  •  Made by STG"
            setTextColor(blue); textSize = 21f; typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER; setPadding(12, 18, 12, 14)
        }
        root.addView(header)
        status = TextView(this).apply { text = "2,000 catalogue entries • feature switches are prototype controls"; setTextColor(white); gravity=Gravity.CENTER; textSize=11f; setPadding(8,4,8,8) }
        root.addView(status)
        val gamesButton = Button(this).apply {
            text = "🎮 OPEN 55-GAME LIBRARY"
            setTextColor(white); setBackgroundColor(Color.rgb(0,70,120))
            setOnClickListener { startActivity(android.content.Intent(this@MainActivity, GamesActivity::class.java)) }
        }
        root.addView(gamesButton, LinearLayout.LayoutParams(-1,48).apply { setMargins(12,4,12,4) })
        val quickActions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val visualsButton = Button(this).apply {
            text = "✨ VISUALS"
            setOnClickListener { startActivity(android.content.Intent(this@MainActivity, VisualsActivity::class.java)) }
        }
        val creatorButton = Button(this).apply {
            text = "🛠 MOD CREATOR"
            setOnClickListener { startActivity(android.content.Intent(this@MainActivity, ModCreatorActivity::class.java)) }
        }
        quickActions.addView(visualsButton, LinearLayout.LayoutParams(0,48,1f).apply { setMargins(4,2,4,2) })
        quickActions.addView(creatorButton, LinearLayout.LayoutParams(0,48,1f).apply { setMargins(4,2,4,2) })
        root.addView(quickActions)
        val creatorTools = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val assetButton = Button(this).apply {
            text = "🧊 3D ASSET MAKER"
            setOnClickListener { startActivity(android.content.Intent(this@MainActivity, AssetMakerActivity::class.java)) }
        }
        val marketButton = Button(this).apply {
            text = "🛍 MARKETPLACE"
            setOnClickListener { startActivity(android.content.Intent(this@MainActivity, MarketplaceActivity::class.java)) }
        }
        creatorTools.addView(assetButton, LinearLayout.LayoutParams(0,48,1f).apply { setMargins(4,2,4,2) })
        creatorTools.addView(marketButton, LinearLayout.LayoutParams(0,48,1f).apply { setMargins(4,2,4,2) })
        root.addView(creatorTools)
        val settingsButton = Button(this).apply {
            text = "⚙ SETTINGS & LOCAL PROFILE"
            setOnClickListener { startActivity(android.content.Intent(this@MainActivity, SettingsActivity::class.java)) }
        }
        root.addView(settingsButton, LinearLayout.LayoutParams(-1,48).apply { setMargins(4,2,4,4) })
        tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity=Gravity.CENTER }
        root.addView(tabs)
        addTab("GENERAL", "general")
        addTab("VISUALS", "visual")
        search = EditText(this).apply {
            hint = "Search this catalogue…"; setHintTextColor(Color.LTGRAY); setTextColor(white)
            textSize=14f; setSingleLine(true); setPadding(14,8,14,8)
            setBackgroundColor(panel)
        }
        root.addView(search, LinearLayout.LayoutParams(-1, 48).apply { setMargins(12,10,12,6) })
        groupBar = LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
        root.addView(groupBar)
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(12,4,12,20) }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1,0,1f))
        search.addTextChangedListener(SimpleWatcher { render() })
        setContentView(root)
        render()
    }

    private fun loadCatalog() {
        val raw = assets.open("feature_catalog.json").bufferedReader().use { it.readText() }
        val obj = JSONObject(raw)
        listOf("general","visual").forEach { key ->
            val arr = obj.getJSONArray(key)
            for (i in 0 until arr.length()) allItems.add(arr.getJSONObject(i))
        }
    }

    private fun addTab(label: String, value: String) {
        val b = Button(this).apply {
            text=label; setTextColor(white); setBackgroundColor(panel)
            setOnClickListener { mode=value; selectedGroup="All"; search.setText(""); render() }
        }
        tabs.addView(b, LinearLayout.LayoutParams(0,48,1f).apply { setMargins(5,0,5,0) })
    }

    private fun render() {
        groupBar.removeAllViews()
        val groups = allItems.filter { it.getString("id").startsWith(if(mode=="general") "G" else "V") }
            .map { it.getString("group") }.distinct()
        addGroup("All")
        groups.forEach { addGroup(it) }
        content.removeAllViews()
        val q = search.text?.toString()?.trim()?.lowercase() ?: ""
        val prefix = if (mode=="general") "G" else "V"
        val items = allItems.filter {
            it.getString("id").startsWith(prefix) &&
            (selectedGroup=="All" || it.getString("group")==selectedGroup) &&
            (q.isEmpty() || it.getString("name").lowercase().contains(q) || it.getString("group").lowercase().contains(q))
        }
        val heading = TextView(this).apply {
            text = (if(mode=="general") "GENERAL FEATURES" else "VISUAL DESIGN FEATURES") + "  •  ${items.size} entries"
            setTextColor(blue); textSize=16f; typeface=Typeface.DEFAULT_BOLD; setPadding(6,12,6,12)
        }
        content.addView(heading)
        items.forEach { item ->
            val row = LinearLayout(this).apply {
                orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL
                setPadding(12,8,10,8); setBackgroundColor(panel)
            }
            val label = TextView(this).apply {
                text = "${item.getString("id")}  ${item.getString("name")}\\n${item.getString("group")} • Planned implementation"
                setTextColor(white); textSize=13f
            }
            row.addView(label, LinearLayout.LayoutParams(0,-2,1f))
            val toggle = Switch(this).apply {
                text=""; isChecked=false; setOnCheckedChangeListener { _, checked ->
                    status.text = if (checked) "Prototype enabled: ${item.getString("name")}" else "Prototype disabled: ${item.getString("name")}"
                }
            }
            row.addView(toggle)
            content.addView(row, LinearLayout.LayoutParams(-1,-2).apply { setMargins(0,3,0,3) })
        }
        if(items.isEmpty()) content.addView(TextView(this).apply { text="No matching entries"; setTextColor(white); setPadding(12,20,12,20) })
    }

    private fun addGroup(name: String) {
        val b=Button(this).apply {
            text=if(name=="All") "ALL" else name
            textSize=10f; setTextColor(white); setBackgroundColor(if(selectedGroup==name) Color.rgb(0,80,130) else panel)
            setOnClickListener { selectedGroup=name; render() }
        }
        groupBar.addView(b)
    }
}

private class SimpleWatcher(val changed: () -> Unit) : android.text.TextWatcher {
    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { changed() }
    override fun afterTextChanged(s: android.text.Editable?) {}
}
