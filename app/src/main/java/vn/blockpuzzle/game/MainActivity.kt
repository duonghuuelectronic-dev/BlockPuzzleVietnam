package vn.blockpuzzle.game

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = FrameLayout(this).apply { setBackgroundColor(0xFF071B3A.toInt()) }
        val game = PuzzleView(this)
        root.addView(game, FrameLayout.LayoutParams(-1, -1))
        val title = TextView(this).apply {
            text = "BLOCK PUZZLE"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setShadowLayer(8f, 0f, 3f, 0xFF00A6FF.toInt())
        }
        root.addView(title, FrameLayout.LayoutParams(-1, dp(58)).apply {
            gravity = Gravity.TOP
        })
        setContentView(root)
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
