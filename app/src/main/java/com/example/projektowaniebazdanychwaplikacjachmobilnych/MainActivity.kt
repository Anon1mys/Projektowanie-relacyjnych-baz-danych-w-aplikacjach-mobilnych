package com.example.projektowaniebazdanychwaplikacjachmobilnych

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<android.widget.Button>(R.id.btnCategories).setOnClickListener {
            showCategories()
        }
        findViewById<android.widget.Button>(R.id.btnProducts).setOnClickListener {
            showProducts(null)
        }
        findViewById<android.widget.Button>(R.id.btnCart).setOnClickListener {
            showCart()
        }

        if (savedInstanceState == null) {
            showCategories()
        }
    }

    fun showCategories() {
        supportFragmentManager.commit {
            replace(R.id.fragmentContainer, CategoriesFragment())
        }
    }

    fun showProducts(categoryId: Long?) {
        supportFragmentManager.commit {
            replace(R.id.fragmentContainer, ProductsFragment.newInstance(categoryId))
        }
    }

    fun showCart() {
        supportFragmentManager.commit {
            replace(R.id.fragmentContainer, CartFragment())
        }
    }
}
