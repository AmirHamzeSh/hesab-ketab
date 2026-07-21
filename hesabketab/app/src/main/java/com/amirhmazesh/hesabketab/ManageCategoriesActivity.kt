package com.amirhmazesh.hesabketab

import android.os.Bundle
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.amirhmazesh.hesabketab.database.AppDatabase
import com.amirhmazesh.hesabketab.database.Category
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ManageCategoriesActivity : AppCompatActivity() {
    private lateinit var appDb: AppDatabase
    private lateinit var viewPager: ViewPager2
    private lateinit var tabLayout: TabLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_manage_categories)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        appDb = AppDatabase.getDatabase(this)
        
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        tabLayout = findViewById(R.id.tab_layout)
        viewPager = findViewById(R.id.view_pager)
        val fab = findViewById<FloatingActionButton>(R.id.fab_add_category)

        val pagerAdapter = CategoryPagerAdapter(this)
        viewPager.adapter = pagerAdapter

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = if (position == 0) "هزینه" else "درآمد"
        }.attach()

        fab.setOnClickListener { showAddCategoryDialog() }
    }

    private fun showAddCategoryDialog() {
        val editText = EditText(this)
        editText.hint = "نام دسته‌بندی"
        
        val currentType = if (viewPager.currentItem == 0) "expense" else "income"
        
        AlertDialog.Builder(this)
            .setTitle("افزودن دسته‌بندی جدید")
            .setView(editText)
            .setPositiveButton("افزودن") { _, _ ->
                val name = editText.text.toString()
                if (name.isNotBlank()) {
                    lifecycleScope.launch(Dispatchers.IO) {
                        appDb.categoryDao().insert(Category(name = name, type = currentType))
                    }
                }
            }
            .setNegativeButton("انصراف", null)
            .show()
    }
}
