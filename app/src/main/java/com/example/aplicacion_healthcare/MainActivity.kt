package com.example.aplicacion_healthcare

import com.example.aplicacion_healthcare.fragments.InicioFragment
import com.example.aplicacion_healthcare.fragments.MedicosFragment
import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.aplicacion_healthcare.fragments.MiSaludFragment
import com.example.aplicacion_healthcare.fragments.CitasFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    companion object {
        // Clave para pedirle a Médicos que filtre por una especialidad
        const val RESULTADO_FILTRO_MEDICOS = "filtro_medicos"
        const val CLAVE_ESPECIALIDAD = "especialidad"

        private const val TAG_INICIO = "tab_inicio"
        private const val TAG_MEDICOS = "tab_medicos"
        private const val TAG_CITAS = "tab_citas"
        private const val TAG_MI_SALUD = "tab_mi_salud"
    }

    private lateinit var barraInferior: BottomNavigationView

    private val tags = mapOf(
        R.id.nav_inicio to TAG_INICIO,
        R.id.nav_medicos to TAG_MEDICOS,
        R.id.nav_citas to TAG_CITAS,
        R.id.nav_mi_salud to TAG_MI_SALUD
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val raiz = findViewById<View>(R.id.main)

        ViewCompat.setOnApplyWindowInsetsListener(raiz) { view, insets ->
            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )
            view.setPadding(
                barras.left,
                barras.top,
                barras.right,
                barras.bottom
            )
            insets
        }

        barraInferior = findViewById(R.id.barraInferior)

        if (savedInstanceState == null) {
            crearFragments()
        }

        configurarBarraInferior()
        configurarBotonAtras()
    }

    private fun crearFragments() {
        val medicos = MedicosFragment()
        val citas = CitasFragment()
        val miSalud = MiSaludFragment()

        supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .add(R.id.fragmentContainer, InicioFragment(), TAG_INICIO)
            .add(R.id.fragmentContainer, medicos, TAG_MEDICOS).hide(medicos)
            .add(R.id.fragmentContainer, citas, TAG_CITAS).hide(citas)
            .add(R.id.fragmentContainer, miSalud, TAG_MI_SALUD).hide(miSalud)
            .commitNow()
    }

    private fun configurarBarraInferior() {
        barraInferior.setOnItemSelectedListener { item ->
            mostrarPestana(item.itemId)
            true
        }
    }

    private fun mostrarPestana(itemId: Int) {
        val tagDestino = tags[itemId] ?: return

        val transaccion = supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)

        tags.values.forEach { tag ->
            val fragment: Fragment = supportFragmentManager.findFragmentByTag(tag)
                ?: return@forEach

            if (tag == tagDestino) transaccion.show(fragment) else transaccion.hide(fragment)
        }

        transaccion.commit()
    }

    private fun configurarBotonAtras() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (barraInferior.selectedItemId != R.id.nav_inicio) {
                    barraInferior.selectedItemId = R.id.nav_inicio
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    fun irAPestana(itemId: Int) {
        barraInferior.selectedItemId = itemId
    }

    fun abrirMedicos(especialidad: String? = null) {
        supportFragmentManager.setFragmentResult(
            RESULTADO_FILTRO_MEDICOS,
            bundleOf(CLAVE_ESPECIALIDAD to especialidad)
        )
        irAPestana(R.id.nav_medicos)
    }
}
