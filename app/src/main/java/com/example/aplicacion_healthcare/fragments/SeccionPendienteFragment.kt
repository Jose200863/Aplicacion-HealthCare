package com.example.aplicacion_healthcare.fragments

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment

class SeccionPendienteFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = TextView(requireContext()).apply {
        gravity = Gravity.CENTER
        text = "${arguments?.getString("titulo").orEmpty()} - Pendiente de integracion"
        textSize = 16f
    }

    companion object {
        fun nueva(titulo: String) =
            SeccionPendienteFragment().apply {
                arguments = bundleOf("titulo" to titulo)
            }
    }
}