package ru.evotor.framework.core.action.command.open_receipt_command

import android.content.Context
import android.os.Handler
import android.os.Looper
import ru.evotor.framework.core.ActivityStarter
import ru.evotor.framework.core.IntegrationManagerCallback
import ru.evotor.framework.core.IntegrationManagerImpl

fun OpenSellReceiptCommand.process(context: Context, callback: IntegrationManagerCallback) {
    val componentNameList = IntegrationManagerImpl.convertImplicitIntentToExplicitIntent(OpenSellReceiptCommand.NAME, context.applicationContext)
    if (componentNameList.isNullOrEmpty()) return

    val integrationManager = IntegrationManagerImpl(context.applicationContext)
    val activityStarter = ActivityStarter(context = context, isNewTask = true)
    val handler = Handler(Looper.getMainLooper())

    integrationManager.call(
        OpenSellReceiptCommand.NAME,
        componentNameList.first(),
        this,
        activityStarter,
        callback,
        handler,
    )
}

fun OpenPaybackReceiptCommand.process(context: Context, callback: IntegrationManagerCallback) {
    val componentNameList = IntegrationManagerImpl.convertImplicitIntentToExplicitIntent(OpenPaybackReceiptCommand.NAME, context.applicationContext)
    if (componentNameList.isNullOrEmpty()) return

    val integrationManager = IntegrationManagerImpl(context.applicationContext)
    val activityStarter = ActivityStarter(context = context, isNewTask = true)
    val handler = Handler(Looper.getMainLooper())

    integrationManager.call(
        OpenPaybackReceiptCommand.NAME,
        componentNameList.first(),
        this,
        activityStarter,
        callback,
        handler,
    )
}
