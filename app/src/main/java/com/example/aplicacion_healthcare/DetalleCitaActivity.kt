package com.example.aplicacion_healthcare

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.aplicacion_healthcare.data.CitasRepository
import com.example.aplicacion_healthcare.models.Cita
import com.example.aplicacion_healthcare.utils.FotoCita
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.Locale

// Pantalla 7: resumen de la cita, con botones Editar, Eliminar y Volver.
class DetalleCitaActivity : AppCompatActivity() {

    private lateinit var tvMedico: TextView
    private lateinit var tvEspecialidad: TextView
    private lateinit var tvCodigo: TextView
    private lateinit var tvFecha: TextView
    private lateinit var tvHora: TextView
    private lateinit var tvModalidad: TextView
    private lateinit var tvMotivo: TextView
    private lateinit var tvNotas: TextView
    private lateinit var tvUbicacion: TextView
    private lateinit var btnEditar: Button
    private lateinit var btnEliminar: Button
    private lateinit var btnVolver: Button

    private var citaId: Int = -1
    private val permisosUbicacion = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { resultado ->
        if (resultado[Manifest.permission.ACCESS_FINE_LOCATION] == true || resultado[Manifest.permission.ACCESS_COARSE_LOCATION] == true) obtenerUbicacion()
        else Toast.makeText(this, "Permiso de ubicación denegado", Toast.LENGTH_LONG).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_cita)

        // Respeta las barras del sistema (estado y navegación).
        ViewCompat.setOnApplyWindowInsetsListener(findViewById<View>(R.id.main)) { vista, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            vista.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        enlazarVistas()

        citaId = intent.getIntExtra("cita_id", -1)

        configurarEventos()
    }

    // Recarga la cita cada vez que se vuelve (por ejemplo, después de editar).
    override fun onResume() {
        super.onResume()
        cargarCita()
    }

    // Conecta las variables con las vistas del layout.
    private fun enlazarVistas() {
        tvMedico = findViewById(R.id.tvMedico)
        tvEspecialidad = findViewById(R.id.tvEspecialidad)
        tvCodigo = findViewById(R.id.tvCodigo)
        tvFecha = findViewById(R.id.tvFecha)
        tvHora = findViewById(R.id.tvHora)
        tvModalidad = findViewById(R.id.tvModalidad)
        tvMotivo = findViewById(R.id.tvMotivo)
        tvNotas = findViewById(R.id.tvNotas)
        tvUbicacion = findViewById(R.id.tvUbicacionCita)
        btnEditar = findViewById(R.id.btnEditar)
        btnEliminar = findViewById(R.id.btnEliminar)
        btnVolver = findViewById(R.id.btnVolver)
    }

    private fun configurarEventos() {

        // Editar abre el formulario con cita_id (modo editar).
        btnEditar.setOnClickListener {
            val intentFormulario = Intent(this, FormularioCitaActivity::class.java)
            intentFormulario.putExtra("cita_id", citaId)
            startActivity(intentFormulario)
        }

        btnEliminar.setOnClickListener {
            confirmarEliminacion()
        }

        btnVolver.setOnClickListener {
            finish()
        }
        findViewById<Button>(R.id.btnGuardarUbicacion).setOnClickListener { solicitarUbicacion() }
    }

