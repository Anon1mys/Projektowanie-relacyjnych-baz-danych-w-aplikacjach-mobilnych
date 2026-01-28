package com.example.projektowaniebazdanychwaplikacjachmobilnych

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.dao.CartItemWithProduct
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.db.AppDatabase
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.ShopRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class CartActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvTotal: android.widget.TextView
    private lateinit var adapter: CartAdapter
    private lateinit var repository: ShopRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val db = AppDatabase.getDatabase(applicationContext)
        repository = ShopRepository(db.categoryDao(), db.productDao(), db.cartDao())

        findViewById<android.widget.Button>(R.id.btnBack).setOnClickListener {
            finish()
        }

        tvTotal = findViewById(R.id.tvTotal)
        recyclerView = findViewById(R.id.recyclerView)
        adapter = CartAdapter(
            onIncrement = { cartItemId ->
                lifecycleScope.launch(Dispatchers.IO) {
                    repository.incrementCartItem(cartItemId)
                }
            },
            onDecrement = { cartItemId ->
                lifecycleScope.launch(Dispatchers.IO) {
                    repository.decrementCartItem(cartItemId)
                }
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        findViewById<android.widget.Button>(R.id.btnClear).setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {
                repository.clearCart()
            }
        }

        lifecycleScope.launch {
            repository.cartFlow.collect { cartItems ->
                adapter.submitList(cartItems)
                val total = cartItems.sumOf { it.product.price * it.cartItem.quantity }
                tvTotal.text = "Total: $${String.format("%.2f", total)}"
                Log.d("CartActivity", "Loaded ${cartItems.size} cart items from Room database. Total: $${String.format("%.2f", total)}")
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}

class CartAdapter(
    private val onIncrement: (Long) -> Unit,
    private val onDecrement: (Long) -> Unit
) : RecyclerView.Adapter<CartAdapter.ViewHolder>() {
    private var cartItems = listOf<CartItemWithProduct>()

    fun submitList(newList: List<CartItemWithProduct>) {
        cartItems = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ViewHolder {
        val view = android.view.LayoutInflater.from(parent.context)
            .inflate(R.layout.cart_row, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(cartItems[position])
    }

    override fun getItemCount() = cartItems.size

    inner class ViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        fun bind(item: CartItemWithProduct) {
            itemView.findViewById<android.widget.TextView>(R.id.tvName).text = item.product.name
            itemView.findViewById<android.widget.TextView>(R.id.tvPrice).text = "$${item.product.price}"
            itemView.findViewById<android.widget.TextView>(R.id.tvQuantity).text = item.cartItem.quantity.toString()

            itemView.findViewById<android.widget.Button>(R.id.btnIncrease).setOnClickListener {
                onIncrement(item.cartItem.cartItemId)
            }
            itemView.findViewById<android.widget.Button>(R.id.btnDecrease).setOnClickListener {
                onDecrement(item.cartItem.cartItemId)
            }
        }
    }
}
