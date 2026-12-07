/*

 This is the source code of exteraGram for Android.

 We do not and cannot prevent the use of our code,
 but be respectful and credit the original author.

 Copyright @exteraGram, 2022-2026

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.exteragram.messenger.utils.network

import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * Shared short-timeout OkHttp client for exteraGram network features.
 *
 * Ported from v13.2.2 verbatim (WAVE 0, engine/network layer).
 * Kotlin callers: `ExteraHttpClient.client`
 * Java callers:   `ExteraHttpClient.INSTANCE.getClient()` (the field also carries @JvmStatic)
 */
object ExteraHttpClient {
    @JvmStatic
    val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build()
    }
}