    // Busca la cita en SQLite y la muestra. Si ya no existe, cierra la pantalla.
    private fun cargarCita() {

        val cita = try {
            CitasRepository(this).obtenerPorId(citaId)
        } catch (e: Exception) {
            Toast.makeText(this, R.string.detalle_cita_error_cargar, Toast.LENGTH_SHORT).show()
            null
        }

        if (cita == null) {
            Toast.makeText(this, R.string.detalle_cita_no_encontrada, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        mostrarCita(cita)
    }

    // Muestra los datos de la cita en pantalla.
    private fun mostrarCita(cita: Cita) {

        tvMedico.text = cita.medicoNombre.ifBlank { "Médico #${cita.medicoId}" }
        tvEspecialidad.text = cita.medicoEspecialidad
        tvCodigo.text = getString(R.string.detalle_cita_codigo, cita.id)
        tvFecha.text = getString(R.string.detalle_cita_fecha, formatearFecha(cita.fecha))
        tvHora.text = getString(R.string.detalle_cita_hora, cita.hora)
        tvModalidad.text = getString(R.string.detalle_cita_modalidad, cita.modalidad)
        tvMotivo.text = getString(R.string.detalle_cita_motivo, cita.motivo)

        // Las notas son opcionales: si están vacías se muestra "Sin notas".
        tvNotas.text = if (cita.notas.isBlank()) {
            getString(R.string.detalle_cita_sin_notas)
        } else {
            getString(R.string.detalle_cita_notas, cita.notas)
        }
        tvUbicacion.text = if (cita.latitud != null && cita.longitud != null) "Ubicación: ${cita.latitud}, ${cita.longitud}" else "Ubicación aún no guardada"
        val imagen = findViewById<android.widget.ImageView>(R.id.ivFotoCitaDetalle)
        imagen.visibility = if (FotoCita.mostrar(this, imagen, cita.fotoAdjunta)) View.VISIBLE else View.GONE
    }

    private fun solicitarUbicacion() {
        val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fine && !coarse) {
            permisosUbicacion.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            return
        }
        obtenerUbicacion()
    }

    @Suppress("MissingPermission")
    private fun obtenerUbicacion() {
        val manager = getSystemService(LOCATION_SERVICE) as LocationManager
        val habilitado = runCatching { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) || manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
        if (!habilitado) {
            MaterialAlertDialogBuilder(this).setMessage("Activa el GPS o los servicios de ubicación para guardar las coordenadas.").setPositiveButton("Aceptar", null).show()
            return
        }
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                manager.removeUpdates(this)
                try {
                    CitasRepository(this@DetalleCitaActivity).guardarUbicacion(citaId, location.latitude, location.longitude)
                    tvUbicacion.text = "Ubicación: ${location.latitude}, ${location.longitude}"
                    Toast.makeText(this@DetalleCitaActivity, "Ubicación guardada", Toast.LENGTH_SHORT).show()
                } catch (_: Exception) { Toast.makeText(this@DetalleCitaActivity, "No se pudo guardar la ubicación", Toast.LENGTH_SHORT).show() }
            }
            @Deprecated("Deprecated in Android") override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) = Unit
            override fun onProviderEnabled(provider: String) = Unit
            override fun onProviderDisabled(provider: String) = Unit
        }
        val ultima = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER).mapNotNull { provider -> runCatching { if (manager.isProviderEnabled(provider)) manager.getLastKnownLocation(provider) else null }.getOrNull() }.maxByOrNull { it.time }
        if (ultima != null) { listener.onLocationChanged(ultima); return }
        Toast.makeText(this, "Obteniendo ubicación…", Toast.LENGTH_SHORT).show()
        try {
            val provider = if (manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) LocationManager.GPS_PROVIDER else LocationManager.NETWORK_PROVIDER
            manager.requestLocationUpdates(provider, 1000L, 0f, listener, mainLooper)
            android.os.Handler(mainLooper).postDelayed({ runCatching { manager.removeUpdates(listener) } }, 20000L)
        } catch (_: Exception) { Toast.makeText(this, "No se pudo obtener la ubicación. Revisa el permiso y el GPS.", Toast.LENGTH_LONG).show() }
    }

    // La fecha se guarda como yyyy-MM-dd; aquí se muestra más legible.
    private fun formatearFecha(fecha: String): String {
        return try {
            val formatoGuardado = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val formatoMostrado = SimpleDateFormat(
                "d 'de' MMMM 'de' yyyy",
                Locale.forLanguageTag("es-CR")
            )
            formatoMostrado.format(formatoGuardado.parse(fecha)!!)
        } catch (e: Exception) {
            fecha
        }
    }

    // Pide confirmación antes de borrar.
    private fun confirmarEliminacion() {

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.detalle_cita_confirmar_titulo)
            .setMessage(R.string.detalle_cita_confirmar_mensaje)
            .setNegativeButton(R.string.detalle_cita_confirmar_no, null)
            .setPositiveButton(R.string.detalle_cita_confirmar_si) { _, _ ->
                eliminarCita()
            }
            .show()
    }

    // Borra la cita, avisa con Toast y vuelve a Mis citas.
    private fun eliminarCita() {

        try {
            val repo = CitasRepository(this)
            val foto = repo.obtenerPorId(citaId)?.fotoAdjunta.orEmpty()
            val filas = repo.eliminar(citaId)
            repo.cerrar()

            if (filas > 0) {
                FotoCita.eliminar(this, foto)
                Toast.makeText(this, R.string.detalle_cita_eliminada, Toast.LENGTH_SHORT).show()

                val intentMisCitas = Intent(this, MisCitasActivity::class.java)
                intentMisCitas.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intentMisCitas)
                finish()
            } else {
                Toast.makeText(this, R.string.detalle_cita_error_eliminar, Toast.LENGTH_SHORT).show()
            }

        } catch (e: Exception) {
            Toast.makeText(this, R.string.detalle_cita_error_eliminar, Toast.LENGTH_SHORT).show()
        }
    }
}
