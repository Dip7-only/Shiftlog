package com.example.data.export

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.domain.AdvancedAnalyticsReport
import com.example.domain.CurrencyFormatter
import com.example.domain.CurrencyOption
import com.example.domain.DateUtils
import java.io.ByteArrayOutputStream
import java.util.Locale
import kotlin.math.max

/**
 * Generates a real, multi-page branded SHIFTLOG v4.0.0 PDF financial report using Android's
 * native PdfDocument API (API 19+). Styled with Midnight Plum (#17152B), Fresh Mint Green
 * (#5EDB8A), Soft Lavender (#A78BFA), and Cloud White (#F5F3FA).
 */
object ReportPdfGenerator {

    private const val PAGE_WIDTH = 595   // A4 at 72 dpi
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f

    private val COLOR_PLUM = Color.parseColor("#17152B")
    private val COLOR_PLUM_SOFT = Color.parseColor("#252242")
    private val COLOR_MINT = Color.parseColor("#5EDB8A")
    private val COLOR_MINT_DARK = Color.parseColor("#15803D")
    private val COLOR_LAVENDER = Color.parseColor("#A78BFA")
    private val COLOR_LAVENDER_DARK = Color.parseColor("#6D28D9")
    private val COLOR_CLOUD = Color.parseColor("#F5F3FA")
    private val COLOR_BORDER = Color.parseColor("#E3DFF0")
    private val COLOR_INK = Color.parseColor("#17152B")
    private val COLOR_MUTED = Color.parseColor("#64607C")
    private val COLOR_ROSE = Color.parseColor("#E1496B")

