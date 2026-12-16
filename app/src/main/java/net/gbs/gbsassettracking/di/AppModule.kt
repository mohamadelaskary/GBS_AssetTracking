package net.gbs.gbsassettracking.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import net.gbs.gbsassettracking.data.remote.ApiService
import net.gbs.gbsassettracking.data.remote.BaseUrlInterceptor
import net.gbs.gbsassettracking.data.repository.RepositoryImp
import net.gbs.gbsassettracking.domain.repository.Repository
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    fun provideOkHttp(
        interceptor: BaseUrlInterceptor
    ): OkHttpClient {
        val logging = HttpLoggingInterceptor()
        logging.level = HttpLoggingInterceptor.Level.BODY
        return OkHttpClient.Builder()
            .addInterceptor (logging)
            .addInterceptor(interceptor)
            .addInterceptor { chain ->
                val original: Request = chain.request()
                val requestBuilder = original.newBuilder()
                    .addHeader("Accept", "application/json")
                    .addHeader("Content-Type", "application/json")
                val request: Request = requestBuilder.build()
                chain.proceed(request)
            }
            .build()
    }
    @Provides
    fun provideApi(client: OkHttpClient): ApiService {
        return Retrofit.Builder()
            .client(client)
            .baseUrl("http://localhost/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
    @Provides
    fun provideRepository(
        repo: RepositoryImp
    ): Repository = repo
}