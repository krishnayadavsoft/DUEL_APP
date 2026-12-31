package com.krishna.duelapp

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter

class AdminReceiver : DeviceAdminReceiver() {
    override fun onProfileProvisioningComplete(context: Context, intent: Intent) {
        super.onProfileProvisioningComplete(context, intent)
        val policy = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val admin = ComponentName(context, AdminReceiver::class.java)
        try {
            policy.setProfileName(admin, "DUEL Work")
            val filter = IntentFilter(Intent.ACTION_SEND).apply {
                addCategory(Intent.CATEGORY_DEFAULT)
                addDataType("text/plain")
            }
            // Allows a matching activity in the managed profile to receive a share
            // intent sent by the personal profile.
            policy.addCrossProfileIntentFilter(
                admin,
                filter,
                DevicePolicyManager.FLAG_MANAGED_CAN_ACCESS_PARENT
            )
        } catch (_: SecurityException) {
            // The system may restrict cross-profile sharing on some OEM builds.
        }
    }
}
