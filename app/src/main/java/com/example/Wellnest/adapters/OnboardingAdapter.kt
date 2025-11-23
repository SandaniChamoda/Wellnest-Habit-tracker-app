package com.example.Wellnest.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.Wellnest.OnboardingActivity
import com.example.Wellnest.R
import com.google.android.material.button.MaterialButton
import android.widget.TextView

class OnboardingAdapter(
    private val activity: OnboardingActivity,
    private val viewPager: ViewPager2
) : RecyclerView.Adapter<OnboardingAdapter.OnboardingViewHolder>() {

    private val layouts = listOf(
        R.layout.onboarding_page1,
        R.layout.onboarding_page2,
        R.layout.onboarding_page3
    )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OnboardingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(layouts[viewType], parent, false)
        return OnboardingViewHolder(view)
    }

    override fun onBindViewHolder(holder: OnboardingViewHolder, position: Int) {
        holder.bind(position)
    }

    override fun getItemCount(): Int = layouts.size

    override fun getItemViewType(position: Int): Int = position

    inner class OnboardingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(position: Int) {
            val btnNext = itemView.findViewById<MaterialButton>(R.id.btn_next)
            val btnGetStarted = itemView.findViewById<MaterialButton>(R.id.btn_get_started)
            val btnSkip = itemView.findViewById<TextView>(R.id.btn_skip)

            btnNext?.setOnClickListener {
                // Navigate to next page
                if (position < layouts.size - 1) {
                    viewPager.currentItem = position + 1
                }
            }

            btnGetStarted?.setOnClickListener {
                activity.navigateToSignIn()
            }

            btnSkip?.setOnClickListener {
                activity.navigateToSignIn()
            }
        }
    }
}
