package com.amirhmazesh.hesabketab

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.amirhmazesh.hesabketab.database.AppDatabase
import com.amirhmazesh.hesabketab.database.Category
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CategoryListFragment : Fragment() {
    private lateinit var appDb: AppDatabase
    private lateinit var adapter: CategoryAdapter
    private var type: String = "expense"

    companion object {
        private const val ARG_TYPE = "type"
        fun newInstance(type: String): CategoryListFragment {
            val fragment = CategoryListFragment()
            val args = Bundle()
            args.putString(ARG_TYPE, type)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        type = arguments?.getString(ARG_TYPE) ?: "expense"
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_category_list, container, false)
        appDb = AppDatabase.getDatabase(requireContext())
        
        val recyclerView = view.findViewById<RecyclerView>(R.id.rv_categories)
        adapter = CategoryAdapter(emptyList()) { category ->
            showDeleteConfirmationDialog(category)
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        loadCategories()
        
        return view
    }

    private fun loadCategories() {
        viewLifecycleOwner.lifecycleScope.launch {
            appDb.categoryDao().getCategoriesByType(type).collect { categories ->
                adapter.updateData(categories)
            }
        }
    }

    private fun showDeleteConfirmationDialog(category: Category) {
        AlertDialog.Builder(requireContext())
            .setTitle("حذف دسته‌بندی")
            .setMessage("آیا از حذف دسته‌بندی \"${category.name}\" مطمئن هستید؟")
            .setPositiveButton("بله") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
                    appDb.categoryDao().delete(category)
                }
            }
            .setNegativeButton("خیر", null)
            .show()
    }
}
