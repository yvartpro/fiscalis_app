package com.giraso.fiscalis.data.di

import com.giraso.fiscalis.data.local.TokenStore
import com.giraso.fiscalis.data.remote.AppClient
import com.giraso.fiscalis.data.remote.provideHttpClient
import com.giraso.fiscalis.data.repository.CitizenRepository
import com.giraso.fiscalis.data.repository.CitizenRepositoryImpl
import com.giraso.fiscalis.data.repository.ExchangeRepository
import com.giraso.fiscalis.data.repository.ExchangeRepositoryImpl
import com.giraso.fiscalis.data.repository.InvoiceRepo
import com.giraso.fiscalis.data.repository.InvoiceRepoImpl
import com.giraso.fiscalis.data.repository.MockCitizenRepository
import com.giraso.fiscalis.data.repository.MockInvoiceRepo
import com.giraso.fiscalis.presentation.CitizenViewModel
import com.giraso.fiscalis.presentation.ExchangeViewModel
import com.giraso.fiscalis.utils.ToastViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

const val BASE_URL = "http://192.168.1.138:8000/api" // "http://192.168.1.228:5000"
const val USE_MOCK_DATA = false

val appModule = module {
    single { provideHttpClient() }
    single { TokenStore(get()) }
    single { AppClient(get(), BASE_URL) }

    single<CitizenRepository> {
        if (USE_MOCK_DATA) MockCitizenRepository(get(), get()) else CitizenRepositoryImpl(get(), get())
    }
    single<InvoiceRepo> {
        if (USE_MOCK_DATA) MockInvoiceRepo() else InvoiceRepoImpl(get())
    }
    // Exchange rate repository
    single<ExchangeRepository> { ExchangeRepositoryImpl(get()) }

    viewModel { ToastViewModel() }
    viewModel { CitizenViewModel(get(), get()) }
    viewModel { ExchangeViewModel(get()) }
}
