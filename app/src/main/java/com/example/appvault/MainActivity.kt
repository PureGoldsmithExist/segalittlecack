package com.example.appvault

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.appvault.applist.AppListActivity
import com.example.appvault.databinding.ActivityMainBinding
import com.example.appvault.virtual.CloneManager

/**
 * Home screen for the virtualization-based cloner.
 *
 * No work profile / container creation here: the BlackBox engine is already
 * bootstrapped in [AppVaultApp], so the user can clone apps straight away and
 * make as many copies of each as they like.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.openAppsButton.setOnClickListener {
            startActivity(Intent(this, AppListActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        val slots = runCatching { CloneManager.listCloneSlots().size }.getOrDefault(0)
        binding.statusText.text = getString(R.string.status_clone_slots, slots)
    }
}
