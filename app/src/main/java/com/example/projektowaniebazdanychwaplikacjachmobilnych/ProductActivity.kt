package com.example.projektowaniebazdanychwaplikacjachmobilnych

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.ProductEntity
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.db.AppDatabase
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.ShopRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class ProductActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_CATEGORY_ID = "category_id"
        const val EXTRA_CATEGORY_NAME = "category_name"
    }

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ProductAdapter
    private lateinit var repository: ShopRepository
    private var categoryId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_products)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        categoryId = intent.getLongExtra(EXTRA_CATEGORY_ID, 0)
        val categoryName = intent.getStringExtra(EXTRA_CATEGORY_NAME) ?: "Products"
        supportActionBar?.title = categoryName

        val db = AppDatabase.getDatabase(applicationContext)
        repository = ShopRepository(db.categoryDao(), db.productDao(), db.cartDao())

        recyclerView = findViewById(R.id.recyclerView)
        adapter = ProductAdapter { product ->
            lifecycleScope.launch(Dispatchers.IO) {
                repository.addToCart(product.productId)
            }
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        findViewById<android.widget.Button>(R.id.btnCart).setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        lifecycleScope.launch {
            repository.productsByCategoryFlow(categoryId).collect { products ->
                adapter.submitList(products)
                Log.d("ProductActivity", "Loaded ${products.size} products from Room database for category $categoryId")
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}

class ProductAdapter(
    private val onAddClick: (ProductEntity) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ViewHolder>() {
    private var products = listOf<ProductEntity>()

    fun submitList(newList: List<ProductEntity>) {
        products = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ViewHolder {
        val view = android.view.LayoutInflater.from(parent.context)
            .inflate(R.layout.product_row, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(products[position])
    }

    override fun getItemCount() = products.size

    inner class ViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        fun bind(product: ProductEntity) {
            itemView.findViewById<android.widget.TextView>(R.id.tvName).text = product.name
            itemView.findViewById<android.widget.TextView>(R.id.tvPrice).text = "$${product.price}"
            itemView.findViewById<android.widget.Button>(R.id.btnAdd).setOnClickListener {
                onAddClick(product)
            }
        }
    }
}
