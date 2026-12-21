package com.exteragram.messenger

import android.content.Context
import org.telegram.messenger.ApplicationLoader

var translationProvider: Int
    get() = ApplicationLoader.applicationContext
        .getSharedPreferences("exteraconfig", Context.MODE_PRIVATE)
        .getInt("translationProvider", 0)
    set(value) = ApplicationLoader.applicationContext
        .getSharedPreferences("exteraconfig", Context.MODE_PRIVATE)
        .edit()
        .putInt("translationProvider", value)
        .apply()
