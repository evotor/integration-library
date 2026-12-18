package ru.evotor.framework.core.action.command.print_receipt_command

import android.content.Context
import android.os.Bundle
import ru.evotor.framework.core.IntegrationManagerCallback
import ru.evotor.framework.core.action.event.receipt.changes.receipt.SetExtra
import ru.evotor.framework.receipt.Payment
import ru.evotor.framework.receipt.Position
import ru.evotor.framework.receipt.PrintGroup
import ru.evotor.framework.receipt.Receipt
import java.math.BigDecimal
import java.util.*

/**
 * Команда печати чека возврата покупки.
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
class PrintBuybackReceiptCommand(
    printReceipts: List<Receipt.PrintReceipt>,
    extra: SetExtra?,
    clientPhone: String?,
    clientEmail: String?,
    receiptDiscount: BigDecimal?,
    paymentAddress: String? = null,
    paymentPlace: String? = null,
    userUuid: String? = null,
    receiptFromInternet: Boolean? = null,
    remoteSale: Boolean? = null
) : PrintReceiptCommand(
        printReceipts = printReceipts,
        extra = extra,
        clientPhone = clientPhone,
        clientEmail = clientEmail,
        receiptDiscount = receiptDiscount,
        paymentAddress = paymentAddress,
        paymentPlace = paymentPlace,
        userUuid = userUuid,
        receiptFromInternet = receiptFromInternet,
        remoteSale = remoteSale
    ) {
    /**
     * @param positions Список позиций
     * @param payments Список оплат
     * @param clientPhone Телефон клиента
     * @param clientEmail Эл.почта клиента
     * @param paymentAddress Адрес места расчёта
     * @param paymentPlace Место расчёта
     * @param userUuid Идентификатор сотрудника в формате `uuid4`, от лица которого будет произведена операция
     * @param receiptFromInternet Признак расчета в сети «Интернет»
     * @param remoteSale Признак дистанционной продажи товаров
     */
    constructor(
        positions: List<Position>,
        payments: List<Payment>,
        clientPhone: String?,
        clientEmail: String?,
        paymentAddress: String? = null,
        paymentPlace: String? = null,
        userUuid: String? = null,
        receiptFromInternet: Boolean? = null,
        remoteSale: Boolean? = null
    ) : this(
        ArrayList<Receipt.PrintReceipt>().apply {
            add(
                Receipt.PrintReceipt(
                    PrintGroup(
                        UUID.randomUUID().toString(),
                        PrintGroup.Type.CASH_RECEIPT,
                        null,
                        null,
                        null,
                        null,
                        clientEmail == null && clientPhone == null
                    ),
                    positions,
                    payments.associate { it to it.value },
                    calculateChanges(
                        positions.sumByBigDecimal { it.totalWithSubPositionsAndWithoutDocumentDiscount },
                        payments
                    ),
                    hashMapOf()
                )
            )
        },
        null,
        clientPhone,
        clientEmail,
        BigDecimal.ZERO,
        paymentAddress,
        paymentPlace,
        userUuid,
        receiptFromInternet,
        remoteSale
    )

    fun process(context: Context, callback: IntegrationManagerCallback) {
        process(context, callback, NAME)
    }

    companion object {
        const val NAME = "evo.v2.receipt.buyback.printReceipt"

        fun create(bundle: Bundle?): PrintBuybackReceiptCommand? {
            if (bundle == null) {
                return null
            }
            return PrintBuybackReceiptCommand(
                printReceipts = getPrintReceipts(bundle),
                extra = getSetExtra(bundle),
                clientPhone = getClientPhone(bundle),
                clientEmail = getClientEmail(bundle),
                receiptDiscount = getReceiptDiscount(bundle),
                paymentAddress = getPaymentAddress(bundle),
                paymentPlace = getPaymentPlace(bundle),
                userUuid = getUserUuid(bundle),
                receiptFromInternet = getReceiptFromInternet(bundle),
                remoteSale = getRemoteSale(bundle)
            )
        }
    }
}
