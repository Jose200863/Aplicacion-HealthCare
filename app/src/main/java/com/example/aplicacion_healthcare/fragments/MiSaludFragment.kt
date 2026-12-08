package com.example.aplicacion_healthcare.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.aplicacion_healthcare.R
import com.google.android.material.tabs.TabLayout

// Pestaña "Mi salud": tiene pestañas internas que cargan los cuatro
// fragments de salud (Cirugías, Medicamentos, Exámenes y Documentos).

class MiSaludFragment : Fragment(R.layout.fragment_mi_salud) {

    companion object {
        private const val CLAVE_TAB = "tab_seleccionada"
    }

    // Una sección = título de la pestaña + tag + cómo crear su fragment
    private class Seccion(val titulo: Int, val tag: String, val crear: () -> Fragment)

    private val secciones = listOf(
        Seccion(R.string.salud_tab_cirugias, "salud_cirugias") { CirugiasFragment() },
        Seccion(R.string.salud_tab_medicamentos, "salud_medicamentos") { MedicamentosFragment() },
        Seccion(R.string.salud_tab_examenes, "salud_examenes") { SeccionPendienteFragment.nueva("Examenes") },
        Seccion(R.string.salud_tab_documentos, "salud_documentos") { SeccionPendienteFragment.nueva("Documentos") }
    )

    private lateinit var tabs: TabLayout

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tabs = view.findViewById(R.id.tabsMiSalud)

        val seleccionada = savedInstanceState?.getInt(CLAVE_TAB) ?: 0

        // Primera vez: se crean los 4 fragments hijos (solo uno visible).
        // Se usa commit() y no commitNow() porque este fragment puede estar
        // creándose dentro de la transacción de MainActivity.
        if (childFragmentManager.findFragmentByTag(secciones[0].tag) == null) {
            val transaccion = childFragmentManager.beginTransaction()
                .setReorderingAllowed(true)

            secciones.forEachIndexed { indice, seccion ->
                val fragment = seccion.crear()
                transaccion.add(R.id.contenedorMiSalud, fragment, seccion.tag)
                if (indice != seleccionada) transaccion.hide(fragment)
            }
            transaccion.commit()
        }

        secciones.forEach { tabs.addTab(tabs.newTab().setText(it.titulo)) }
        tabs.getTabAt(seleccionada)?.select()

        tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) = mostrarSeccion(tab.position)
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })
    }

    // Muestra la sección elegida y oculta las demás.
    private fun mostrarSeccion(posicion: Int) {
        val transaccion = childFragmentManager.beginTransaction()
            .setReorderingAllowed(true)

        secciones.forEachIndexed { indice, seccion ->
            val fragment = childFragmentManager.findFragmentByTag(seccion.tag)
                ?: return@forEachIndexed

            if (indice == posicion) transaccion.show(fragment) else transaccion.hide(fragment)
        }

        transaccion.commit()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (::tabs.isInitialized) {
            outState.putInt(CLAVE_TAB, tabs.selectedTabPosition)
        }
    }
}