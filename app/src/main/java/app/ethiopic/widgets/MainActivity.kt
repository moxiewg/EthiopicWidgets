package app.ethiopic.widgets

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.TextView

/** Only explains how to add the widgets. */
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(TextView(this).apply {
            text = getString(R.string.help)
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(64, 64, 64, 64)
        })
    }
}
