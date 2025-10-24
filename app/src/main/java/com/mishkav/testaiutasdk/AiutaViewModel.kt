package com.mishkav.testaiutasdk

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aiuta.fashionsdk.Aiuta
import com.aiuta.fashionsdk.aiuta
import com.aiuta.fashionsdk.authentication.ApiKeyAuthenticationStrategy
import com.aiuta.fashionsdk.configuration.aiutaConfiguration
import com.aiuta.fashionsdk.configuration.defaults.features.consent.defaultConsent
import com.aiuta.fashionsdk.configuration.defaults.features.selector.defaultImagePicker
import com.aiuta.fashionsdk.configuration.defaults.features.share.defaultShare
import com.aiuta.fashionsdk.configuration.defaults.features.tryon.defaultTryOn
import com.aiuta.fashionsdk.configuration.defaults.theme.defaultAiutaUserInterfaceConfiguration
import com.aiuta.fashionsdk.configuration.features.features
import com.aiuta.fashionsdk.configuration.features.tryon.cart.handler.AiutaTryOnCartFeatureHandler
import com.aiuta.fashionsdk.configuration.ui.actions.AiutaUserInterfaceActions
import com.aiuta.fashionsdk.context.AiutaPlatformContext
import com.aiuta.fashionsdk.logger.DebugAiutaLogger
import com.aiuta.fashionsdk.tryon.core.AiutaTryOn
import com.aiuta.fashionsdk.tryon.core.domain.models.ProductGenerationItem
import com.mishkav.testaiutasdk.aiuta.semiDefaultOnboarding
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class AiutaViewModel : ViewModel() {
    val activeProductItem: MutableStateFlow<ProductGenerationItem?> = MutableStateFlow(null)

    fun buildAiutaConfiguration(context: AiutaPlatformContext) = aiutaConfiguration {
        aiuta = buildAiuta(context)

        features {
            semiDefaultOnboarding()

            defaultConsent(termsOfServiceUrl = "https://you-domain.com/you-tos")
            defaultImagePicker()
            defaultTryOn(
                cartHandler = object : AiutaTryOnCartFeatureHandler {
                    override fun addToCart(productId: String) {
                        println("CLICK ADD TO CART")
                    }
                }
            )
            defaultShare()
        }

        defaultAiutaUserInterfaceConfiguration(
            actions = object : AiutaUserInterfaceActions {
                override fun closeClick() {
                    println("CLICK CLOSE")
                }
            },
        )
    }

    fun loadActiveProduct(aiutaTryOn: AiutaTryOn) {
        viewModelScope.launch {
            // Let's get catalogs
            val catalogs = aiutaTryOn.getProductCatalogs().result

            // Take first catalog and get first page of product items
            val productItems =
                catalogs.firstOrNull()?.let {
                    aiutaTryOn.getProductItems(
                        catalogName = it.catalogName,
                    )
                }

            // And finally take first product item
            activeProductItem.value = productItems?.result?.firstOrNull()
        }
    }

    private fun buildAiuta(context: AiutaPlatformContext): Aiuta = aiuta {
        val API_KEY = "YOUR_API_KEY"
        authenticationStrategy = ApiKeyAuthenticationStrategy(API_KEY)
        platformContext = context
        logger = DebugAiutaLogger()
    }
}
