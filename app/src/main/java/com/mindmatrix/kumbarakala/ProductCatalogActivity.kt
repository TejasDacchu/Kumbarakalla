package com.mindmatrix.kumbarakala

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.mindmatrix.kumbarakala.data.Product
import com.mindmatrix.kumbarakala.databinding.ActivityProductCatalogBinding
import com.mindmatrix.kumbarakala.ui.ProductAdapter
import com.mindmatrix.kumbarakala.ui.ProductViewModel
import com.mindmatrix.kumbarakala.ui.ProductViewModelFactory
import kotlinx.coroutines.launch

class ProductCatalogActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProductCatalogBinding
    private val viewModel: ProductViewModel by viewModels {
        ProductViewModelFactory((application as KumbaraKalaApplication).productRepository)
    }

    private lateinit var adapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductCatalogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.my_products)

        setupRecyclerView()
        observeProducts()

        binding.fabAddProduct.setOnClickListener {
            val intent = Intent(this, AddProductActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupRecyclerView() {
        adapter = ProductAdapter(
            onEditClick = { product ->
                val intent = Intent(this, AddProductActivity::class.java).apply {
                    putExtra("EXTRA_PRODUCT_ID", product.id)
                }
                startActivity(intent)
            },
            onDeleteClick = { product ->
                showDeleteConfirmation(product)
            }
        )

        binding.rvProducts.apply {
            layoutManager = LinearLayoutManager(this@ProductCatalogActivity)
            adapter = this@ProductCatalogActivity.adapter
        }
    }

    private fun observeProducts() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allProducts.collect { products ->
                    adapter.submitList(products)
                }
            }
        }
    }

    private fun showDeleteConfirmation(product: Product) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_product)
            .setMessage(getString(R.string.delete_confirmation, product.name))
            .setPositiveButton(R.string.delete_product) { _, _ ->
                viewModel.delete(product)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
