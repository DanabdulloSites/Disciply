package com.approach.applanner

import android.app.Application
import com.approach.applanner.work.ReconcileWorker

class ApApp : Application() {
    override fun onCreate() { super.onCreate(); ReconcileWorker.enqueue(this) }
}
