package dam.pmdm.romero_munoz_david_pmdm3.ui.stats

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import dam.pmdm.romero_munoz_david_pmdm3.R

class PieChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val oval = RectF()

    // Parte vista, entre 0 y 1
    var fraction = 0f
        set(value) {
            field = value
            invalidate()   // vuelve a dibujar
        }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = minOf(width, height).toFloat()
        val left = (width - size) / 2
        val top = (height - size) / 2
        oval.set(left, top, left + size, top + size)

        // Círculo de fondo: pendientes
        paint.color = ContextCompat.getColor(context, R.color.azul_tarjeta)
        canvas.drawOval(oval, paint)

        // Porción: vistos, empezando arriba
        paint.color = ContextCompat.getColor(context, R.color.verde_neon)
        canvas.drawArc(oval, -90f, 360f * fraction, true, paint)
    }
}