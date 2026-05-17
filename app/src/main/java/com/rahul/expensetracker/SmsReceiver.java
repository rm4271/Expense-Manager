package com.rahul.expensetracker;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.SmsMessage;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SmsReceiver extends BroadcastReceiver {

    // Matches amount: Rs. 97, INR 500, ₹ 200, etc.
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("(?i)(?:rs\\.?|inr|₹)\\s*(\\d+(?:\\.\\d+)?)");

    // Tries to find the merchant: grabs everything between "to " and " (UPI Ref:"
    private static final Pattern MERCHANT_PATTERN = Pattern.compile("(?i)(?:to|from)\\s+(.*?)(?:\\s*\\(UPI Ref:|\\.)");

    @Override
    public void onReceive(Context context, Intent intent) {
        if ("android.provider.Telephony.SMS_RECEIVED".equals(intent.getAction())) {
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                Object[] pdus = (Object[]) bundle.get("pdus");
                if (pdus != null) {
                    for (Object pdu : pdus) {
                        SmsMessage message = SmsMessage.createFromPdu((byte[]) pdu);
                        String smsBody = message.getMessageBody();
                        String sender = message.getOriginatingAddress();

                        int type = getTransactionType(smsBody);
                        if (type > 0) {
                            processExpenseSms(context, smsBody, sender, type == 2, message.getTimestampMillis());
                        }
                    }
                }
            }
        }
    }

    public static int getTransactionType(String message) {
        String lowerMsg = message.toLowerCase();
        if (lowerMsg.contains("debited") ||
                lowerMsg.contains("deducted") ||
                lowerMsg.contains("paid") ||
                lowerMsg.contains("spent") ||
                lowerMsg.contains("sent")) {
            return 1; // Expense
        } else if (lowerMsg.contains("credited") ||
                lowerMsg.contains("received") ||
                lowerMsg.contains("added")) {
            return 2; // Income
        }
        return 0; // Not a transaction
    }

    public static void processExpenseSms(Context context, String message, String sender, boolean isIncome, long date) {
        Matcher amountMatcher = AMOUNT_PATTERN.matcher(message);

        if (amountMatcher.find()) {
            try {
                double amount = Double.parseDouble(amountMatcher.group(1));

                // Default to sender ID (e.g., BG-SLCEIT-S)
                String title = sender;

                // But try to find the exact merchant name if possible!
                Matcher merchantMatcher = MERCHANT_PATTERN.matcher(message);
                if (merchantMatcher.find()) {
                    title = merchantMatcher.group(1).trim(); // E.g., "Indian Railways UTS"
                }

                String category = isIncome ? "Income" : "Auto-Read SMS";

                Expense newExpense = new Expense(title, amount, date, category, isIncome);

                AppDatabase.databaseWriteExecutor.execute(() -> {
                    AppDatabase.getDatabase(context).expenseDao().insert(newExpense);
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
