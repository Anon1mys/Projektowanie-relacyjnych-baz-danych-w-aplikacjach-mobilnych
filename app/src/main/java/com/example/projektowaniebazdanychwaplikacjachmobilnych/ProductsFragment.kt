package com.example.projektowaniebazdanychwaplikacjachmobilnych

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.ProductEntity
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.ShopRepository
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.db.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProductsFragment : Fragment() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ProductFragmentAdapter
    private lateinit var repository: ShopRepository
    private var categoryId: Long? = null

    companion object {
        private const val ARG_CATEGORY_ID = "category_id"

        fun newInstance(categoryId: Long?): ProductsFragment {
            return ProductsFragment().apply {
                arguments = Bundle().apply {
                    categoryId?.let { putLong(ARG_CATEGORY_ID, it) }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        categoryId = arguments?.getLong(ARG_CATEGORY_ID)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_products, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = AppDatabase.getDatabase(requireContext())
        repository = ShopRepository(db.categoryDao(), db.productDao(), db.cartDao())

        recyclerView = view.findViewById(R.id.recyclerView)
        adapter = ProductFragmentAdapter { product ->
            lifecycleScope.launch {
                withContext(Dispatchers.IO) {
                    repository.addToCart(product.productId)
                }
            }
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        loadProducts()
    }

    private fun loadProducts() {
        lifecycleScope.launch {
            val products = withContext(Dispatchers.IO) {
                repository.getProducts(categoryId)
            }
            adapter.submitList(products)
        }
    }
}

class ProductFragmentAdapter(
    private val onAddClick: (ProductEntity) -> Unit
) : RecyclerView.Adapter<ProductFragmentAdapter.ViewHolder>() {
    private var products = listOf<ProductEntity>()

    fun submitList(newList: List<ProductEntity>) {
        products = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(products[position])
    }

    override fun getItemCount() = products.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(product: ProductEntity) {
            itemView.findViewById<android.widget.TextView>(R.id.tvName).text = product.name
            itemView.findViewById<android.widget.TextView>(R.id.tvPrice).text = "$${product.price}"
            itemView.findViewById<android.widget.Button>(R.id.btnAdd).setOnClickListener {
                onAddClick(product)
            }
        }
    }
}
