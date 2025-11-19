package com.dsul.app_vico_test

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.text.Layout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.dsul.app_vico_test.databinding.ActivityMainBinding
import com.patrykandpatrick.vico.core.cartesian.CartesianMeasuringContext
import com.patrykandpatrick.vico.core.cartesian.axis.Axis
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import com.patrykandpatrick.vico.core.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.core.cartesian.marker.CartesianMarker
import com.patrykandpatrick.vico.core.cartesian.marker.DefaultCartesianMarker
import com.patrykandpatrick.vico.core.common.Fill
import com.patrykandpatrick.vico.core.common.Insets
import com.patrykandpatrick.vico.core.common.LayeredComponent
import com.patrykandpatrick.vico.core.common.component.LineComponent
import com.patrykandpatrick.vico.core.common.component.ShapeComponent
import com.patrykandpatrick.vico.core.common.component.TextComponent
import com.patrykandpatrick.vico.core.common.copyColor
import com.patrykandpatrick.vico.core.common.shader.ShaderProvider
import com.patrykandpatrick.vico.core.common.shape.CorneredShape
import com.patrykandpatrick.vico.core.common.shape.DashedShape
import com.patrykandpatrick.vico.core.common.shape.MarkerCorneredShape
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import kotlin.collections.get

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val modelProducer = CartesianChartModelProducer()

    //    private val x = (2010..2023).toList()
//    private val y = listOf<Number>(0.28, 1.4, 3.1, 5.8, 15, 22, 29, 39, 49, 56, 75, 86, 89, 93)
//    private val RangeProvider = CartesianLayerRangeProvider.fixed(maxY = 100.0)
    private val YDecimalFormat = DecimalFormat("#.##'%'")
    private val StartAxisValueFormatter = CartesianValueFormatter.decimal(YDecimalFormat)
    private val MarkerValueFormatter = DefaultCartesianMarker.ValueFormatter.default(YDecimalFormat)

    //
//    private val XDecimalFormat = DecimalFormat("#.##'W'")

    private val dateFormat = SimpleDateFormat("HH:mm:ss")
    private val xAxisString = mutableListOf<String>()
    private val BottomAxisValueFormatter =
        object : CartesianValueFormatter {

            override fun format(
                context: CartesianMeasuringContext,
                value: Double,
                verticalAxisPosition: Axis.Position.Vertical?,
            ): CharSequence {

                return xAxisString.getOrNull(value.toInt()) ?: value.toString()

            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
//        setContentView(R.layout.activity_main)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }





        binding.chartView.apply {
            val lineColor = 0xff7fcabc.toInt()
            val lineProvider =
                LineCartesianLayer.LineProvider.series(
                    LineCartesianLayer.Line(
                        fill = LineCartesianLayer.LineFill.single(Fill(lineColor)),
                        areaFill =
                            LineCartesianLayer.AreaFill.single(
                                Fill(
                                    ShaderProvider.verticalGradient(
                                        ColorUtils.setAlphaComponent(lineColor, 50),
                                        Color.TRANSPARENT,
                                    )
                                )
                            ),
                    )
                )
            chart = chart!!.copy(
                (chart!!.layers[0] as LineCartesianLayer).copy(
                    lineProvider = lineProvider,
//                    rangeProvider = RangeProvider,
                ),
                startAxis =
                    (chart!!.startAxis as VerticalAxis).copy(valueFormatter = StartAxisValueFormatter),
                marker = getMarker(MarkerValueFormatter),

                bottomAxis = (chart!!.bottomAxis as HorizontalAxis).copy(valueFormatter = BottomAxisValueFormatter),
            )


            this.modelProducer = this@MainActivity.modelProducer

        }


        lifecycleScope.launch(Dispatchers.IO) {

            delay(500)


            val xAxis = mutableListOf<Number>()
            val yAxis = mutableListOf<Number>()
            xAxisString.clear()

            val timestamp = System.currentTimeMillis()
            for (i in 0..100) {
                xAxisString.add(dateFormat.format(timestamp - i * 1000))
                xAxis.add(i)
                yAxis.add(i * 2)
            }


            withContext(Dispatchers.Main) {
                modelProducer.runTransaction {
                    lineSeries {
                        series(
                            xAxis,
                            yAxis
                        )
                    }
                }
            }


        }


    }

    internal fun getMarker(
        valueFormatter: DefaultCartesianMarker.ValueFormatter =
            DefaultCartesianMarker.ValueFormatter.default(),
        showIndicator: Boolean = true,
    ): CartesianMarker {
        val labelBackgroundShape = MarkerCorneredShape(CorneredShape.Corner.Rounded)
        val labelBackground =
            ShapeComponent(
                fill = Fill(Color.parseColor("#00000000")),
                shape = labelBackgroundShape,
                strokeThicknessDp = 1f,
                strokeFill = Fill(Color.parseColor("#6cb2aa")),
            )
        val label =
            TextComponent(
                color = Color.parseColor("#6cb2aa"),
                textAlignment = Layout.Alignment.ALIGN_CENTER,
                padding = Insets(horizontalDp = 8f, verticalDp = 4f),
                background = labelBackground,
                minWidth = TextComponent.MinWidth.fixed(valueDp = 40f),
            )
        val indicatorFrontComponent =
            ShapeComponent(
                Fill(Color.parseColor("#ff7fcabc")),
                CorneredShape.Pill
            )

        val guideline =
            LineComponent(
                fill = Fill(Color.parseColor("#416b66")),
                thicknessDp = 1f,
                shape = DashedShape(),
            )
        return DefaultCartesianMarker(
            label = label,
            valueFormatter = valueFormatter,
            indicator =
                if (showIndicator) {
                    { color ->
                        LayeredComponent(
                            back = ShapeComponent(
                                Fill(color.copyColor(alpha = 0.15f)),
                                CorneredShape.Pill
                            ),
                            front =
                                LayeredComponent(
                                    back = ShapeComponent(Fill(color), CorneredShape.Pill),
                                    front = indicatorFrontComponent,
                                    padding = Insets(allDp = 5f),
                                ),
                            padding = Insets(allDp = 10f),
                        )
                    }
                } else {
                    null
                },
            indicatorSizeDp = 36f,
            guideline = guideline,
        )
    }
}