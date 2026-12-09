package com.example.aplicacion_healthcare

import android.os.Bundle
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.aplicacion_healthcare.fragments.MedicosFragment

class MedicosActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        val contenedor = FrameLayout(this).apply {
            id = R.id.fragmentContainer
        }

        setContentView(contenedor)

        ViewCompat.setOnApplyWindowInsetsListener(contenedor) { vista, insets ->

            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            vista.setPadding(
                barras.left,
                barras.top,
                barras.right,
                barras.bottom
            )

            insets
        }

        if (savedInstanceState == null) {

            supportFragmentManager.beginTransaction()
                .replace(
                    R.id.fragmentContainer,
                    MedicosFragment().apply {
                        arguments = bundleOf(
                            "especialidad" to intent.getStringExtra("especialidad")
                        )
                    }
                )
                .commit()
        }
    }
}