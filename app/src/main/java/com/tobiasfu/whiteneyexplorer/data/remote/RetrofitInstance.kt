package com.tobiasfu.whiteneyexplorer.data.remote

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {

    private val gson = GsonBuilder()
        .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        .create()

    val api: ArtworkApi = Retrofit.Builder()
        .baseUrl("https://whitney.org/api/")
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
        .create(ArtworkApi::class.java)
}
