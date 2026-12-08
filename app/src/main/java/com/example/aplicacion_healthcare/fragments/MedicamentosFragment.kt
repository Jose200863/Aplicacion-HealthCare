package com.example.aplicacion_healthcare.fragments

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicacion_healthcare.R
import com.example.aplicacion_healthcare.adapters.MedicamentosAdapter
import com.example.aplicacion_healthcare.data.MedicamentosRepository
import com.example.aplicacion_healthcare.models.Medicamento
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Locale

class MedicamentosFragment : Fragment(R.layout.fragment_medicamentos) {
    private var items = emptyList<Medicamento>()
    private var filtro = R.id.chipMedTodos
    private lateinit var adapter: MedicamentosAdapter
    private lateinit var vacio: TextView
    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        vacio = view.findViewById(R.id.tvMedicamentosVacio)
        adapter = MedicamentosAdapter(::editar, ::confirmarBorrar)
        view.findViewById<RecyclerView>(R.id.rvMedicamentos).apply { layoutManager = LinearLayoutManager(requireContext()); adapter = this@MedicamentosFragment.adapter }
        view.findViewById<ChipGroup>(R.id.chipsMedicamentos).setOnCheckedStateChangeListener { _, ids -> if (ids.isNotEmpty()) filtro = ids.first(); mostrar() }
        view.findViewById<View>(R.id.btnNuevoMedicamento).setOnClickListener { editar(null) }
    }
    override fun onResume() { super.onResume(); cargar() }
    private fun cargar() {
        try { val repo = MedicamentosRepository(requireContext()); items = repo.listar(); repo.close() }
        catch (_: Exception) { items = emptyList(); Snackbar.make(requireView(), "No se pudieron cargar los medicamentos", Snackbar.LENGTH_LONG).show() }
        mostrar()
    }
    private fun mostrar() {
        if (!::adapter.isInitialized) return
        val filtrados = items.filter { when (filtro) { R.id.chipMedActivos -> it.activo; R.id.chipMedInactivos -> !it.activo; else -> true } }
        adapter.actualizar(filtrados)
        vacio.visibility = if (filtrados.isEmpty()) View.VISIBLE else View.GONE
        view?.findViewById<RecyclerView>(R.id.rvMedicamentos)?.visibility = if (filtrados.isEmpty()) View.GONE else View.VISIBLE
    }
    private fun editar(m: Medicamento?) {
        val ctx = requireContext()
        val panel = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL; setPadding(48, 8, 48, 0) }
        fun campo(hint: String, value: String, type: Int): EditText = EditText(ctx).apply { this.hint = hint; setText(value); inputType = type; panel.addView(this) }
        val nombre = campo("Nombre", m?.nombre.orEmpty(), InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES)
        val dosis = campo("Dosis", m?.dosis.orEmpty(), InputType.TYPE_CLASS_TEXT)
        val hora = campo("Hora (HH:mm)", m?.hora.orEmpty(), InputType.TYPE_CLASS_DATETIME or InputType.TYPE_DATETIME_VARIATION_TIME)
        val activo = CheckBox(ctx).apply { text = "Medicamento activo"; isChecked = m?.activo ?: true; panel.addView(this) }
        MaterialAlertDialogBuilder(ctx).setTitle(if (m == null) "Nuevo medicamento" else "Editar medicamento").setView(panel)
            .setNegativeButton("Cancelar", null).setPositiveButton("Guardar", null).create().also { dialog ->
                dialog.setOnShowListener {
                    dialog.getButton(-1).setOnClickListener {
                        val n = nombre.text.toString().trim(); val d = dosis.text.toString().trim(); val h = hora.text.toString().trim()
                        if (n.isBlank() || d.isBlank()) { nombre.error = "Completa nombre y dosis"; return@setOnClickListener }
                        if (h.isNotBlank()) {
                            val format = SimpleDateFormat("HH:mm", Locale.US).apply { isLenient = false }
                            val pos = ParsePosition(0)
                            if (format.parse(h, pos) == null || pos.index != h.length) { hora.error = "Usa el formato HH:mm"; return@setOnClickListener }
                        }
                        try { MedicamentosRepository(ctx).use { it.guardar(Medicamento(m?.id ?: 0, n, d, h, activo.isChecked)) }; cargar(); Snackbar.make(requireView(), "Medicamento guardado", Snackbar.LENGTH_SHORT).show(); dialog.dismiss() }
                        catch (_: Exception) { Toast.makeText(ctx, "No se pudo guardar el medicamento", Toast.LENGTH_SHORT).show() }
                    }
                }
                dialog.show()
            }
    }
    private fun confirmarBorrar(m: Medicamento) {
        MaterialAlertDialogBuilder(requireContext()).setTitle("Eliminar medicamento").setMessage("¿Eliminar ${m.nombre}?").setNegativeButton("Cancelar", null).setPositiveButton("Eliminar") { _, _ ->
            try { MedicamentosRepository(requireContext()).use { it.eliminar(m.id) }; cargar(); Snackbar.make(requireView(), "Medicamento eliminado", Snackbar.LENGTH_SHORT).show() }
            catch (_: Exception) { Toast.makeText(requireContext(), "No se pudo eliminar", Toast.LENGTH_SHORT).show() }
        }.show()
    }
}
