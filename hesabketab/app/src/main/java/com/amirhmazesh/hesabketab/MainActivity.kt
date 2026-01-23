package com.amirhmazesh.hesabketab

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        replace(fragment = dashboardFragment())
        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_dashboard -> {
                    // اگر فرگمنت داشبورد از قبل نمایش داده نشده، آن را جایگزین کنید
                    if (supportFragmentManager.findFragmentById(R.id.flFragment) !is dashboardFragment) {
                        replace(dashboardFragment())
                    }
                    true // بازگشت true برای نشان دادن اینکه رویداد مدیریت شده است
                }
                R.id.navigation_transactions -> {
                    if (supportFragmentManager.findFragmentById(R.id.flFragment) !is transactionsFragment) {
                        replace(transactionsFragment())
                    }
                    true
                }
                else -> false
            }
        }
    }


    private fun replace(fragment: Fragment) {
        // Get fragment manager
        val fragmentManager = supportFragmentManager

        // Begin fragment transaction
        val fragmentTransaction = fragmentManager.beginTransaction()

        // Replace fragment and commit
        fragmentTransaction.replace(R.id.flFragment, fragment)
        fragmentTransaction.commit()
    }
}