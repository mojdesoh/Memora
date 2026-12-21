package com.mojdesoh.memora

import android.app.Application
import com.mojdesoh.memora.data.MemoraDatabase
import com.mojdesoh.memora.repository.MemoraRepository

class MemoraApplication : Application() {

    val repository: MemoraRepository by lazy {
        val db = MemoraDatabase.getInstance(this)
        MemoraRepository(db.wordSetDao(), db.cardDao())
    }
}
