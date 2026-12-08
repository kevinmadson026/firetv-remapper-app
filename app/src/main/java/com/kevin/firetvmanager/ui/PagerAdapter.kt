package com.kevin.firetvmanager.ui

import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class PagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 4

    override fun createFragment(position: Int) = when (position) {
        0 -> ConnectionFragment()
        1 -> PackagesFragment()
        2 -> EditorFragment()
        else -> ControlFragment()
    }
}
