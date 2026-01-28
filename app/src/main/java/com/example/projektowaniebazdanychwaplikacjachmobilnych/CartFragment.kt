package com.example.projektowaniebazdanychwaplikacjachmobilnych

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.CartRow
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.ShopRepository
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.db.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CartFragment : Fragment() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvTotal: android.widget.TextView
    private lateinit var adapter: CartFragmentAdapter
    private lateinit var repository: ShopRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_cart, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = AppDatabase.getDatabase(requireContext())
        repository = ShopRepository(db.categoryDao(), db.productDao(), db.cartDao())

        tvTotal = view.findViewById(R.id.tvTotal)
        recyclerView = view.findViewById(R.id.recyclerView)
        adapter = CartFragmentAdapter(
            onIncrease = { cartId, currentQty ->
                lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        repository.changeCartQty(cartId, currentQty + 1)
                    }
                    loadCart()
                }
            },
            onDecrease = { cartId, currentQty ->
                lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        repository.changeCartQty(cartId, currentQty - 1)
                    }
                    loadCart()
                }
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        loadCart()
    }

    override fun onResume() {
        super.onResume()
        loadCart()
    }

    private fun loadCart() {
        lifecycleScope.launch {
            val cartRows = withContext(Dispatchers.IO) {
                repository.getCartRows()
            }
            adapter.submitList(cartRows)
            val total = cartRows.sumOf { it.price * it.quantity }
            tvTotal.text = "Total: $${String.format("%.2f", total)}"
        }
    }
}

class CartFragmentAdapter(
    private val onIncrease: (Long, Int) -> Unit,
    private val onDecrease: (Long, Int) -> Unit
) : RecyclerView.Adapter<CartFragmentAdapter.ViewHolder>() {
    private var cartRows = listOf<CartRow>()

    fun submitList(newList: List<CartRow>) {
        cartRows = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(cartRows[position])
    }

    override fun getItemCount() = cartRows.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(cartRow: CartRow) {
            itemView.findViewById<android.widget.TextView>(R.id.tvName).text = cartRow.productName
            itemView.findViewById<android.widget.TextView>(R.id.tvPrice).text = "$${cartRow.price}"
            itemView.findViewById<android.widget.TextView>(R.id.tvQuantity).text = cartRow.quantity.toString()
            
            itemView.findViewById<android.widget.Button>(R.id.btnIncrease).setOnClickListener {
                onIncrease(cartRow.cartId, cartRow.quantity)
            }
            itemView.findViewById<android.widget.Button>(R.id.btnDecrease).setOnClickListener {
                onDecrease(cartRow.cartId, cartRow.quantity)
            }
        }
    }
}
