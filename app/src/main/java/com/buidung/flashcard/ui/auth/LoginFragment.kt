package com.buidung.flashcard.ui.auth

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.buidung.flashcard.R
import com.buidung.flashcard.ui.home.HomeFragment
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch

class LoginFragment : Fragment(R.layout.fragment_login) {

    private lateinit var viewModel: AuthViewModel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewModel = ViewModelProvider(this)[AuthViewModel::class.java]

        val edtEmail = view.findViewById<TextInputEditText>(R.id.edtEmail)
        val edtPassword = view.findViewById<TextInputEditText>(R.id.edtPassword)
        val btnLogin = view.findViewById<MaterialButton>(R.id.btnLogin)
        val btnGoRegister = view.findViewById<MaterialButton>(R.id.btnGoRegister)
        val btnGoogleLogin = view.findViewById<MaterialButton>(R.id.btnGoogleLogin)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)

        btnLogin.setOnClickListener {
            viewModel.login(
                email = edtEmail.text.toString(),
                password = edtPassword.text.toString()
            )
        }

        btnGoRegister.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.mainContainer, RegisterFragment())
                .addToBackStack(null)
                .commit()
        }

        btnGoogleLogin.setOnClickListener {
            signInWithGoogle()
        }

        viewModel.authState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is AuthUiState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                    btnLogin.isEnabled = false
                    btnGoRegister.isEnabled = false
                    btnGoogleLogin.isEnabled = false
                }

                is AuthUiState.Success -> {
                    progressBar.visibility = View.GONE
                    btnLogin.isEnabled = true
                    btnGoRegister.isEnabled = true
                    btnGoogleLogin.isEnabled = true

                    parentFragmentManager.beginTransaction()
                        .replace(R.id.mainContainer, HomeFragment())
                        .commit()
                }

                is AuthUiState.Error -> {
                    progressBar.visibility = View.GONE
                    btnLogin.isEnabled = true
                    btnGoRegister.isEnabled = true
                    btnGoogleLogin.isEnabled = true

                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun signInWithGoogle() {
        val context = requireContext()

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(getString(R.string.default_web_client_id))
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val credentialManager = CredentialManager.create(context)

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val result = credentialManager.getCredential(
                    context = context,
                    request = request
                )

                val credential = result.credential
                val googleIdTokenCredential = GoogleIdTokenCredential
                    .createFrom(credential.data)

                val idToken = googleIdTokenCredential.idToken

                val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)

                viewModel.loginWithGoogleCredential(firebaseCredential)

            } catch (e: GetCredentialException) {
                Toast.makeText(
                    context,
                    "Không lấy được tài khoản Google: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Google login error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}