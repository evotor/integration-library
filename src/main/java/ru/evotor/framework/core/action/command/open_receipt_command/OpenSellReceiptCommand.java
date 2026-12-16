package ru.evotor.framework.core.action.command.open_receipt_command;


import android.app.Activity;
import android.content.ComponentName;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import ru.evotor.IBundlable;
import ru.evotor.framework.Utils;
import ru.evotor.framework.core.IntegrationManagerCallback;
import ru.evotor.framework.core.IntegrationManagerImpl;
import ru.evotor.framework.core.action.datamapper.ChangesMapper;
import ru.evotor.framework.core.action.event.receipt.changes.IChange;
import ru.evotor.framework.core.action.event.receipt.changes.position.PositionAdd;
import ru.evotor.framework.core.action.event.receipt.changes.receipt.SetExtra;
import ru.evotor.framework.core.action.event.receipt.changes.receipt.SetInternetRequisites;
import ru.evotor.framework.core.action.event.receipt.changes.receipt.SetPurchaserContactData;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Команда открытия чека продажи.
 */
public class OpenSellReceiptCommand implements IBundlable {

    public static final String NAME = "evo.v2.receipt.sell.openReceipt";
    private static final String KEY_CHANGES = "changes";
    private static final String KEY_RECEIPT_EXTRA = "extra";
    private static final String KEY_RECEIPT_SET_PURCHASER_CONTACT_DATA = "setPurchaserContactData";
    private static final String KEY_RECEIPT_SET_INTERNET_REQUISITES = "setInternetRequisites";
    private static final String KEY_USE_PAYMENT_INTENT_MODE = "usePaymentIntentMode";
    private static final String KEY_REMOTE_SALE = "remoteSale";

    @Nullable
    public static OpenSellReceiptCommand create(@Nullable Bundle bundle) {
        if (bundle == null) {
            return null;
        }
        Parcelable[] changesParcelable = bundle.getParcelableArray(KEY_CHANGES);
        Boolean usePaymentIntentMode = bundle.containsKey(KEY_USE_PAYMENT_INTENT_MODE)
                ? bundle.getBoolean(KEY_USE_PAYMENT_INTENT_MODE)
                : null;
        Boolean remoteSale = bundle.containsKey(KEY_REMOTE_SALE)
                ? bundle.getBoolean(KEY_REMOTE_SALE)
                : null;
        return new OpenSellReceiptCommand(
                Utils.filterByClass(
                        ChangesMapper.INSTANCE.create(changesParcelable),
                        PositionAdd.class
                ),
                SetExtra.from(bundle.getBundle(KEY_RECEIPT_EXTRA)),
                SetPurchaserContactData.from(bundle.getBundle(KEY_RECEIPT_SET_PURCHASER_CONTACT_DATA)),
                SetInternetRequisites.from(bundle.getBundle(KEY_RECEIPT_SET_INTERNET_REQUISITES)),
                usePaymentIntentMode,
                remoteSale
        );
    }

    @NonNull
    private final List<PositionAdd> changes;
    @Nullable
    private final SetExtra extra;
    @Nullable
    private final SetPurchaserContactData setPurchaserContactData;
    @Nullable
    private final SetInternetRequisites setInternetRequisites;
    @Nullable
    private final Boolean usePaymentIntentMode;
    @Nullable
    private final Boolean remoteSale;

    /**
     * Используйте конструктор с setPurchaserContactData и setInternetRequisites
     *
     * @param changes
     * @param extra
     */
    @Deprecated
    public OpenSellReceiptCommand(
            @Nullable List<PositionAdd> changes,
            @Nullable SetExtra extra
    ) {
        this(changes, extra, null);
    }

    public OpenSellReceiptCommand(
            @Nullable List<PositionAdd> changes,
            @Nullable SetExtra extra,
            @Nullable SetPurchaserContactData setPurchaserContactData
    ) {
        this(changes, extra, setPurchaserContactData, null);
    }

