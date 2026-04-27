package com.buidung.flashcard

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.buidung.flashcard.data.repository.AuthRepository
import com.buidung.flashcard.ui.auth.LoginFragment
import com.buidung.flashcard.ui.home.HomeFragment

class MainActivity : AppCompatActivity() {

    private val authRepository = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (savedInstanceState == null) {
            val startFragment = if (authRepository.getCurrentUser() != null) {
                HomeFragment()
            } else {
                LoginFragment()
            }

            supportFragmentManager.beginTransaction()
                .replace(R.id.mainContainer, startFragment)
                .commit()
        }
    }
}