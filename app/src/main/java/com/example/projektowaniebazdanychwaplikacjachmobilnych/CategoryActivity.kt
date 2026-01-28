package com.example.projektowaniebazdanychwaplikacjachmobilnych

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.CategoryEntity
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.db.AppDatabase
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.ShopRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class CategoryActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CategoryAdapter
    private lateinit var repository: ShopRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_categories)

        val db = AppDatabase.getDatabase(applicationContext)
        repository = ShopRepository(db.categoryDao(), db.productDao(), db.cartDao())

        recyclerView = findViewById(R.id.recyclerView)
        adapter = CategoryAdapter { category ->
            val intent = Intent(this, ProductActivity::class.java).apply {
                putExtra(ProductActivity.EXTRA_CATEGORY_ID, category.categoryId)
                putExtra(ProductActivity.EXTRA_CATEGORY_NAME, category.name)
            }
            startActivity(intent)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        findViewById<android.widget.Button>(R.id.btnCart).setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        lifecycleScope.launch(Dispatchers.IO) {
            repository.seedDemoDataIfEmpty()
        }

        lifecycleScope.launch {
            repository.categoriesFlow.collect { categories ->
                adapter.submitList(categories)
                Log.d("CategoryActivity", "Loaded ${categories.size} categories from Room database")
            }
        }
    }
}

class CategoryAdapter(
    private val onItemClick: (CategoryEntity) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.ViewHolder>() {
    private var categories = listOf<CategoryEntity>()

    fun submitList(newList: List<CategoryEntity>) {
        categories = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ViewHolder {
        val view = android.view.LayoutInflater.from(parent.context)
            .inflate(R.layout.category_row, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(categories[position])
    }

    override fun getItemCount() = categories.size

    inner class ViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        fun bind(category: CategoryEntity) {
            itemView.findViewById<android.widget.TextView>(R.id.tvName).text = category.name
            itemView.setOnClickListener { onItemClick(category) }
        }
    }
}
