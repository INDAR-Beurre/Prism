package app.prism.ui.variant

/** Maps blind slot letters A..F to the six Round-2 candidate variations (A=r2_1 .. F=r2_6); W=reference shell. */
object VariantSlots {
    val entries: MutableMap<String, VariantEntry> = mutableMapOf(
        "A" to app.prism.ui.variants.r2_1.VariantR21,
        "B" to app.prism.ui.variants.r2_2.VariantR22,
        "C" to app.prism.ui.variants.r2_3.VariantR23,
        "D" to app.prism.ui.variants.r2_4.VariantR24,
        "E" to app.prism.ui.variants.r2_5.VariantR25,
        "F" to app.prism.ui.variants.r2_6.VariantR26,
        "W" to app.prism.ui.production.ProductionShellV2,
    )
}
