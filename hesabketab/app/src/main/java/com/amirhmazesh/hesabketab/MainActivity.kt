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
        replace(fragment = DashboardFragment())
        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_dashboard -> {
                    if (supportFragmentManager.findFragmentById(R.id.flFragment) !is DashboardFragment) {
                        replace(DashboardFragment())
                    }
                    true
                }
                R.id.navigation_transactions -> {
                    if (supportFragmentManager.findFragmentById(R.id.flFragment) !is TransactionsFragment) {
                        replace(TransactionsFragment())
                    }
                    true
                }
                R.id.navigation_categories -> {
                    startActivity(Intent(this, ManageCategoriesActivity::class.java))
                    false // Don't select the item since it's an activity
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