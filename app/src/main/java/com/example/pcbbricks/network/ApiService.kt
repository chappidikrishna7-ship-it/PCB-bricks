package com.example.pcbbricks.network

import com.example.pcbbricks.model.LoginRequest
import com.example.pcbbricks.model.LoginResponse
import com.example.pcbbricks.model.SignUpRequest
import com.example.pcbbricks.model.SignUpResponse
import com.example.pcbbricks.model.CategoryResponse
import com.example.pcbbricks.model.ProductResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query
import com.example.pcbbricks.model.OrderResponse
import com.example.pcbbricks.model.ProductDetailResponse

interface ApiService {
    @androidx.annotation.Keep
    @Headers("Content-Type: application/json")
    @POST("auth/login.php")
    suspend fun login(@Body request: LoginRequest): retrofit2.Response<LoginResponse>

    @Headers("Content-Type: application/json")
    @POST("register.php")
    suspend fun register(@Body request: SignUpRequest): retrofit2.Response<SignUpResponse>

    @Headers("Content-Type: application/json")
    @POST("admin/auth/login.php")
    suspend fun adminLogin(@Body request: LoginRequest): retrofit2.Response<LoginResponse>

    @GET("products/list.php")
    suspend fun getProducts(@Query("category_id") categoryId: String? = null): retrofit2.Response<com.example.pcbbricks.model.ProductResponse>

    @GET("categories/list.php")
    suspend fun getCategories(): Response<CategoryResponse>

    @GET("orders/list.php")
    suspend fun getOrders(@Query("user_id") userId: String): Response<OrderResponse>

    @GET("admin/orders/list.php")
    suspend fun getAdminOrders(): Response<OrderResponse>

    @GET("products/details.php")
    @Headers("Content-Type: application/json")
    suspend fun getProductDetails(@Query("id") id: String): Response<ProductDetailResponse>

    @GET("auth/account/location.php")
    suspend fun getUserLocation(@Query("user_id") userId: String): Response<com.example.pcbbricks.model.LocationResponse>

    @retrofit2.http.Multipart
    @POST("products/add.php")
    suspend fun addProduct(
        @retrofit2.http.Part("name") name: okhttp3.RequestBody,
        @retrofit2.http.Part("price") price: okhttp3.RequestBody,
        @retrofit2.http.Part("description") description: okhttp3.RequestBody,
        @retrofit2.http.Part("discount") discount: okhttp3.RequestBody,
        @retrofit2.http.Part("stock") stock: okhttp3.RequestBody,
        @retrofit2.http.Part("category_id") categoryId: okhttp3.RequestBody,
        @retrofit2.http.Part image: okhttp3.MultipartBody.Part?
    ): retrofit2.Response<com.example.pcbbricks.model.SignUpResponse> // Reusing SignUpResponse since it has success/message
    @retrofit2.http.Multipart
    @POST("admin/products/update.php")
    suspend fun updateProduct(
        @retrofit2.http.Part("id") id: okhttp3.RequestBody,
        @retrofit2.http.Part("name") name: okhttp3.RequestBody,
        @retrofit2.http.Part("price") price: okhttp3.RequestBody,
        @retrofit2.http.Part("description") description: okhttp3.RequestBody,
        @retrofit2.http.Part("discount") discount: okhttp3.RequestBody,
        @retrofit2.http.Part("stock") stock: okhttp3.RequestBody,
        @retrofit2.http.Part("category_id") categoryId: okhttp3.RequestBody,
        @retrofit2.http.Part image: okhttp3.MultipartBody.Part?
    ): retrofit2.Response<com.example.pcbbricks.model.SignUpResponse>
    @GET("admin/stock/dashboard.php")
    suspend fun getStockDashboard(): Response<com.example.pcbbricks.model.StockDashboardResponse>
}
