package com.fintech.smartspend.service.alert;

import com.fintech.smartspend.model.AlertConfig;
import com.fintech.smartspend.model.AlertLog;

/**
 * Polymorphic notification channel contract for dispatching budget limit alerts.
 */
public interface BudgetAlertNotifier {
    String channelName();
    AlertLog sendAlert(BudgetAlertEvent event, AlertConfig config);
}
