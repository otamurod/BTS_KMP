package uz.otamurod.bts.core.ui.map

internal object OrderMapStyle {
    const val BASE = """[
        {"elements":["geometry"],"stylers":{"saturation":-0.95,"lightness":0.12}},
        {"elements":["label.icon"],"stylers":{"saturation":-0.75}},
        {"tags":{"all":["road"]},"elements":["geometry.fill"],"stylers":{"color":"#FFFFFF"}}
    ]"""
    const val STROKE_WIDTH = 5f
    const val OUTLINE_WIDTH = 1f
    const val EDGE_MARGIN = 0.12f
    const val FIT_MARGIN = 0.16f
}
