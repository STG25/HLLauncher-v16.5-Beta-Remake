package com.stg.hllauncher

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject

class ModCreatorActivity : Activity() {
    private val bg=Color.rgb(5,9,20)
    private val panel=Color.rgb(12,22,42)
    private val blue=Color.rgb(0,180,255)
    private val white=Color.rgb(235,245,255)
    private val prefs by lazy { getSharedPreferences("hl_creator",MODE_PRIVATE) }
    private lateinit var projects: LinearLayout

    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor=bg; window.navigationBarColor=bg
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setBackgroundColor(bg); setPadding(14,12,14,12) }
        root.addView(TextView(this).apply { text="🛠 MOD CREATOR"; textSize=22f; typeface=Typeface.DEFAULT_BOLD; setTextColor(blue); setPadding(2,8,2,10) })
        root.addView(TextView(this).apply { text="Create and organise local mod project drafts."; textSize=13f; setTextColor(white) })
        val create=Button(this).apply { text="＋ CREATE PROJECT"; setOnClickListener { createProjectDialog() } }
        root.addView(create,LinearLayout.LayoutParams(-1,52).apply { setMargins(0,12,0,10) })
        root.addView(TextView(this).apply { text="YOUR PROJECTS"; setTextColor(blue); textSize=16f; typeface=Typeface.DEFAULT_BOLD; setPadding(2,12,2,8) })
        val scroll=ScrollView(this)
        projects=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        scroll.addView(projects); root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        val info=TextView(this).apply {
            text="Prototype limitation: this workspace saves project metadata locally. It does not yet edit game files, build compatible mods, bypass game protections, or publish to a live marketplace."
            setTextColor(Color.LTGRAY); textSize=11f; setPadding(4,10,4,4)
        }
        root.addView(info)
        setContentView(root); renderProjects()
    }

    private fun createProjectDialog() {
        val box=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(18,12,18,4) }
        val name=EditText(this).apply { hint="Project name"; setSingleLine(true) }
        val game=EditText(this).apply { hint="Target game (optional)"; setSingleLine(true) }
        val description=EditText(this).apply { hint="Description"; minLines=2 }
        box.addView(name); box.addView(game); box.addView(description)
        android.app.AlertDialog.Builder(this).setTitle("New mod project").setView(box)
            .setNegativeButton("CANCEL",null)
            .setPositiveButton("SAVE") { _,_ ->
                val n=name.text.toString().trim()
                if(n.isNotEmpty()) {
                    val arr=readProjects()
                    arr.put(JSONObject().put("name",n).put("game",game.text.toString().trim()).put("description",description.text.toString().trim()).put("created",System.currentTimeMillis()))
                    prefs.edit().putString("projects",arr.toString()).apply()
                    renderProjects()
                } else Toast.makeText(this,"Enter a project name",Toast.LENGTH_SHORT).show()
            }.show()
    }

    private fun readProjects():JSONArray = try { JSONArray(prefs.getString("projects","[]")) } catch(_:Exception) { JSONArray() }

    private fun renderProjects() {
        projects.removeAllViews()
        val arr=readProjects()
        if(arr.length()==0) projects.addView(TextView(this).apply { text="No projects yet. Create your first project."; setTextColor(white); setPadding(10,20,10,20) })
        for(i in 0 until arr.length()) {
            val p=arr.getJSONObject(i)
            val card=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(12,10,12,10); setBackgroundColor(panel) }
            card.addView(TextView(this).apply { text=p.optString("name"); setTextColor(blue); textSize=16f; typeface=Typeface.DEFAULT_BOLD })
            card.addView(TextView(this).apply { text="Game: "+p.optString("game","Not specified")+"\\n"+p.optString("description"); setTextColor(white); textSize=12f; setPadding(0,5,0,5) })
            val delete=Button(this).apply { text="DELETE DRAFT"; setOnClickListener {
                val updated=JSONArray()
                for(j in 0 until arr.length()) if(j!=i) updated.put(arr.getJSONObject(j))
                prefs.edit().putString("projects",updated.toString()).apply(); renderProjects()
            } }
            card.addView(delete)
            projects.addView(card,LinearLayout.LayoutParams(-1,-2).apply { setMargins(0,4,0,4) })
        }
    }
}