    public OpenSellReceiptCommand(
            @Nullable List<PositionAdd> changes,
            @Nullable SetExtra extra,
            @Nullable SetPurchaserContactData setPurchaserContactData,
            @Nullable SetInternetRequisites setInternetRequisites
    ) {
        this(changes, extra, setPurchaserContactData, setInternetRequisites, null);
    }

    public OpenSellReceiptCommand(
            @Nullable List<PositionAdd> changes,
            @Nullable SetExtra extra,
            @Nullable SetPurchaserContactData setPurchaserContactData,
            @Nullable SetInternetRequisites setInternetRequisites,
            @Nullable Boolean usePaymentIntentMode
    ) {
        this(changes, extra, setPurchaserContactData, setInternetRequisites, usePaymentIntentMode, (Boolean) null);
    }

    /**
     * Конструктор с признаком дистанционной продажи товаров.
     *
     * @param remoteSale признак дистанционной продажи товаров; {@code null} — не передан
     */
    public OpenSellReceiptCommand(
            @Nullable List<PositionAdd> changes,
            @Nullable SetExtra extra,
            @Nullable SetPurchaserContactData setPurchaserContactData,
            @Nullable SetInternetRequisites setInternetRequisites,
            @Nullable Boolean usePaymentIntentMode,
            @Nullable Boolean remoteSale
    ) {
        this.changes = new ArrayList<>();
        if (changes != null) {
            this.changes.addAll(changes);
        }
        this.extra = extra;
        this.setPurchaserContactData = setPurchaserContactData;
        this.setInternetRequisites = setInternetRequisites;
        this.usePaymentIntentMode = usePaymentIntentMode;
        this.remoteSale = remoteSale;
    }

    public void process(@NonNull final Activity activity, IntegrationManagerCallback callback) {
        Objects.requireNonNull(activity);

        List<ComponentName> componentNameList = IntegrationManagerImpl.convertImplicitIntentToExplicitIntent(NAME, activity.getApplicationContext());
        if (componentNameList == null || componentNameList.isEmpty()) {
            return;
        }
        new IntegrationManagerImpl(activity.getApplicationContext())
                .call(OpenSellReceiptCommand.NAME,

                        componentNameList.get(0),
                        this,
                        activity,
                        callback,
                        new Handler(Looper.getMainLooper())
                );
    }

    @Override
    @NonNull
    public Bundle toBundle() {
        Bundle bundle = new Bundle();
        Parcelable[] changesParcelable = new Parcelable[changes.size()];
        for (int i = 0; i < changesParcelable.length; i++) {
            IChange change = changes.get(i);
            changesParcelable[i] = ChangesMapper.INSTANCE.toBundle(change);
        }
        bundle.putParcelableArray(KEY_CHANGES, changesParcelable);
        bundle.putBundle(KEY_RECEIPT_EXTRA, extra == null ? null : extra.toBundle());
        bundle.putBundle(
                KEY_RECEIPT_SET_PURCHASER_CONTACT_DATA,
                setPurchaserContactData == null ? null : setPurchaserContactData.toBundle()
        );
        bundle.putBundle(
                KEY_RECEIPT_SET_INTERNET_REQUISITES,
                setInternetRequisites == null ? null : setInternetRequisites.toBundle()
        );
        if (usePaymentIntentMode != null) {
            bundle.putBoolean(KEY_USE_PAYMENT_INTENT_MODE, usePaymentIntentMode);
        }
        if (remoteSale != null) {
            bundle.putBoolean(KEY_REMOTE_SALE, remoteSale);
        }
        return bundle;
    }

    @NonNull
    public List<PositionAdd> getChanges() {
        return changes;
    }

    @Nullable
    public SetExtra getExtra() {
        return extra;
    }

    @Nullable
    public SetPurchaserContactData getSetPurchaserContactData() {
        return setPurchaserContactData;
    }

    @Nullable
    public SetInternetRequisites getSetInternetRequisites() {
        return setInternetRequisites;
    }

    @Nullable
    public Boolean getUsePaymentIntentMode() {
        return usePaymentIntentMode;
    }

    /**
     * Признак дистанционной продажи товаров; {@code null} — значение не передано.
     */
    @Nullable
    public Boolean getRemoteSale() {
        return remoteSale;
    }
}
