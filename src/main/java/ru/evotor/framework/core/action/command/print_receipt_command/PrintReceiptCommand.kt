package ru.evotor.framework.core.action.command.print_receipt_command

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import ru.evotor.IBundlable
import ru.evotor.framework.calculator.MoneyCalculator
import ru.evotor.framework.core.ActivityStarter
import ru.evotor.framework.core.IntegrationManagerCallback
import ru.evotor.framework.core.IntegrationManagerImpl
import ru.evotor.framework.core.action.datamapper.PrintReceiptMapper
import ru.evotor.framework.core.action.event.receipt.changes.receipt.SetExtra
import ru.evotor.framework.getMoney
import ru.evotor.framework.optBoolean
import ru.evotor.framework.payment.PaymentType
import ru.evotor.framework.receipt.Payment
import ru.evotor.framework.receipt.Receipt
import java.math.BigDecimal
import java.util.*

/**
 * Родительский класс команд печати чеков различных типов.
 * @param printReceipts Список чеков для печати.
 * @param extra Дополнительные данные к чеку.
 * @param clientPhone Телефон клиента.
 * @param clientEmail Электронная почта клиента.
 * @param receiptDiscount Скидка на чек.
 * @param paymentAddress Адрес места расчёта
 * @param paymentPlace Место расчёта
 * @param userUuid Идентификатор сотрудника в формате `uuid4`, от лица которого будет произведена операция. Если передано null, то будет выбран текущий авторизованный сотрудник. @see ru.evotor.framework.users.UserAPI
 * @param receiptFromInternet Признак расчета в сети «Интернет»
 * @param remoteSale Признак дистанционной продажи товаров
 */
abstract class PrintReceiptCommand(
    val printReceipts: List<Receipt.PrintReceipt>,
    val extra: SetExtra?,
    val clientPhone: String?,
    val clientEmail: String?,
    val receiptDiscount: BigDecimal?,
    val paymentAddress: String?,
    val paymentPlace: String?,
    val userUuid: String?,
    val receiptFromInternet: Boolean?,
    val remoteSale: Boolean?
) : IBundlable {
    internal fun process(context: Context, callback: IntegrationManagerCallback, action: String) {
        val componentNameList = IntegrationManagerImpl.convertImplicitIntentToExplicitIntent(action, context.applicationContext)
        if (componentNameList == null || componentNameList.isEmpty()) {
            return
        }
        IntegrationManagerImpl(context.applicationContext)
            .call(
                action,
                componentNameList[0],
                this,
                ActivityStarter(context),
                callback,
                Handler(Looper.getMainLooper())
            )
    }

    override fun toBundle(): Bundle {
        val bundle = Bundle()
        bundle.putParcelableArrayList(KEY_PRINT_RECEIPTS, printReceipts.mapTo(ArrayList(), { PrintReceiptMapper.toBundle(it) }))
        bundle.putBundle(KEY_RECEIPT_EXTRA, extra?.toBundle())
        bundle.putString(KEY_CLIENT_EMAIL, clientEmail)
        bundle.putString(KEY_CLIENT_PHONE, clientPhone)
        bundle.putString(
            KEY_RECEIPT_DISCOUNT,
            receiptDiscount?.toPlainString()
                ?: BigDecimal.ZERO.toPlainString()
        )
        bundle.putString(KEY_PAYMENT_ADDRESS, paymentAddress)
        bundle.putString(KEY_PAYMENT_PLACE, paymentPlace)
        bundle.putString(KEY_USER_UUID, userUuid)
        receiptFromInternet?.let { bundle.putBoolean(KEY_RECEIPT_FROM_INTERNET, it) }
        remoteSale?.let { bundle.putBoolean(KEY_REMOTE_SALE, it) }
        return bundle
    }

    companion object {
        /**
         * Разрешение для отправки чеков по СМС или электронной почте.
         *
         * Указывайте разрешение в манифесте приложения, в элементе `<uses-permission android:name="" />` до элемента `<application>`.
         */
        const val NAME_PERMISSION = "ru.evotor.permission.receipt.print.INTERNET_RECEIPT"

        private const val KEY_PRINT_RECEIPTS = "printReceipts"
        private const val KEY_RECEIPT_EXTRA = "extra"
        private const val KEY_CLIENT_EMAIL = "clientEmail"
        private const val KEY_CLIENT_PHONE = "clientPhone"
        private const val KEY_RECEIPT_DISCOUNT = "receiptDiscount"
        private const val KEY_PAYMENT_ADDRESS = "paymentAddress"
        private const val KEY_PAYMENT_PLACE = "paymentPlace"
        private const val KEY_USER_UUID = "userUuid"
        private const val KEY_RECEIPT_FROM_INTERNET = "receiptFromInternet"
        private const val KEY_REMOTE_SALE = "remoteSale"

        internal fun getPrintReceipts(bundle: Bundle): List<Receipt.PrintReceipt> {
            return bundle.getParcelableArrayList<Bundle>(KEY_PRINT_RECEIPTS)
                ?.mapNotNull { PrintReceiptMapper.from(it) }
                ?: emptyList()
        }

        internal fun getSetExtra(bundle: Bundle): SetExtra? {
            return SetExtra.from(bundle.getBundle(KEY_RECEIPT_EXTRA))
        }

        internal fun getClientPhone(bundle: Bundle): String? {
            return bundle.getString(KEY_CLIENT_PHONE, null)
        }

        internal fun getClientEmail(bundle: Bundle): String? {
            return bundle.getString(KEY_CLIENT_EMAIL, null)
        }

        internal fun getReceiptDiscount(bundle: Bundle): BigDecimal? {
            return bundle.getMoney(KEY_RECEIPT_DISCOUNT) ?: BigDecimal.ZERO
        }

        internal fun getPaymentAddress(bundle: Bundle): String? {
            return bundle.getString(KEY_PAYMENT_ADDRESS, null)
        }

        internal fun getPaymentPlace(bundle: Bundle): String? {
            return bundle.getString(KEY_PAYMENT_PLACE, null)
        }

        internal fun getUserUuid(bundle: Bundle): String? {
            return bundle.getString(KEY_USER_UUID, null)
        }

        internal fun getReceiptFromInternet(bundle: Bundle): Boolean? {
            return bundle.optBoolean(KEY_RECEIPT_FROM_INTERNET)
        }

        internal fun getRemoteSale(bundle: Bundle): Boolean? {
            return bundle.optBoolean(KEY_REMOTE_SALE)
        }

        internal fun calculateChanges(sum: BigDecimal, payments: List<Payment>): Map<Payment, BigDecimal> {
            var remaining = MoneyCalculator.subtract(payments.sumByBigDecimal { it.value }, sum)
            val result = HashMap<Payment, BigDecimal>()
            for (payment in payments) {
                if (payment.paymentPerformer.paymentSystem?.paymentType != PaymentType.CASH) {
                    result[payment] = BigDecimal.ZERO
                    continue
                }

                val change = min(payment.value, remaining)
                remaining = MoneyCalculator.subtract(remaining, change)
                result[payment] = change
            }

            return result
        }

        /**
         * Returns the sum of all values produced by [selector] function applied to each element in the collection.
         */
        internal inline fun <T> Iterable<T>.sumByBigDecimal(selector: (T) -> BigDecimal): BigDecimal {
            var sum = BigDecimal.ZERO
            for (element in this) {
                sum += selector(element)
            }
            return sum
        }

        private fun min(a: BigDecimal, b: BigDecimal) = if (a <= b) a else b
    }
}
