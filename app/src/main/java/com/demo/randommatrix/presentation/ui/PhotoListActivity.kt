package com.demo.randommatrix.presentation.ui

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.demo.randommatrix.apiCalling.network.RetrofitClient
import com.demo.randommatrix.data.model.ApiItem
import com.demo.randommatrix.data.model.ApiProvider
import com.demo.randommatrix.databinding.ActivityPhotoListBinding
import com.demo.randommatrix.presentation.adapter.PhotoAdapter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * PhotoListActivity: Fetches and displays the OpenAPI API directory from APIS.guru.
 */
class PhotoListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPhotoListBinding
    private lateinit var apiAdapter: PhotoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPhotoListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        fetchApiDirectory()
    }

    private fun setupRecyclerView() {
        apiAdapter = PhotoAdapter(emptyList())
        binding.rvPhotos.adapter = apiAdapter
    }

    private fun fetchApiDirectory() {
        showLoading()
        
        RetrofitClient.instance.getApiDirectory().enqueue(object : Callback<Map<String, ApiProvider>> {
            override fun onResponse(
                call: Call<Map<String, ApiProvider>>, 
                response: Response<Map<String, ApiProvider>>
            ) {
                hideLoading()
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        val items = body.mapNotNull { (key, provider) ->
                            val preferredVersion = provider.preferred
                            val versionData = provider.versions?.get(preferredVersion)
                            val info = versionData?.info
                            
                            if (info != null) {
                                ApiItem(
                                    id = key,
                                    title = info.title ?: "No Title",
                                    description = info.description ?: "No Description",
                                    logoUrl = info.logo?.url,
                                    provider = info.providerName ?: key
                                )
                            } else null
                        }
                        apiAdapter.updateData(items)
                    } else {
                        showError("Empty response")
                    }
                } else {
                    showError("Error: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<Map<String, ApiProvider>>, t: Throwable) {
                hideLoading()
                showError("Failure: ${t.localizedMessage}")
            }
        })
    }

    private fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.rvPhotos.visibility = View.GONE
        binding.tvError.visibility = View.GONE
    }

    private fun hideLoading() {
        binding.progressBar.visibility = View.GONE
        binding.rvPhotos.visibility = View.VISIBLE
    }

    private fun showError(message: String) {
        binding.tvError.text = message
        binding.tvError.visibility = View.VISIBLE
        binding.rvPhotos.visibility = View.GONE
    }
}
