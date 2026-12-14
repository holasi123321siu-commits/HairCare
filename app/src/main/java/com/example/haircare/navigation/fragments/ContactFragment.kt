package com.example.haircare.navigation.fragments

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.haircare.R
import com.example.haircare.databinding.FragmentContactBinding

class ContactFragment : Fragment(R.layout.fragment_contact) {

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val binding = FragmentContactBinding.bind(view)

        binding.btnCall.setOnClickListener {

            val intent = Intent(Intent.ACTION_DIAL)

            intent.data = Uri.parse("tel:+34123456789")

            openIntent(intent)
        }

        binding.btnWhatsApp.setOnClickListener {

            val intent = Intent(Intent.ACTION_VIEW)

            intent.data = Uri.parse(
                "https://wa.me/34123456789"
            )

            openIntent(intent)
        }

        binding.btnEmail.setOnClickListener {

            val intent = Intent(Intent.ACTION_SENDTO)

            intent.data = Uri.parse(
                "mailto:info@haircare.example"
            )

            intent.putExtra(
                Intent.EXTRA_SUBJECT,
                getString(R.string.email_subject)
            )

            openIntent(intent)
        }
    }

    private fun openIntent(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(
                requireContext(),
                R.string.no_app,
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}