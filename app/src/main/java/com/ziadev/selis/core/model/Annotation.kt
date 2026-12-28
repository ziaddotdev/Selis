package com.ziadev.selis.core.model

import kotlinx.serialization.Serializable

@Serializable
sealed class Annotation {
    abstract val id: String
    abstract val x: Float // 0..1 relative to page width
    abstract val y: Float // 0..1 relative to page height
}

@Serializable
data class TextAnnotation(
    override val id: String,
    override val x: Float,
    override val y: Float,
    val text: String,
    val sizeSp: Float = 18f,
    val colorRole: String = "onSurface" // "primary" | "error" | "onSurface"
) : Annotation()

@Serializable
data class DrawAnnotation(
    override val id: String,
    override val x: Float,
    override val y: Float,
    val points: List<Float>, // x,y pairs normalized 0..1
    val strokeWidth: Float = 4f,
    val colorRole: String = "primary"
) : Annotation()

@Serializable
data class SignatureAnnotation(
    override val id: String,
    override val x: Float,
    override val y: Float,
    val width: Float = 0.3f, // fraction of page width
    val path: String
) : Annotation()

@Serializable
data class PageMetadata(
    val exifOrientation: Int = 1,
    val quad: List<Float>? = null, // 8 floats: x0,y0..x3,y3 normalized
    val shadowIntensity: String = "MEDIUM",
    val contrastLevel: Float = 1.0f,
    val annotations: List<Annotation> = emptyList(),
    val suggestedFingerRects: List<Float>? = null // left,top,right,bottom quads
)

@Serializable
data class EraseStroke(
    val points: List<Float>, // x,y pairs normalized 0..1
    val radiusPx: Float,     // 12, 28, or 48
    val isHeal: Boolean = false
)
