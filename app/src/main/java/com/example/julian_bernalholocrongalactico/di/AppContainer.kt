
package com.example.julian_bernalholocrongalactico.di

import com.example.julian_bernalholocrongalactico.data.remote.RetrofitClient
import com.example.julian_bernalholocrongalactico.data.repository.StarWarsRepository

class AppContainer {

    val repository: StarWarsRepository by lazy {
        StarWarsRepository(RetrofitClient.api)
    }
}