    fun generatePdfBytes(
        report: AdvancedAnalyticsReport,
        currency: CurrencyOption,
    ): ByteArray {
        val document = PdfDocument()
        try {
            var pageNumber = 1
            var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            var page = document.startPage(pageInfo)
            var canvas = page.canvas

            val contentWidth = PAGE_WIDTH - MARGIN * 2f

            // --- Header Banner ---
            drawHeaderBanner(canvas, report, currency)
            var y = 132f

            // --- Key Financial KPI Cards (2 rows x 4 cols) ---
            val s = report.summary
            val kpiRows = listOf(
                listOf(
                    "Net Earnings" to CurrencyFormatter.format(s.totalNetEarningsMinor, currency),
                    "Gross Earnings" to CurrencyFormatter.format(s.totalGrossEarningsMinor, currency),
                    "Payments Received" to CurrencyFormatter.format(s.totalReceivedMinor, currency),
                    "Pending Payments" to CurrencyFormatter.format(s.totalPendingMinor, currency),
                ),
                listOf(
                    "Tips Received" to CurrencyFormatter.format(s.totalTipsMinor, currency),
                    "Personal Expenses" to CurrencyFormatter.format(s.totalPersonalExpensesMinor, currency),
                    "Travel (Go + Ret)" to CurrencyFormatter.format(s.totalTravelExpensesMinor, currency),
                    "Jobs Completed" to "${s.shiftsCount} (${s.workDaysCount}d)",
                ),
            )
            val cardGap = 8f
            val cardW = (contentWidth - cardGap * 3f) / 4f
            val cardH = 54f
            kpiRows.forEachIndexed { rowIdx, row ->
                row.forEachIndexed { colIdx, (label, value) ->
                    val left = MARGIN + colIdx * (cardW + cardGap)
                    val accent = when {
                        rowIdx == 0 && colIdx == 0 -> COLOR_MINT_DARK
                        rowIdx == 0 && colIdx == 1 -> COLOR_PLUM
                        rowIdx == 0 && colIdx == 2 -> COLOR_MINT_DARK
                        rowIdx == 0 && colIdx == 3 && s.totalPendingMinor > 0L -> COLOR_ROSE
                        rowIdx == 1 && colIdx == 0 -> COLOR_LAVENDER_DARK
                        else -> COLOR_INK
                    }
                    drawKpiCard(canvas, left, y, cardW, cardH, label, value, accent)
                }
                y += cardH + 8f
            }

            y += 10f

            // --- Charts Side-by-Side: Gross vs Net Bar Chart & Expense Distribution ---
            val chartHeight = 148f
            val leftChartW = contentWidth * 0.60f
            val rightChartW = contentWidth - leftChartW - 10f
            drawBarChartBox(
                canvas = canvas,
                left = MARGIN,
                top = y,
                width = leftChartW,
                height = chartHeight,
                report = report,
                currency = currency,
            )
            drawExpenseDistributionBox(
                canvas = canvas,
                left = MARGIN + leftChartW + 10f,
                top = y,
                width = rightChartW,
                height = chartHeight,
                report = report,
                currency = currency,
            )
            y += chartHeight + 14f

            // --- Payment & Performance Insights Strip ---
            y = drawInsightsAndComparisonSection(canvas, y, contentWidth, report, currency)
            y += 12f

            // --- Work Records Table ---
            drawSectionHeading(canvas, MARGIN, y, "Work Records (${report.worksInPeriod.size})")
            y += 16f

            if (report.worksInPeriod.isEmpty()) {
                val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = COLOR_MUTED
                    textSize = 10f
                }
                canvas.drawText("No work records saved in this selected period.", MARGIN, y + 12f, emptyPaint)
            } else {
                y = drawTableHeader(canvas, MARGIN, y, contentWidth)
                for ((idx, item) in report.worksInPeriod.withIndex()) {
                    if (y + 22f > PAGE_HEIGHT - MARGIN - 20f) {
                        drawFooter(canvas, pageNumber)
                        document.finishPage(page)
                        pageNumber += 1
                        pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                        page = document.startPage(pageInfo)
                        canvas = page.canvas
                        y = MARGIN + 10f
                        drawSectionHeading(canvas, MARGIN, y, "Work Records (Continued)")
                        y += 16f
                        y = drawTableHeader(canvas, MARGIN, y, contentWidth)
                    }
                    y = drawTableRow(canvas, MARGIN, y, contentWidth, idx, item, currency)
                }
            }

            drawFooter(canvas, pageNumber)
            document.finishPage(page)

            val output = ByteArrayOutputStream()
            document.writeTo(output)
            return output.toByteArray()
        } finally {
            document.close()
        }
    }

    private fun drawHeaderBanner(
        canvas: Canvas,
        report: AdvancedAnalyticsReport,
        currency: CurrencyOption,
    ) {
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_PLUM }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 112f, bgPaint)

        // Decorative Mint & Lavender accent bar along bottom edge
        val mintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_MINT }
        val lavPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_LAVENDER }
        canvas.drawRect(0f, 108f, PAGE_WIDTH * 0.62f, 112f, mintPaint)
        canvas.drawRect(PAGE_WIDTH * 0.62f, 108f, PAGE_WIDTH.toFloat(), 112f, lavPaint)

        // Brand Mark pill
        val badgeRect = RectF(MARGIN, 24f, MARGIN + 36f, 60f)
        val badgeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_PLUM_SOFT }
        canvas.drawRoundRect(badgeRect, 10f, 10f, badgeBg)
        val sPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MINT
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("S", badgeRect.centerX(), badgeRect.centerY() + 8f, sPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("SHIFTLOG", MARGIN + 48f, 44f, titlePaint)

        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_LAVENDER
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText("Financial & Work Analytics Report  •  v4.0.0", MARGIN + 48f, 60f, subtitlePaint)

        // Period badge on right
        val periodPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MINT
            textSize = 12f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("${report.periodType.label.uppercase(Locale.US)} REPORT", PAGE_WIDTH - MARGIN, 40f, periodPaint)

        val rangePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 11f
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(report.periodLabel, PAGE_WIDTH - MARGIN, 57f, rangePaint)

        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B6B2CC")
            textSize = 9f
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(
            "Currency: ${currency.code}  •  Generated ${DateUtils.formatDisplayDate(DateUtils.todayIso())}",
            PAGE_WIDTH - MARGIN,
            88f,
            metaPaint,
        )
    }

    private fun drawKpiCard(
        canvas: Canvas,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        label: String,
        value: String,
        valueColor: Int,
    ) {
        val rect = RectF(left, top, left + width, top + height)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_CLOUD }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(rect, 8f, 8f, fill)
        canvas.drawRoundRect(rect, 8f, 8f, stroke)

        val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = valueColor
            textSize = 12.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(label, left + 9f, top + 18f, lblPaint)
        canvas.drawText(value, left + 9f, top + 40f, valPaint)
    }

    private fun drawBarChartBox(
        canvas: Canvas,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        report: AdvancedAnalyticsReport,
        currency: CurrencyOption,
    ) {
        val rect = RectF(left, top, left + width, top + height)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(rect, 10f, 10f, fill)
        canvas.drawRoundRect(rect, 10f, 10f, stroke)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(report.primaryChartTitle, left + 10f, top + 18f, titlePaint)

        // Legend
        val legendPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED
            textSize = 8f
        }
        val lavPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_LAVENDER }
        val mintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_MINT }
        canvas.drawCircle(left + width - 92f, top + 15f, 3.5f, lavPaint)
        canvas.drawText("Gross", left + width - 86f, top + 18f, legendPaint)
        canvas.drawCircle(left + width - 48f, top + 15f, 3.5f, mintPaint)
        canvas.drawText("Net", left + width - 42f, top + 18f, legendPaint)

        val buckets = report.primaryChartBuckets
        val maxVal = max(
            1L,
            buckets.maxOfOrNull { max(it.grossEarningsMinor, max(0L, it.netEarningsMinor)) } ?: 1L
        )
        val plotLeft = left + 12f
        val plotRight = left + width - 12f
        val plotTop = top + 30f
        val plotBottom = top + height - 24f
        val plotH = plotBottom - plotTop

        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            strokeWidth = 0.7f
        }
        canvas.drawLine(plotLeft, plotBottom, plotRight, plotBottom, gridPaint)
        canvas.drawLine(plotLeft, plotTop + plotH / 2f, plotRight, plotTop + plotH / 2f, gridPaint)

        if (buckets.isEmpty() || buckets.all { it.grossEarningsMinor == 0L }) {
            val emptyP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_MUTED
                textSize = 9f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("No earnings recorded in this period", left + width / 2f, plotTop + plotH / 2f, emptyP)
            return
        }

        val slotW = (plotRight - plotLeft) / buckets.size.coerceAtLeast(1)
        val barW = (slotW * 0.30f).coerceIn(3f, 12f)
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED
            textSize = 7.5f
            textAlign = Paint.Align.CENTER
        }

        buckets.forEachIndexed { idx, bucket ->
            val cx = plotLeft + idx * slotW + slotW / 2f
            val grossH = ((bucket.grossEarningsMinor.toFloat() / maxVal.toFloat()) * plotH).coerceAtLeast(0f)
            val netH = ((max(0L, bucket.netEarningsMinor).toFloat() / maxVal.toFloat()) * plotH).coerceAtLeast(0f)
            if (grossH > 0f) {
                canvas.drawRoundRect(
                    RectF(cx - barW - 1f, plotBottom - grossH, cx - 1f, plotBottom),
                    2f, 2f, lavPaint,
                )
            }
            if (netH > 0f) {
                canvas.drawRoundRect(
                    RectF(cx + 1f, plotBottom - netH, cx + barW + 1f, plotBottom),
                    2f, 2f, mintPaint,
                )
            }
            val shortLbl = bucket.label.replace("\n", " ").take(5)
            canvas.drawText(shortLbl, cx, plotBottom + 12f, labelPaint)
        }
    }

    private fun drawExpenseDistributionBox(
        canvas: Canvas,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        report: AdvancedAnalyticsReport,
        currency: CurrencyOption,
    ) {
        val rect = RectF(left, top, left + width, top + height)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(rect, 10f, 10f, fill)
        canvas.drawRoundRect(rect, 10f, 10f, stroke)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("Expense Distribution", left + 10f, top + 18f, titlePaint)

        val exp = report.expenseAnalytics
        val total = exp.totalExpensesMinor
        val rows = listOf(
            Triple("Personal", exp.personalExpensesMinor, COLOR_LAVENDER),
            Triple("Going Travel", exp.goingExpenseMinor, COLOR_PLUM),
            Triple("Return Travel", exp.returningExpenseMinor, COLOR_MINT_DARK),
        )

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED
            textSize = 8.5f
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }

        var rowY = top + 40f
        for ((lbl, amt, col) in rows) {
            val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = col }
            canvas.drawCircle(left + 14f, rowY - 3f, 3.5f, dot)
            canvas.drawText(lbl, left + 22f, rowY, subPaint)
            canvas.drawText(CurrencyFormatter.format(amt, currency), left + width - 10f, rowY, valPaint)

            val trackRect = RectF(left + 12f, rowY + 5f, left + width - 12f, rowY + 11f)
            val trackP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_CLOUD }
            canvas.drawRoundRect(trackRect, 3f, 3f, trackP)
            if (total > 0L && amt > 0L) {
                val frac = (amt.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                val barRect = RectF(trackRect.left, trackRect.top, trackRect.left + trackRect.width() * frac, trackRect.bottom)
                canvas.drawRoundRect(barRect, 3f, 3f, dot)
            }
            rowY += 28f
        }

        val totalLbl = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("Total Expenses", left + 12f, top + height - 12f, totalLbl)
        canvas.drawText(
            CurrencyFormatter.format(total, currency),
            left + width - 10f,
            top + height - 12f,
            valPaint,
        )
    }

    private fun drawInsightsAndComparisonSection(
        canvas: Canvas,
        startY: Float,
        contentWidth: Float,
        report: AdvancedAnalyticsReport,
        currency: CurrencyOption,
    ): Float {
        val boxH = 88f
        val rect = RectF(MARGIN, startY, MARGIN + contentWidth, startY + boxH)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_CLOUD }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(rect, 10f, 10f, fill)
        canvas.drawRoundRect(rect, 10f, 10f, stroke)

        val headingP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED
            textSize = 8.5f
        }

        val bp = report.bestPerformance
        val pa = report.paymentAnalytics
        val cmp = report.monthlyComparison

        val colW = contentWidth / 2f
        canvas.drawText("Performance & Payment Insights", MARGIN + 12f, startY + 18f, headingP)
        val bestMonthTxt = bp.bestEarningMonth?.let {
            "${it.label} (${CurrencyFormatter.format(it.netEarningsMinor, currency)})"
        } ?: "Not enough data"
        val bestDayTxt = bp.highestEarningDay?.let {
            "${it.formattedDate} (${CurrencyFormatter.format(it.netEarningsMinor, currency)})"
        } ?: "Not enough data"
        canvas.drawText("Best Month: $bestMonthTxt", MARGIN + 12f, startY + 35f, bodyP)
        canvas.drawText("Best Day: $bestDayTxt", MARGIN + 12f, startY + 50f, bodyP)
        canvas.drawText(
            "Avg Net/Job: ${CurrencyFormatter.format(bp.averageNetPerJobMinor, currency)}  •  Paid/Part/Unpaid: ${pa.fullyPaidJobsCount}/${pa.partiallyPaidJobsCount}/${pa.unpaidJobsCount}",
            MARGIN + 12f,
            startY + 65f,
            bodyP,
        )
        canvas.drawText(
            "Collection Rate: ${pa.collectionRatePercent}%  •  Avg Jobs/Wk: ${String.format(Locale.US, "%.1f", report.workStatistics.averageJobsPerWeek)}",
            MARGIN + 12f,
            startY + 79f,
            bodyP,
        )

        // Divider
        val divP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_BORDER; strokeWidth = 1f }
        canvas.drawLine(MARGIN + colW, startY + 10f, MARGIN + colW, startY + boxH - 10f, divP)

        val rightX = MARGIN + colW + 12f
        canvas.drawText("Month Comparison: ${cmp.monthALabel} vs ${cmp.monthBLabel}", rightX, startY + 18f, headingP)
        canvas.drawText(
            "Net: ${CurrencyFormatter.format(cmp.monthASummary.totalNetEarningsMinor, currency)} vs ${CurrencyFormatter.format(cmp.monthBSummary.totalNetEarningsMinor, currency)}",
            rightX,
            startY + 35f,
            bodyP,
        )
        canvas.drawText(
            "Gross: ${CurrencyFormatter.format(cmp.monthASummary.totalGrossEarningsMinor, currency)} vs ${CurrencyFormatter.format(cmp.monthBSummary.totalGrossEarningsMinor, currency)}",
            rightX,
            startY + 50f,
            bodyP,
        )
        canvas.drawText(
            "Expenses: ${CurrencyFormatter.format(cmp.monthASummary.totalExpensesMinor, currency)} vs ${CurrencyFormatter.format(cmp.monthBSummary.totalExpensesMinor, currency)}",
            rightX,
            startY + 65f,
            bodyP,
        )
        canvas.drawText(
            "Jobs: ${cmp.monthASummary.shiftsCount} vs ${cmp.monthBSummary.shiftsCount}  •  Tips: ${CurrencyFormatter.format(cmp.monthASummary.totalTipsMinor, currency)}",
            rightX,
            startY + 79f,
            bodyP,
        )

        return startY + boxH
    }

    private fun drawSectionHeading(canvas: Canvas, x: Float, y: Float, text: String) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 11.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(text, x, y, p)
    }

    private fun drawTableHeader(canvas: Canvas, left: Float, top: Float, width: Float): Float {
        val rowH = 22f
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_PLUM }
        canvas.drawRoundRect(RectF(left, top, left + width, top + rowH), 5f, 5f, bg)

        val textP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val rightP = Paint(textP).apply { textAlign = Paint.Align.RIGHT }

        val textY = top + 14f
        canvas.drawText("Date", left + 6f, textY, textP)
        canvas.drawText("Location", left + 68f, textY, textP)
        canvas.drawText("Gross", left + width * 0.56f, textY, rightP)
        canvas.drawText("Expenses", left + width * 0.70f, textY, rightP)
        canvas.drawText("Net", left + width * 0.84f, textY, rightP)
        canvas.drawText("Status", left + width - 6f, textY, rightP)
        return top + rowH
    }

    private fun drawTableRow(
        canvas: Canvas,
        left: Float,
        top: Float,
        width: Float,
        index: Int,
        item: com.example.data.local.WorkWithPayments,
        currency: CurrencyOption,
    ): Float {
        val rowH = 21f
        if (index % 2 == 1) {
            val stripe = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_CLOUD }
            canvas.drawRect(left, top, left + width, top + rowH, stripe)
        }
        val textP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 8f
        }
        val rightP = Paint(textP).apply { textAlign = Paint.Align.RIGHT }
        val statusP = Paint(rightP).apply {
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            color = when (item.paymentStatus) {
                com.example.domain.PaymentStatus.PAID -> COLOR_MINT_DARK
                com.example.domain.PaymentStatus.PARTIALLY_PAID -> COLOR_LAVENDER_DARK
                com.example.domain.PaymentStatus.PENDING -> COLOR_ROSE
            }
        }

        val textY = top + 14f
        canvas.drawText(DateUtils.formatShortDate(item.work.workDate), left + 6f, textY, textP)
        val loc = item.work.location.let { if (it.length > 26) it.take(24) + "…" else it }
        canvas.drawText(loc, left + 68f, textY, textP)
        canvas.drawText(CurrencyFormatter.format(item.grossEarningsMinor, currency), left + width * 0.56f, textY, rightP)
        canvas.drawText(CurrencyFormatter.format(item.totalExpensesMinor, currency), left + width * 0.70f, textY, rightP)
        canvas.drawText(CurrencyFormatter.format(item.netEarningsMinor, currency), left + width * 0.84f, textY, rightP)
        canvas.drawText(item.paymentStatus.label, left + width - 6f, textY, statusP)

        val div = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_BORDER; strokeWidth = 0.5f }
        canvas.drawLine(left, top + rowH, left + width, top + rowH, div)
        return top + rowH
    }

    private fun drawFooter(canvas: Canvas, pageNumber: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED
            textSize = 8f
        }
        val rightP = Paint(p).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("SHIFTLOG — Offline Personal Work & Earnings Ledger", MARGIN, PAGE_HEIGHT - 16f, p)
        canvas.drawText("Page $pageNumber", PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 16f, rightP)
    }
}
