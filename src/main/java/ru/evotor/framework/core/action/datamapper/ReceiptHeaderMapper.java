package ru.evotor.framework.core.action.datamapper;

import android.os.Bundle;

import java.util.Date;

import androidx.annotation.Nullable;
import ru.evotor.framework.Utils;
import ru.evotor.framework.receipt.AppliedLoyaltyData;
import ru.evotor.framework.receipt.Receipt;


public final class ReceiptHeaderMapper {

    private static final String KEY_RECEIPT_UUID = "receiptUuid";
    private static final String KEY_BASE_RECEIPT_UUID = "baseReceiptUuid";
    private static final String KEY_RECEIPT_NUMBER = "receiptNumber";
    private static final String KEY_RECEIPT_TYPE = "receiptType";
    private static final String KEY_RECEIPT_DATE = "receiptDate";
    private static final String KEY_CLIENT_EMAIL = "clientEmail";
    private static final String KEY_CLIENT_PHONE = "clientPhone";
    private static final String KEY_EXTRA = "extra";
    private static final String KEY_SESSION_NUMBER = "sessionNumber";
    private static final String KEY_RECEIPT_FROM_INTERNET = "receiptFromInternet";
    private static final String KEY_REMOTE_SALE = "remoteSale";
    private static final String KEY_PAYMENT_ADDRESS = "paymentAddress";
    private static final String KEY_PAYMENT_PLACE = "paymentPlace";
    private static final String KEY_IS_PAYMENT_INTENT_MODE = "isPaymentIntentMode";
    private static final String KEY_PAYMENT_SESSION_ID = "paymentSessionId";
    private static final String KEY_LOYALTY_APP_DATA = "loyaltyAppData";

    @Nullable
    public static Receipt.Header from(@Nullable Bundle bundle) {
        if (bundle == null) {
            return null;
        }
        String receiptUuid = bundle.getString(KEY_RECEIPT_UUID);
        String baseReceiptUuid = bundle.getString(KEY_BASE_RECEIPT_UUID);
        String receiptNumber = bundle.getString(KEY_RECEIPT_NUMBER);
        String receiptType = bundle.getString(KEY_RECEIPT_TYPE);
        Date date = null;
        if (bundle.containsKey(KEY_RECEIPT_DATE)) {
            date = new Date(bundle.getLong(KEY_RECEIPT_DATE));
        }

        if (receiptUuid == null) {
            return null;
        }

        Long sessionNumber = null;
        if (bundle.containsKey(KEY_SESSION_NUMBER)) {
            sessionNumber = bundle.getLong(KEY_SESSION_NUMBER);
        }

        boolean receiptFromInternet = bundle.getBoolean(KEY_RECEIPT_FROM_INTERNET, false);
        boolean remoteSale = bundle.getBoolean(KEY_REMOTE_SALE, false);
        boolean isPaymentIntentMode = bundle.getBoolean(KEY_IS_PAYMENT_INTENT_MODE, false);

        AppliedLoyaltyData loyaltyAppData = null;
        if (bundle.containsKey(KEY_LOYALTY_APP_DATA)){
            loyaltyAppData = AppliedLoyaltyData.from(bundle.getBundle(KEY_LOYALTY_APP_DATA));
        }

        return new Receipt.Header(
                receiptUuid,
                baseReceiptUuid,
                receiptNumber,
                Utils.safeValueOf(Receipt.Type.class, receiptType, null),
                date,
                bundle.getString(KEY_CLIENT_EMAIL),
                bundle.getString(KEY_CLIENT_PHONE),
                bundle.getString(KEY_EXTRA),
                sessionNumber,
                receiptFromInternet,
                bundle.getString(KEY_PAYMENT_ADDRESS),
                bundle.getString(KEY_PAYMENT_PLACE),
                isPaymentIntentMode,
                bundle.getString(KEY_PAYMENT_SESSION_ID),
                loyaltyAppData,
                remoteSale
        );
    }

    @Nullable
    public static Bundle toBundle(@Nullable Receipt.Header header) {
        if (header == null) {
            return null;
        }
        Bundle bundle = new Bundle();
        bundle.putString(KEY_RECEIPT_UUID, header.getUuid());
        bundle.putString(KEY_BASE_RECEIPT_UUID, header.getBaseReceiptUuid());
        bundle.putString(KEY_RECEIPT_NUMBER, header.getNumber());
        bundle.putString(KEY_RECEIPT_TYPE, header.getType().name());

        Date data = header.getDate();
        if (data == null) {
            bundle.putString(KEY_RECEIPT_DATE, null);
        } else {
            bundle.putLong(KEY_RECEIPT_DATE, data.getTime());
        }
        bundle.putString(KEY_CLIENT_PHONE, header.getClientPhone());
        bundle.putString(KEY_CLIENT_EMAIL, header.getClientEmail());
        bundle.putString(KEY_EXTRA, header.getExtra());

        if (header.getSessionNumber() != null)
            bundle.putLong(KEY_SESSION_NUMBER, header.getSessionNumber());

        bundle.putBoolean(KEY_RECEIPT_FROM_INTERNET, header.getReceiptFromInternet());
        bundle.putBoolean(KEY_REMOTE_SALE, header.getRemoteSale());

        bundle.putString(KEY_PAYMENT_ADDRESS, header.getPaymentAddress());
        bundle.putString(KEY_PAYMENT_PLACE, header.getPaymentPlace());
        if (header.getPaymentSessionId() != null)
            bundle.putString(KEY_PAYMENT_SESSION_ID, header.getPaymentSessionId());
        if (header.getLoyaltyAppData() != null)
            bundle.putBundle(KEY_LOYALTY_APP_DATA, header.getLoyaltyAppData().toBundle());
        return bundle;
    }

    private ReceiptHeaderMapper() {
    }

}
