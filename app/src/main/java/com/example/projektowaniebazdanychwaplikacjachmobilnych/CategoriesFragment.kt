package com.example.projektowaniebazdanychwaplikacjachmobilnych

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.CategoryEntity
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.ShopRepository
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.db.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CategoriesFragment : Fragment() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CategoryFragmentAdapter
    private lateinit var repository: ShopRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_categories, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val db = AppDatabase.getDatabase(requireContext())
        repository = ShopRepository(db.categoryDao(), db.productDao(), db.cartDao())

        recyclerView = view.findViewById(R.id.recyclerView)
        adapter = CategoryFragmentAdapter { category ->
            (activity as? MainActivity)?.showProducts(category.categoryId)
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        view.findViewById<View>(R.id.btnLoadDemo).setOnClickListener {
            lifecycleScope.launch {
                withContext(Dispatchers.IO) {
                    repository.loadDemoData()
                }
                loadCategories()
            }
        }

        loadCategories()
    }

    private fun loadCategories() {
        lifecycleScope.launch {
            val categories = withContext(Dispatchers.IO) {
                repository.getCategories()
            }
            adapter.submitList(categories)
        }
    }
}

class CategoryFragmentAdapter(
    private val onItemClick: (CategoryEntity) -> Unit
) : RecyclerView.Adapter<CategoryFragmentAdapter.ViewHolder>() {
    private var categories = listOf<CategoryEntity>()

    fun submitList(newList: List<CategoryEntity>) {
        categories = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(categories[position])
    }

    override fun getItemCount() = categories.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(category: CategoryEntity) {
            itemView.findViewById<android.widget.TextView>(R.id.tvName).text = category.name
            itemView.setOnClickListener { onItemClick(category) }
        }
    }
}
