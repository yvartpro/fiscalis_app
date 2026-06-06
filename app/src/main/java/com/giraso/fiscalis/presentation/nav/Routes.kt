package com.giraso.fiscalis.presentation.nav

sealed class Routes(val route: String) {
  object Products : Routes("products")
  object Converter: Routes("converter")
  object History : Routes("history")
  object Cart : Routes("cart")
  object Qr : Routes("qr/{paymentRequest}") {
      fun createRoute(paymentRequest: String) = "qr/$paymentRequest"
  }
}
