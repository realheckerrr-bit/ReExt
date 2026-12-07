/*

 This is the source code of exteraGram for Android.

 We do not and cannot prevent the use of our code,
 but be respectful and credit the original author.

 Copyright @exteraGram, 2022-2026

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.exteragram.messenger.utils.network;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.Utilities;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

public class ExchangeRates {

    private static final Gson GSON = new Gson();
    private static final OkHttpClient HTTP_CLIENT = new OkHttpClient();

    private static SharedPreferences getPrefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences("exteraconfig", Context.MODE_PRIVATE);
    }

    public static final String USD = "USD";
    public static final String EUR = "EUR";
    public static final String RUB = "RUB";
    public static final String GBP = "GBP";
    public static final String KZT = "KZT";
    public static final String TRY = "TRY";
    public static final String UAH = "UAH";
    public static final String PLN = "PLN";
    public static final String AED = "AED";
    public static final String CNY = "CNY";
    public static final String JPY = "JPY";
    public static final String BYN = "BYN";
    public static final String ILS = "ILS";
    public static final String CZK = "CZK";
    public static final String INR = "INR";
    public static final String GRAM = "TON";
    public static final String BTC = "BTC";
    public static final String ETH = "ETH";
    public static final String SOL = "SOL";
    public static final String USDT = "USDT";

    public static final List<String> FIAT_CURRENCIES = Collections.unmodifiableList(Arrays.asList(
            AED, "AFN", "ALL", "AMD", "AOA", "ARS", "AUD", "AWG", "AZN", "BAM", "BBD", "BDT", "BHD", "BIF",
            "BMD", "BND", "BOB", "BRL", "BSD", "BTN", "BWP", BYN, "BZD", "CAD", "CDF", "CHF", "CLP", CNY,
            "COP", "CRC", "CUP", "CVE", CZK, "DJF", "DKK", "DOP", "DZD", "EGP", "ETB", EUR, "FJD", "FKP", GBP,
            "GEL", "GHS", "GIP", "GMD", "GNF", "GTQ", "GYD", "HKD", "HNL", "HTG", "HUF", "IDR", ILS, INR,
            "IQD", "IRR", "ISK", "JMD", "JOD", JPY, "KES", "KGS", "KHR", "KMF", "KRW", "KWD", "KYD", KZT,
            "LAK", "LBP", "LKR", "LRD", "LSL", "LYD", "MAD", "MDL", "MGA", "MKD", "MMK", "MNT", "MOP", "MRU",
            "MUR", "MVR", "MWK", "MXN", "MYR", "MZN", "NAD", "NGN", "NIO", "NOK", "NPR", "NZD", "OMR", "PAB",
            "PEN", "PGK", "PHP", "PKR", PLN, "PYG", "QAR", "RON", "RSD", RUB, "RWF", "SAR", "SBD", "SCR",
            "SDG", "SEK", "SGD", "SHP", "SOS", "SRD", "SSP", "SYP", "SZL", "THB", "TJS", "TMT", "TND", "TOP",
            TRY, "TTD", "TWD", "TZS", UAH, "UGX", USD, "UYU", "UZS", "VES", "VND", "VUV", "WST", "XAF", "XCD",
            "XOF", "XPF", "YER", "ZAR", "ZMW"
    ));

    private static final Set<String> CURRENCIES = new HashSet<>(FIAT_CURRENCIES);

    static {
        CURRENCIES.addAll(Arrays.asList(GRAM, BTC, ETH, SOL, USDT));
    }

    private static final int CACHE_TTL = 5 * 60 * 1000;
    private static final String CACHE_KEY = "exchangeRatesCache";
    private static final String TIMESTAMP_KEY = "exchangeRatesTimestamp";

    private static volatile State cacheValue;

    private static final ArrayList<Utilities.Callback<State>> pendingCallbacks = new ArrayList<>();
    private static boolean remoteInFlight;

    private static class CoinbaseResponse {
        @SerializedName("data")
        Data data;
    }

    private static class Data {
        @SerializedName("currency")
        String currency;
        @SerializedName("rates")
        Map<String, String> rates;
    }

    public static final class State {
        private final Map<String, BigDecimal> usdRates;
        private final long time;

        public State(Map<String, BigDecimal> usdRates, long time) {
            this.usdRates = usdRates;
            this.time = time;
        }

        public Map<String, BigDecimal> usdRates() {
            return usdRates;
        }

        public long time() {
            return time;
        }

        public static final DecimalFormat formatter = new DecimalFormat("#.##");

        static {
            formatter.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));
        }

        public BigDecimal getUsdRate(String currency) {
            if (currency == null) return null;
            return usdRates.get(normalize(currency));
        }

        public BigDecimal getRate(String from, String to) {
            BigDecimal fromUsd = getUsdRate(from);
            BigDecimal toUsd = getUsdRate(to);
            if (fromUsd == null || toUsd == null || toUsd.signum() == 0) {
                return null;
            }
            return fromUsd.divide(toUsd, 12, RoundingMode.HALF_UP);
        }

        public double formatDonate(String currency, double fallbackRate, float usdAmount) {
            BigDecimal rateBD = getRate(ExchangeRates.USD, currency);
            double rate = rateBD != null ? rateBD.doubleValue() : fallbackRate;

            double finalAmount = rate * usdAmount;

            if ("ton".equalsIgnoreCase(currency)) {
                int markupPercent = 10;
                finalAmount += finalAmount * (markupPercent / 100.0);
            }

            return Double.parseDouble(formatter.format(finalAmount));
        }
    }

    private static void completeRemote(State state) {
        ArrayList<Utilities.Callback<State>> callbacks;
        synchronized (pendingCallbacks) {
            remoteInFlight = false;
            callbacks = new ArrayList<>(pendingCallbacks);
            pendingCallbacks.clear();
        }
        for (Utilities.Callback<State> callback : callbacks) {
            callback.run(state);
        }
    }

    public static State getCached() {
        if (cacheValue == null) {
            try {
                String json = getPrefs().getString(CACHE_KEY, null);
                if (json != null) {
                    cacheValue = GSON.fromJson(json, State.class);
                }
            } catch (Exception e) {
                FileLog.e(e);
            }
        }
        return cacheValue;
    }

    public static State peekCached() {
        return cacheValue;
    }

    public static void clearCache() {
        getPrefs().edit().putLong(TIMESTAMP_KEY, 0).apply();
        cacheValue = null;
    }

    public static List<String> getSupportedCurrencies() {
        return new ArrayList<>(CURRENCIES);
    }

    public static boolean isSupportedCurrency(String currency) {
        return CURRENCIES.contains(normalize(currency));
    }

    public static String getLocalCurrency(int account) {
        try {
            String currency = normalize(java.util.Currency.getInstance(Locale.getDefault()).getCurrencyCode());
            return CURRENCIES.contains(currency) ? currency : null;
        } catch (Exception e) {
            return null;
        }
    }

    public static void fetch(Utilities.Callback<State> callback) {
        if (callback == null) {
            return;
        }
        State cached = getCached();
        long lastTime = getPrefs().getLong(TIMESTAMP_KEY, 0);
        if (cached != null && System.currentTimeMillis() - lastTime < CACHE_TTL) {
            callback.run(cached);
            return;
        }

        synchronized (pendingCallbacks) {
            pendingCallbacks.add(callback);
            if (remoteInFlight) {
                return;
            }
            remoteInFlight = true;
        }

        Request request = new Request.Builder()
                .url("https://api.coinbase.com/v2/exchange-rates?currency=" + USD)
                .build();

        HTTP_CLIENT.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                FileLog.e(e);
                completeRemote(null);
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) {
                if (!response.isSuccessful()) {
                    response.close();
                    onFailure(call, new IOException("Unexpected code " + response));
                    return;
                }
                try (ResponseBody body = response.body()) {
                    State state = parseState(GSON.fromJson(body.charStream(), CoinbaseResponse.class));
                    if (state != null) {
                        cacheValue = state;
                        try {
                            getPrefs().edit()
                                    .putString(CACHE_KEY, GSON.toJson(state))
                                    .putLong(TIMESTAMP_KEY, System.currentTimeMillis())
                                    .apply();
                        } catch (Exception e) {
                            FileLog.e(e);
                        }
                    }
                    completeRemote(state);
                } catch (Exception e) {
                    FileLog.e(e);
                    completeRemote(null);
                }
            }
        });
    }

    private static State parseState(CoinbaseResponse response) {
        if (response == null || response.data == null || response.data.rates == null) {
            return null;
        }
        Map<String, BigDecimal> usdRates = new HashMap<>();
        for (String code : CURRENCIES) {
            BigDecimal usdRate = parseUsdRate(code, response.data.rates);
            if (usdRate != null) {
                usdRates.put(code, usdRate);
            }
        }
        if (usdRates.isEmpty()) {
            return null;
        }
        return new State(usdRates, System.currentTimeMillis());
    }

    private static BigDecimal parseUsdRate(String currency, Map<String, String> rates) {
        if (USD.equals(currency)) {
            return BigDecimal.ONE;
        }
        String value = rates.get(currency);
        if (value == null) {
            return null;
        }
        try {
            BigDecimal rate = new BigDecimal(value);
            if (rate.signum() == 0) {
                return null;
            }
            return BigDecimal.ONE.divide(rate, 16, RoundingMode.HALF_UP);
        } catch (Exception e) {
            FileLog.e(e);
            return null;
        }
    }

    private static String normalize(String currency) {
        if (currency == null) return "";
        return currency.trim().toUpperCase(Locale.ROOT);
    }
}
