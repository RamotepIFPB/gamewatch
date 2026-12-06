
package com.example.gamewatch.di

import androidx.room.Room
import com.example.gamewatch.data.local.WishlistDatabase
import com.example.gamewatch.data.local.dao.WishlistDao
import com.example.gamewatch.data.repository.CatalogGameRepository
import com.example.gamewatch.data.repository.WishlistRepository
import com.example.gamewatch.viewmodel.WishlistViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import com.example.gamewatch.viewmodel.AdminCatalogViewModel
import com.example.gamewatch.viewmodel.HomeViewModel
import com.example.gamewatch.viewmodel.CatalogViewModel
import com.example.gamewatch.data.repository.AuthRepository
import com.example.gamewatch.viewmodel.AuthViewModel

val appModule = module {

    // Banco de dados Room
    single<WishlistDatabase> {
        Room.databaseBuilder(
            androidContext(),
            WishlistDatabase::class.java,
            "gamewatch_database"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    // DAO
    single<WishlistDao> {
        get<WishlistDatabase>().wishlistDao()
    }

    // Repository da Wishlist
    single<WishlistRepository> {
        WishlistRepository(get())
    }

    // Repository do catálogo de jogos
    single<CatalogGameRepository> {
        CatalogGameRepository()
    }

    // ViewModel da Wishlist
    viewModel {
        WishlistViewModel(get(), get())
    }

    // ViewModel da área administrativa
    viewModel {
        AdminCatalogViewModel(get())
    }

    // ViewModel da página inicial
    viewModel {
        HomeViewModel(get())
    }

    // ViewModel do catálogo
    viewModel {
        CatalogViewModel(get())
    }

    // Repository de autenticação
    single<AuthRepository> {
        AuthRepository()
    }

// ViewModel de autenticação
    viewModel {
        AuthViewModel(get())
    }
}
