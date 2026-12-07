package com.charles.scamradar.app.ui.components

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView

/**
 * AdMob native ad rendered inside a real [NativeAdView] so the SDK can track
 * impressions and clicks and place the AdChoices icon. Every asset view is
 * registered with the NativeAdView and the unit carries a visible "Ad" label,
 * as the AdMob native ads policy requires.
 */
@Composable
fun NativeAdCard(ad: NativeAd) {
    val colors = AdColors(
        surface = MaterialTheme.colorScheme.surfaceContainer.toArgb(),
        onSurface = MaterialTheme.colorScheme.onSurface.toArgb(),
        onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant.toArgb(),
        primary = MaterialTheme.colorScheme.primary.toArgb(),
        onPrimary = MaterialTheme.colorScheme.onPrimary.toArgb(),
    )
    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        factory = { ctx -> buildAdView(ctx, colors) },
        update = { view -> bind(view, ad) },
    )
}

private data class AdColors(
    val surface: Int,
    val onSurface: Int,
    val onSurfaceVariant: Int,
    val primary: Int,
    val onPrimary: Int,
)

private class AdViews(
    val headline: TextView,
    val body: TextView,
    val icon: ImageView,
    val cta: Button,
    val advertiser: TextView,
)

private fun Context.px(v: Int): Int =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics).toInt()

private fun buildAdView(ctx: Context, c: AdColors): NativeAdView {
    val adView = NativeAdView(ctx)
    adView.background = GradientDrawable().apply {
        setColor(c.surface)
        cornerRadius = ctx.px(16).toFloat()
    }

    val root = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(ctx.px(14), ctx.px(12), ctx.px(14), ctx.px(12))
    }

    val badge = TextView(ctx).apply {
        text = "Ad"
        setTextColor(c.onPrimary)
        setTypeface(typeface, Typeface.BOLD)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
        setPadding(ctx.px(6), ctx.px(1), ctx.px(6), ctx.px(1))
        background = GradientDrawable().apply {
            setColor(c.primary)
            cornerRadius = ctx.px(4).toFloat()
        }
    }
    val advertiser = TextView(ctx).apply {
        setTextColor(c.onSurfaceVariant)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
        setPadding(ctx.px(8), 0, 0, 0)
    }
    root.addView(
        LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(badge)
            addView(advertiser)
        }
    )

    val icon = ImageView(ctx).apply {
        layoutParams = LinearLayout.LayoutParams(ctx.px(44), ctx.px(44)).apply { marginEnd = ctx.px(12) }
        scaleType = ImageView.ScaleType.CENTER_CROP
    }
    val headline = TextView(ctx).apply {
        setTextColor(c.onSurface)
        setTypeface(typeface, Typeface.BOLD)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        maxLines = 2
        ellipsize = TextUtils.TruncateAt.END
    }
    val body = TextView(ctx).apply {
        setTextColor(c.onSurfaceVariant)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
        maxLines = 2
        ellipsize = TextUtils.TruncateAt.END
    }
    root.addView(
        LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, ctx.px(8), 0, ctx.px(8))
            addView(icon)
            addView(
                LinearLayout(ctx).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    addView(headline)
                    addView(body)
                }
            )
        }
    )

    val cta = Button(ctx).apply {
        isAllCaps = false
        setTextColor(c.onPrimary)
        background = GradientDrawable().apply {
            setColor(c.primary)
            cornerRadius = ctx.px(12).toFloat()
        }
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        )
    }
    root.addView(cta)

    adView.addView(root)
    adView.headlineView = headline
    adView.bodyView = body
    adView.iconView = icon
    adView.callToActionView = cta
    adView.advertiserView = advertiser
    adView.tag = AdViews(headline, body, icon, cta, advertiser)
    return adView
}

private fun bind(adView: NativeAdView, ad: NativeAd) {
    val v = adView.tag as AdViews
    v.headline.text = ad.headline.orEmpty()
    v.body.text = ad.body.orEmpty()
    v.body.visibility = if (ad.body.isNullOrBlank()) View.GONE else View.VISIBLE
    val iconDrawable = ad.icon?.drawable
    if (iconDrawable != null) {
        v.icon.setImageDrawable(iconDrawable)
        v.icon.visibility = View.VISIBLE
    } else {
        v.icon.visibility = View.GONE
    }
    val ctaText = ad.callToAction
    if (ctaText.isNullOrBlank()) {
        v.cta.visibility = View.GONE
    } else {
        v.cta.text = ctaText
        v.cta.visibility = View.VISIBLE
    }
    val advertiser = ad.advertiser
    v.advertiser.text = advertiser.orEmpty()
    v.advertiser.visibility = if (advertiser.isNullOrBlank()) View.GONE else View.VISIBLE
    adView.setNativeAd(ad)
}
