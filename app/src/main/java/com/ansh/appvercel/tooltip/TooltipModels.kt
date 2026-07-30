package com.ansh.appvercel.tooltip

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.json.JSONObject

data class TooltipStep(
    val id: String,
    val order: Int,
    val target: String,
    val titleText: String,
    val subtitleText: String,
    val ctaText: String,
    val clickAction: String,
    val enableBackdrop: Boolean,
    val styling: TooltipStyling
)

data class TooltipStyling(
    val backdropColor: Color,
    val backdropOpacity: Int,
    val tooltipColor: Color,
    val cornerRadius: Dp,
    val highlightPadding: Dp,
    val highlightRadius: Dp,
    val contentPadding: Dp,
    val width: Dp?,
    val arrowColor: Color,
    val arrowWidth: Dp,
    val arrowHeight: Dp,
    val titleColor: Color,
    val titleFontSize: Int,
    val titleTextAlign: TextAlign,
    val subtitleColor: Color,
    val subtitleFontSize: Int,
    val subtitleTextAlign: TextAlign,
    val ctaBackgroundColor: Color,
    val ctaBorderColor: Color,
    val ctaBorderWidth: Dp,
    val ctaTextColor: Color,
    val ctaFontSize: Int,
    val ctaCornerRadius: Dp,
    val ctaWidth: Dp,
    val ctaHeight: Dp,
    val ctaFullWidth: Boolean
)

fun colorOf(hex: String): Color = Color(android.graphics.Color.parseColor(hex))

fun textAlignOf(value: String): TextAlign = when (value.lowercase()) {
    "center" -> TextAlign.Center
    "right" -> TextAlign.Right
    else -> TextAlign.Left
}

fun parseTooltipSteps(json: String): List<TooltipStep> {
    val tooltipsJson = JSONObject(json).getJSONObject("details").getJSONArray("tooltips")
    val steps = (0 until tooltipsJson.length()).map { i ->
        val t = tooltipsJson.getJSONObject(i)
        val styling = t.getJSONObject("styling")
        val appearance = styling.getJSONObject("appearance")
        val cta = styling.getJSONObject("cta")
        val ctaContainer = cta.getJSONObject("container")
        val ctaText = cta.getJSONObject("text")
        val ctaCornerRadius = cta.getJSONObject("cornerRadius")
        val title = styling.getJSONObject("title")
        val subTitle = styling.getJSONObject("subTitle")
        val colors = appearance.getJSONObject("colors")
        val cornerRadius = appearance.getJSONObject("cornerRadius")
        val highlight = appearance.getJSONObject("highlight")
        val padding = appearance.getJSONObject("padding")
        val arrowStyle = appearance.getJSONObject("arrowStyle")

        TooltipStep(
            id = t.getString("_id"),
            order = t.getInt("order"),
            target = t.getString("target"),
            titleText = t.getString("titleText"),
            subtitleText = t.getString("subtitleText"),
            ctaText = t.getString("ctaText"),
            clickAction = t.getString("clickAction"),
            enableBackdrop = t.optBoolean("enableBackdrop", true),
            styling = TooltipStyling(
                backdropColor = colorOf(colors.getString("backdrop")),
                backdropOpacity = appearance.getInt("backdropOpacity"),
                tooltipColor = colorOf(colors.getString("tooltip")),
                cornerRadius = cornerRadius.getInt("topLeft").dp,
                highlightPadding = highlight.getInt("padding").dp,
                highlightRadius = highlight.getInt("radius").dp,
                contentPadding = padding.getInt("top").dp,
                width = if (appearance.isNull("width")) null else appearance.getInt("width").dp,
                arrowColor = colorOf(colors.getString("arrow")),
                arrowWidth = arrowStyle.getInt("width").dp,
                arrowHeight = arrowStyle.getInt("height").dp,
                titleColor = colorOf(title.getString("color")),
                titleFontSize = title.getInt("fontSize"),
                titleTextAlign = textAlignOf(title.getString("textAlign")),
                subtitleColor = colorOf(subTitle.getString("color")),
                subtitleFontSize = subTitle.getInt("fontSize"),
                subtitleTextAlign = textAlignOf(subTitle.getString("textAlign")),
                ctaBackgroundColor = colorOf(ctaContainer.getString("backgroundColor")),
                ctaBorderColor = colorOf(ctaContainer.getString("borderColor")),
                ctaBorderWidth = ctaContainer.getInt("borderWidth").dp,
                ctaTextColor = colorOf(ctaText.getString("color")),
                ctaFontSize = ctaText.getInt("fontSize"),
                ctaCornerRadius = ctaCornerRadius.getInt("topLeft").dp,
                ctaWidth = ctaContainer.getInt("ctaWidth").dp,
                ctaHeight = ctaContainer.getInt("height").dp,
                ctaFullWidth = ctaContainer.getBoolean("ctaFullWidth")
            )
        )
    }
    return steps.sortedBy { it.order }
}
