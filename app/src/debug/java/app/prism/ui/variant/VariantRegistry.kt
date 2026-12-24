package app.prism.ui.variant

/** Maps blind slot letters A..F to the six candidate variations (A=v1 .. F=v6). */
object VariantSlots {
    val entries: MutableMap<String, VariantEntry> = mutableMapOf(
        "A" to app.prism.ui.variants.v1.VariantV1,
        "B" to app.prism.ui.variants.v2.VariantV2,
        "C" to app.prism.ui.variants.v3.VariantV3,
        "D" to app.prism.ui.variants.v4.VariantV4,
        "E" to app.prism.ui.variants.v5.VariantV5,
        "F" to app.prism.ui.variants.v6.VariantV6,
        "W" to app.prism.ui.production.ProductionShell,
    )
}
