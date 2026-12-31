package com.stg.hllauncher

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*

class VisualsActivity : Activity() {
    private val bg=Color.rgb(5,9,20)
    private val panel=Color.rgb(12,22,42)
    private val blue=Color.rgb(0,180,255)
    private val white=Color.rgb(235,245,255)
    private val prefs by lazy { getSharedPreferences("hl_visuals",MODE_PRIVATE) }
    private lateinit var body: LinearLayout
    private lateinit var intensity: SeekBar
    private lateinit var intensityText: TextView

    private val groups=linkedMapOf(
        "Background Effects" to listOf("Animated gradient","Galaxy backdrop","Star particles","Aurora waves","Circuit pattern"),
        "Game Card Effects" to listOf("3D card tilt","Neon card border","Artwork reflection","Card spotlight","Card entrance animation"),
        "Glow Effects" to listOf("Icon glow","Button glow","Text glow","Panel edge glow","Pulse glow"),
        "Navigation Effects" to listOf("Sliding tab indicator","Navigation ripple","Glass navigation bar","Active tab pulse","Animated icons"),
        "Loading Effects" to listOf("Neon loading ring","Particle loading","Animated progress bar","Logo shimmer","Holographic loader"),
        "Button Effects" to listOf("Press scale","Ripple feedback","Gradient button","Shine sweep","Floating action button"),
        "Text & Typography" to listOf("Neon headings","Gradient titles","Text shadow","Typing reveal","Futuristic font preset"),
        "Screen Transitions" to listOf("Fade transition","Slide transition","Zoom transition","Blur transition","Neon wipe"),
        "Advanced Visual Effects" to listOf("Glassmorphism","Holographic panels","Ambient lighting","Depth shadows","Layered gradients"),
        "Visual Personalization" to listOf("Per-tab presets","Custom accent colour","Save visual preset","Reduced motion","Performance mode")
    )

    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor=bg; window.navigationBarColor=bg
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setBackgroundColor(bg); setPadding(12,12,12,12) }
        root.addView(TextView(this).apply { text="✨ VISUALS STUDIO"; textSize=22f; typeface=Typeface.DEFAULT_BOLD; setTextColor(blue); setPadding(4,8,4,12) })
        root.addView(TextView(this).apply { text="Adjust visual effects and preview your launcher style."; setTextColor(white); textSize=13f })
        val preview=TextView(this).apply {
            text="HLLauncher  •  REMAKE v16.5 BETA\\nNEON BLUE / CYBER THEME"
            gravity=Gravity.CENTER; textSize=17f; typeface=Typeface.DEFAULT_BOLD; setTextColor(blue)
            setPadding(18,24,18,24); setBackgroundColor(panel)
        }
        root.addView(preview,LinearLayout.LayoutParams(-1,-2).apply { setMargins(0,12,0,12) })
        intensityText=TextView(this).apply { setTextColor(white); textSize=14f }
        root.addView(intensityText)
        intensity=SeekBar(this).apply {
            max=100; progress=prefs.getInt("intensity",70)
            setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s:SeekBar?,p:Int,user:Boolean) { intensityText.text="Effect intensity: $p%"; if(user) prefs.edit().putInt("intensity",p).apply() }
                override fun onStartTrackingTouch(s:SeekBar?){}
                override fun onStopTrackingTouch(s:SeekBar?){}
            })
        }
        root.addView(intensity)
        val scroll=ScrollView(this)
        body=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        scroll.addView(body); root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        groups.forEach { (group,effects) ->
            body.addView(TextView(this).apply { text=group; setTextColor(blue); textSize=16f; typeface=Typeface.DEFAULT_BOLD; setPadding(4,14,4,6) })
            effects.forEach { effect ->
                val key=group+"_"+effect
                val sw=Switch(this).apply {
                    text=effect; textSize=13f; setTextColor(white); isChecked=prefs.getBoolean(key,false)
                    setPadding(10,5,10,5)
                    setOnCheckedChangeListener { _,checked -> prefs.edit().putBoolean(key,checked).apply() }
                }
                body.addView(sw,LinearLayout.LayoutParams(-1,-2).apply { setMargins(0,2,0,2) })
            }
        }
        val reset=Button(this).apply { text="RESET VISUAL SETTINGS"; setOnClickListener { prefs.edit().clear().apply(); recreate() } }
        root.addView(reset)
        setContentView(root)
        intensityText.text="Effect intensity: ${intensity.progress}%"
    }
}
