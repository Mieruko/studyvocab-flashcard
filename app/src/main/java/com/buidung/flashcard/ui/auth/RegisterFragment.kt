package com.buidung.flashcard.ui.auth

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.buidung.flashcard.R
import com.buidung.flashcard.ui.home.HomeFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class RegisterFragment : Fragment(R.layout.fragment_register) {

    private lateinit var viewModel: AuthViewModel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewModel = ViewModelProvider(this)[AuthViewModel::class.java]

        val edtEmail = view.findViewById<TextInputEditText>(R.id.edtEmail)
        val edtPassword = view.findViewById<TextInputEditText>(R.id.edtPassword)
        val edtConfirmPassword = view.findViewById<TextInputEditText>(R.id.edtConfirmPassword)
        val btnRegister = view.findViewById<MaterialButton>(R.id.btnRegister)
        val btnGoLogin = view.findViewById<MaterialButton>(R.id.btnGoLogin)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)

        btnRegister.setOnClickListener {
            viewModel.register(
                email = edtEmail.text.toString(),
                password = edtPassword.text.toString(),
                confirmPassword = edtConfirmPassword.text.toString()
            )
        }

        btnGoLogin.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        viewModel.authState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is AuthUiState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                    btnRegister.isEnabled = false
                    btnGoLogin.isEnabled = false
                }

                is AuthUiState.Success -> {
                    progressBar.visibility = View.GONE
                    btnRegister.isEnabled = true
                    btnGoLogin.isEnabled = true

                    Toast.makeText(requireContext(), "Đăng ký thành công", Toast.LENGTH_SHORT).show()

                    parentFragmentManager.beginTransaction()
                        .replace(R.id.mainContainer, HomeFragment())
                        .commit()
                }

                is AuthUiState.Error -> {
                    progressBar.visibility = View.GONE
                    btnRegister.isEnabled = true
                    btnGoLogin.isEnabled = true

                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}