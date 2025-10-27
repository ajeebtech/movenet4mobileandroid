package com.example.movenetposetracking

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import android.util.AttributeSet
import android.view.View

/**
 * Custom view for drawing pose keypoints and skeleton overlay
 */
class PoseOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var person: Person? = null
    private var imageWidth: Int = 0
    private var imageHeight: Int = 0
    
    private val keypointPaint = Paint().apply {
        color = Color.GREEN
        style = Paint.Style.FILL
        strokeWidth = 8f
    }
    
    private val linePaint = Paint().apply {
        color = Color.YELLOW
        style = Paint.Style.STROKE
        strokeWidth = 6f
        isAntiAlias = true
    }
    
    private val textPaint = Paint().apply {
        color = Color.WHITE
        textSize = 30f
        isAntiAlias = true
    }
    
    private val keypointRadius = 10f
    
    // Scale factors for drawing
    private var scaleX = 1f
    private var scaleY = 1f
    private var offsetX = 0f
    private var offsetY = 0f

    /**
     * Update the pose to draw
     */
    fun updatePose(person: Person?, imageWidth: Int, imageHeight: Int) {
        this.person = person
        this.imageWidth = imageWidth
        this.imageHeight = imageHeight
        
        calculateScaleFactors()
        invalidate() // Trigger redraw
    }
    
    /**
     * Clear the pose overlay
     */
    fun clear() {
        person = null
        invalidate()
    }

    private fun calculateScaleFactors() {
        if (imageWidth == 0 || imageHeight == 0 || width == 0 || height == 0) {
            scaleX = 1f
            scaleY = 1f
            offsetX = 0f
            offsetY = 0f
            return
        }
        
        // Calculate scale to fit image in view while maintaining aspect ratio
        val imageAspectRatio = imageWidth.toFloat() / imageHeight.toFloat()
        val viewAspectRatio = width.toFloat() / height.toFloat()
        
        if (imageAspectRatio > viewAspectRatio) {
            // Image is wider than view
            scaleX = width.toFloat() / imageWidth.toFloat()
            scaleY = scaleX
            offsetX = 0f
            offsetY = (height - imageHeight * scaleY) / 2f
        } else {
            // Image is taller than view
            scaleY = height.toFloat() / imageHeight.toFloat()
            scaleX = scaleY
            offsetX = (width - imageWidth * scaleX) / 2f
            offsetY = 0f
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        person?.let { detectedPerson ->
            // Draw skeleton lines first
            drawSkeleton(canvas, detectedPerson)
            
            // Draw keypoints on top
            drawKeypoints(canvas, detectedPerson)
        }
    }

    private fun drawKeypoints(canvas: Canvas, person: Person) {
        person.keyPoints.forEach { keypoint ->
            val scaledPoint = scalePoint(keypoint.position)
            
            // Draw keypoint circle
            canvas.drawCircle(
                scaledPoint.x,
                scaledPoint.y,
                keypointRadius,
                keypointPaint
            )
            
            // Optionally draw confidence score
            if (keypoint.score > 0.5f) {
                canvas.drawText(
                    String.format("%.2f", keypoint.score),
                    scaledPoint.x + 15,
                    scaledPoint.y - 15,
                    textPaint
                )
            }
        }
    }

    private fun drawSkeleton(canvas: Canvas, person: Person) {
        // Create a map of body parts to keypoints for easy lookup
        val keypointMap = person.keyPoints.associateBy { it.bodyPart }
        
        // Draw connections
        BodyPartConnections.connections.forEach { (bodyPart1, bodyPart2) ->
            val keypoint1 = keypointMap[bodyPart1]
            val keypoint2 = keypointMap[bodyPart2]
            
            // Only draw line if both keypoints exist and have good confidence
            if (keypoint1 != null && keypoint2 != null &&
                keypoint1.score > 0.3f && keypoint2.score > 0.3f) {
                
                val point1 = scalePoint(keypoint1.position)
                val point2 = scalePoint(keypoint2.position)
                
                canvas.drawLine(
                    point1.x,
                    point1.y,
                    point2.x,
                    point2.y,
                    linePaint
                )
            }
        }
    }

    private fun scalePoint(point: PointF): PointF {
        return PointF(
            point.x * scaleX + offsetX,
            point.y * scaleY + offsetY
        )
    }
}

