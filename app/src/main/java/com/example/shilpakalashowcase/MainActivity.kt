package com.example.shilpakalashowcase

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.shilpakalashowcase.ui.about.AboutFragment
import com.example.shilpakalashowcase.ui.explore.ExploreFragment
import com.example.shilpakalashowcase.ui.favorites.FavoritesFragment
import com.example.shilpakalashowcase.ui.heritage.HeritageFragment
import com.example.shilpakalashowcase.ui.home.HomeFragment
import com.example.shilpakalashowcase.ui.map.HeritageMapFragment
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {
    private lateinit var rootView: View
    private lateinit var fragmentContainer: FrameLayout
    private lateinit var bottomNavigation: LinearLayout
    private lateinit var navHomeButton: MaterialButton
    private lateinit var navHeritageButton: MaterialButton
    private lateinit var navExploreButton: MaterialButton
    private lateinit var navMapButton: MaterialButton
    private lateinit var navFavoritesButton: MaterialButton
    private lateinit var navAboutButton: MaterialButton
    private var currentTag = TAG_HOME

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        bindViews()
        applyInsets()
        setupBottomNavigation()

        if (savedInstanceState == null) {
            showFragment(HomeFragment(), TAG_HOME)
        }
    }

    private fun bindViews() {
        rootView = findViewById(R.id.main)
        fragmentContainer = findViewById(R.id.fragmentContainer)
        bottomNavigation = findViewById(R.id.bottomNavigation)
        navHomeButton = findViewById(R.id.navHomeButton)
        navHeritageButton = findViewById(R.id.navHeritageButton)
        navExploreButton = findViewById(R.id.navExploreButton)
        navMapButton = findViewById(R.id.navMapButton)
        navFavoritesButton = findViewById(R.id.navFavoritesButton)
        navAboutButton = findViewById(R.id.navAboutButton)
    }

    private fun applyInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            fragmentContainer.setPadding(0, bars.top, 0, 0)
            bottomNavigation.setPadding(0, 0, 0, bars.bottom)
            insets
        }
    }

    private fun setupBottomNavigation() {
        navHomeButton.setOnClickListener { showFragment(HomeFragment(), TAG_HOME) }
        navHeritageButton.setOnClickListener { showFragment(HeritageFragment(), TAG_HERITAGE) }
        navExploreButton.setOnClickListener { showFragment(ExploreFragment(), TAG_EXPLORE) }
        navMapButton.setOnClickListener { showFragment(HeritageMapFragment(), TAG_MAP) }
        navFavoritesButton.setOnClickListener { showFragment(FavoritesFragment(), TAG_FAVORITES) }
        navAboutButton.setOnClickListener { showFragment(AboutFragment(), TAG_ABOUT) }
        updateNavigationSelection(TAG_HOME)
    }

    private fun showFragment(fragment: Fragment, tag: String) {
        if (tag == currentTag && supportFragmentManager.findFragmentByTag(tag) != null) return
        currentTag = tag
        updateNavigationSelection(tag)
        supportFragmentManager
            .beginTransaction()
            .setReorderingAllowed(true)
            .setCustomAnimations(R.anim.fade_in, R.anim.fade_in)
            .replace(R.id.fragmentContainer, fragment, tag)
            .commit()
    }

    private fun updateNavigationSelection(tag: String) {
        val active = ContextCompat.getColor(this, R.color.bronze_gold)
        val inactive = ContextCompat.getColor(this, R.color.warm_grey)
        val items = listOf(
            TAG_HOME to navHomeButton,
            TAG_HERITAGE to navHeritageButton,
            TAG_EXPLORE to navExploreButton,
            TAG_MAP to navMapButton,
            TAG_FAVORITES to navFavoritesButton,
            TAG_ABOUT to navAboutButton
        )
        items.forEach { (itemTag, button) ->
            val color = if (itemTag == tag) active else inactive
            button.setTextColor(color)
            button.iconTint = ColorStateList.valueOf(color)
            button.alpha = if (itemTag == tag) 1f else 0.78f
        }
    }

    companion object {
        private const val TAG_HOME = "home"
        private const val TAG_HERITAGE = "heritage"
        private const val TAG_EXPLORE = "explore"
        private const val TAG_MAP = "map"
        private const val TAG_FAVORITES = "favorites"
        private const val TAG_ABOUT = "about"
    }
}
