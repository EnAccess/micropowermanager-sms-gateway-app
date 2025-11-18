package com.gateway.android.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.telephony.TelephonyManager
import android.text.Html
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.gateway.android.BuildConfig
import com.gateway.android.R
import com.gateway.android.databinding.ActivityDashboardBinding
import com.gateway.android.utils.SharedPreferencesWrapper
import com.gateway.android.utils.Util


class DashboardActivity : AppCompatActivity(), SharedPreferencesWrapper.Listener {

    private lateinit var binding: ActivityDashboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        SharedPreferencesWrapper.getInstance().setListener(this)

        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.SEND_SMS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.SEND_SMS,
                    Manifest.permission.RECEIVE_SMS,
                    Manifest.permission.READ_SMS,
                    Manifest.permission.READ_PHONE_STATE
                ),
                REQUEST_CODE_SMS_PERMISSION
            )
        }

        binding.tvAppInfo.text =
            getString(R.string.app_information, BuildConfig.VERSION_NAME)
        invalidateDynamicViews()

        binding.tvContactDetail.text = Html.fromHtml(getString(R.string.contact_detail))


        binding.tvContactDetail.setOnClickListener {
            Util.openDiscordCommunity(this)
        }

        binding.copyTokenButton.setOnClickListener {
            Util.copyDeviceToken(this)
        }
        binding.copyCountersButton.setOnClickListener {
            Util.copyCounters(this)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        val inflater = menuInflater
        inflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem) =
        when (item.itemId) {
            R.id.settings -> {
                showEmailBottomSheet()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }

    private fun showEmailBottomSheet() {
        EditTextBottomSheetFragment.newInstance().apply {
            show(supportFragmentManager, BOTTOM_SHEET_FRAGMENT_TAG)
        }
    }

    override fun onSharedPreferencesValueChange() {
        invalidateDynamicViews()
    }

    private fun invalidateDynamicViews() {
        runOnUiThread {
            binding.ivNetworkState.setImageDrawable(
                if (SharedPreferencesWrapper.getInstance().networkState == 1) ContextCompat.getDrawable(
                    this,
                    R.drawable.network_active
                ) else ContextCompat.getDrawable(
                    this,
                    R.drawable.network_inactive
                )
            )

            binding.ivSimState.setImageDrawable(
                if (SharedPreferencesWrapper.getInstance().simState == TelephonyManager.SIM_STATE_READY) ContextCompat.getDrawable(
                    this,
                    R.drawable.sim_active
                ) else ContextCompat.getDrawable(this, R.drawable.sim_inactive)
            )

            val sharedPreferences = SharedPreferencesWrapper.getInstance()
            binding.tvSentMessageCount.text =
                sharedPreferences.sentMessageCount.toString()
            binding.tvFailedMessageCount.text =
                sharedPreferences.failedMessageCount.toString()
            binding.tvReceivedMessageCount.text =
                sharedPreferences.receivedMessageCount.toString()
            binding.tvReceivedNotificationCount.text =
                sharedPreferences.receivedNotificationCount.toString()
        }
    }

    companion object {
        private const val REQUEST_CODE_SMS_PERMISSION = 1234
        private const val BOTTOM_SHEET_FRAGMENT_TAG = "BOTTOM_SHEET_FRAGMENT_TAG"
    }
}
