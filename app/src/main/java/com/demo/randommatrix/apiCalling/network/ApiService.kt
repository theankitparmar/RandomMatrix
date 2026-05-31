package com.demo.randommatrix.apiCalling.network

import com.demo.randommatrix.data.model.ApiProvider
import retrofit2.Call
import retrofit2.http.GET

/**
 * Retrofit API Interface for APIS.guru
 */
interface ApiService {
    
    @GET("v2/list.json")
    fun getApiDirectory(): Call<Map<String, ApiProvider>>
}
