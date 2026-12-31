package com.stg.hllauncher

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*

class SettingsActivity : Activity() {
    private val bg=Color.rgb(5,9,20)
    private val panel=Color.rgb(12,22,42)
    private val blue=Color.rgb(0,180,255)
    private val white=Color.rgb(235,245,255)
    private val prefs by lazy { getSharedPreferences("hl_settings",MODE_PRIVATE) }

    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor=bg; window.navigationBarColor=bg
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setBackgroundColor(bg); setPadding(14,12,14,12) }
        root.addView(TextView(this).apply { text="⚙ SETTINGS & ACCOUNT"; textSize=22f; typeface=Typeface.DEFAULT_BOLD; setTextColor(blue); setPadding(2,8,2,12) })
        val scroll=ScrollView(this)
        val body=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        scroll.addView(body); root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))

        body.addView(section("LOCAL PROFILE"))
        val username=EditText(this).apply {
            hint="Launcher display name"; setSingleLine(true); setTextColor(white); setHintTextColor(Color.LTGRAY)
            setText(prefs.getString("username","Player"))
            setBackgroundColor(panel)
        }
        body.addView(username,LinearLayout.LayoutParams(-1,50).apply { setMargins(0,4,0,6) })
        body.addView(Button(this).apply { text="SAVE DISPLAY NAME"; setOnClickListener {
            val value=username.text.toString().trim()
            if(value.isNotEmpty()) { prefs.edit().putString("username",value).apply(); Toast.makeText(this@SettingsActivity,"Display name saved on this device",Toast.LENGTH_SHORT).show() }
        } })
        body.addView(TextView(this).apply {
            text="This is a local profile only. It is not an online account and does not provide cloud sign-in."
            setTextColor(Color.LTGRAY); textSize=11f; setPadding(2,4,2,10)
        })

        body.addView(section("LAUNCHER PREFERENCES"))
        addSwitch(body,"Reduce motion","reduce_motion",false)
        addSwitch(body,"Compact game cards","compact_cards",false)
        addSwitch(body,"Show feature catalogue counts","show_counts",true)
        addSwitch(body,"Enable local notifications","local_notifications",true)
        addSwitch(body,"Confirm before clearing local data","confirm_clear",true)

        body.addView(section("ABOUT"))
        body.addView(TextView(this).apply {
            text="HLLauncher Remake v16.5 BETA\\nMade by STG\\nFeature catalogue: 1,000 general + 1,000 visual entries.\\nSome creator, account, marketplace and game-mod systems are still prototypes."
            setTextColor(white); textSize=13f; setPadding(10,12,10,12); setBackgroundColor(panel)
        })
        body.addView(Button(this).apply { text="RESET LOCAL PREFERENCES"; setOnClickListener {
            android.app.AlertDialog.Builder(this@SettingsActivity).setTitle("Reset preferences?")
                .setMessage("This clears local launcher preferences, not projects or game files.")
                .setNegativeButton("CANCEL",null).setPositiveButton("RESET") { _,_ -> prefs.edit().clear().apply(); recreate() }.show()
        } })
        setContentView(root)
    }

    private fun section(name:String)=TextView(this).apply {
        text=name; setTextColor(blue); textSize=16f; typeface=Typeface.DEFAULT_BOLD; setPadding(2,16,2,6)
    }

    private fun addSwitch(parent:LinearLayout,label:String,key:String,default:Boolean) {
        parent.addView(Switch(this).apply {
            text=label; setTextColor(white); textSize=13f; isChecked=prefs.getBoolean(key,default)
            setPadding(8,8,8,8)
            setOnCheckedChangeListener { _,checked -> prefs.edit().putBoolean(key,checked).apply() }
        },LinearLayout.LayoutParams(-1,-2).apply { setMargins(0,2,0,2) })
    }
}
