package com.example.pcbbricks.network

import com.example.pcbbricks.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @androidx.annotation.Keep
    @Headers("Content-Type: application/json")
    @POST("api/auth/login.php") 
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @Headers("Content-Type: application/json")
    @POST("api/register.php") // JSON registration endpoint (api/auth/register.php only reads $_POST)
    suspend fun register(@Body request: SignUpRequest): Response<SignUpResponse>

    @Headers("Content-Type: application/json")
    @POST("api/admin/auth/login.php")
    suspend fun adminLogin(@Body request: LoginRequest): Response<LoginResponse>

    @GET("api/products/list.php")
    suspend fun getProducts(@Query("category_id") categoryId: String? = null): Response<ProductResponse>

    @GET("api/categories/list.php")
    suspend fun getCategories(): Response<CategoryResponse>

    @GET("api/orders/list.php")
    suspend fun getOrders(@Query("user_id") userId: String): Response<OrderResponse>

    @GET("api/admin/orders/list.php")
    suspend fun getAdminOrders(): Response<OrderResponse>

    @GET("api/products/details.php")
    @Headers("Content-Type: application/json")
    suspend fun getProductDetails(@Query("id") id: String): Response<ProductDetailResponse>

    @GET("api/auth/account/location.php")
    suspend fun getUserLocation(@Query("user_id") userId: String): Response<LocationResponse>

    @Multipart
    @POST("api/products/add.php")
    suspend fun addProduct(
        @Part("name") name: okhttp3.RequestBody,
        @Part("price") price: okhttp3.RequestBody,
        @Part("description") description: okhttp3.RequestBody,
        @Part("discount") discount: okhttp3.RequestBody,
        @Part("stock") stock: okhttp3.RequestBody,
        @Part("category_id") categoryId: okhttp3.RequestBody,
        @Part("districts") districts: okhttp3.RequestBody?,
        @Part("loading_charge") loadingCharge: okhttp3.RequestBody,
        @Part("transport_under_80") transportUnder80: okhttp3.RequestBody,
        @Part("transport_above_80") transportAbove80: okhttp3.RequestBody,
        @Part image: okhttp3.MultipartBody.Part?
    ): Response<SignUpResponse>

    @Multipart
    @POST("api/admin/products/update.php")
    suspend fun updateProduct(
        @Part("id") id: okhttp3.RequestBody,
        @Part("name") name: okhttp3.RequestBody,
        @Part("price") price: okhttp3.RequestBody,
        @Part("description") description: okhttp3.RequestBody,
        @Part("discount") discount: okhttp3.RequestBody,
        @Part("stock") stock: okhttp3.RequestBody,
        @Part("category_id") categoryId: okhttp3.RequestBody,
        @Part("districts") districts: okhttp3.RequestBody?,
        @Part("loading_charge") loadingCharge: okhttp3.RequestBody,
        @Part("transport_under_80") transportUnder80: okhttp3.RequestBody,
        @Part("transport_above_80") transportAbove80: okhttp3.RequestBody,
        @Part image: okhttp3.MultipartBody.Part?
    ): Response<SignUpResponse>

    @GET("api/admin/stock/dashboard.php")
    suspend fun getStockDashboard(): Response<StockDashboardResponse>

    @FormUrlEncoded
    @POST("api/admin/products/delete.php")
    suspend fun deleteProduct(@Field("id") id: String): Response<SignUpResponse>
}
