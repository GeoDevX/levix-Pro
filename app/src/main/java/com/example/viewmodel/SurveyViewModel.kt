package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.*

class SurveyViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = ProjectRepository(database.projectDao())

    // Settings state
    private val sharedPrefs = application.getSharedPreferences("levix_settings", Context.MODE_PRIVATE)
    
    val language = mutableStateFlowOf(sharedPrefs.getString("lang", "ar") ?: "ar") {
        sharedPrefs.edit().putString("lang", it).apply()
    }
    
    val fontScale = mutableStateFlowOf(sharedPrefs.getString("font_scale", "medium") ?: "medium") {
        sharedPrefs.edit().putString("font_scale", it).apply()
    }
    
    val isDarkTheme = mutableStateFlowOf(sharedPrefs.getBoolean("dark_theme", true)) {
        sharedPrefs.edit().putBoolean("dark_theme", it).apply()
    }

    // Projects list
    val activeProjects: StateFlow<List<ProjectEntity>> = repository.activeProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val deletedProjects: StateFlow<List<ProjectEntity>> = repository.deletedProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Currently Selected Project
    val currentProjectName = MutableStateFlow<String?>(null)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val currentProject: StateFlow<ProjectEntity?> = currentProjectName
        .flatMapLatest { name ->
            if (name == null) flowOf(null)
            else repository.activeProjects.map { list -> list.find { it.name == name } }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Reactive flow of points for the loaded project
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val currentPoints: StateFlow<List<PointEntity>> = currentProjectName
        .flatMapLatest { name ->
            if (name == null) flowOf(emptyList())
            else repository.getPointsForProject(name)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val points: StateFlow<List<PointEntity>> = currentPoints

    // Standard helper mapping functions
    fun addInstrument(backReading: Double, pointElevation: Double, note: String) {
        addInstrumentLevel(backReading, pointElevation, isDuran = note == "دوران")
    }

    fun addPoint(reading: Double, onResult: (Boolean) -> Unit) {
        val currentList = currentPoints.value
        if (currentList.isEmpty()) {
            onResult(false)
            return
        }
        addForeSightPoint(reading)
        onResult(true)
    }

    fun verifyLeveling(onResult: (String) -> Unit) {
        val list = currentPoints.value
        if (list.isEmpty()) {
            onResult("No data to check!")
            return
        }
        val res = verifyLevelingMetrics(list)
        val checkerSymbol = if (res.isCorrect) "✔ OK" else "❌ ERR"
        val output = """
            Verification Status: $checkerSymbol
            Backs count: ${res.backCount} (Sum: ${String.format("%.3f", res.backSum)})
            Fores count: ${res.frontCount} (Sum: ${String.format("%.3f", res.frontSum)})
            Sum difference: ${String.format("%.3f", res.sumDifference)}
            Elevation difference: ${String.format("%.3f", res.elevationDifference)}
        """.trimIndent()
        onResult(output)
    }

    // Setup project creation
    fun createProject(name: String, onComplete: () -> Unit) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.insertProject(name)
            currentProjectName.value = name
            onComplete()
        }
    }

    fun loadProject(name: String) {
        currentProjectName.value = name
    }

    fun deleteProject(name: String) {
        viewModelScope.launch {
            repository.markProjectDeleted(name)
            if (currentProjectName.value == name) {
                currentProjectName.value = null
            }
        }
    }

    fun restoreProject(name: String) {
        viewModelScope.launch {
            repository.restoreProject(name)
        }
    }

    fun permanentlyDeleteProject(name: String) {
        viewModelScope.launch {
            repository.permanentlyDeleteProject(name)
        }
    }

    fun resetAllProjects() {
        viewModelScope.launch {
            val list = activeProjects.value + deletedProjects.value
            for (p in list) {
                repository.permanentlyDeleteProject(p.name)
            }
            currentProjectName.value = null
        }
    }

    // Surveying Ledger Math Operations
    fun addInstrumentLevel(backReading: Double, pointElevation: Double, isDuran: Boolean = false) {
        val projectName = currentProjectName.value ?: return
        viewModelScope.launch {
            val currentList = currentPoints.value
            val number = currentList.size + 1
            val instLevel = pointElevation + backReading
            val note = if (isDuran) "دوران" else "روبير"
            
            val newPoint = PointEntity(
                projectName = projectName,
                pointNumber = number,
                reading = backReading,
                elevation = pointElevation,
                instrumentLevel = instLevel,
                note = note,
                pointType = "back-point"
            )
            repository.insertPoint(newPoint)
            recalculateWholeProject(projectName)
        }
    }

    fun addForeSightPoint(reading: Double) {
        val projectName = currentProjectName.value ?: return
        viewModelScope.launch {
            val currentList = currentPoints.value
            if (currentList.isEmpty()) {
                return@launch
            }
            
            // Find active instrument level
            var activeInstLevel = 0.0
            for (p in currentList) {
                if (p.pointType == "back-point") {
                    activeInstLevel = p.instrumentLevel
                }
            }

            val number = currentList.size + 1
            val elev = activeInstLevel - reading

            // Update intermediate points so that previous 'front-point' becomes 'middle-point'
            val updatedPoints = currentList.map { p ->
                if (p.pointType == "front-point") {
                    p.copy(pointType = "middle-point")
                } else p
            }
            repository.insertPoints(updatedPoints)

            val newPoint = PointEntity(
                projectName = projectName,
                pointNumber = number,
                reading = reading,
                elevation = elev,
                instrumentLevel = activeInstLevel,
                note = "",
                pointType = "front-point"
            )
            repository.insertPoint(newPoint)
            recalculateWholeProject(projectName)
        }
    }

    fun deleteLastPoint() {
        val projectName = currentProjectName.value ?: return
        viewModelScope.launch {
            val currentList = currentPoints.value
            if (currentList.isEmpty()) return@launch
            
            val last = currentList.last()
            repository.deletePointById(last.id)

            // Re-evaluate previous point to be front-point if it was middle-point
            val updatedList = currentList.dropLast(1)
            if (updatedList.isNotEmpty() && updatedList.last().pointType == "middle-point" && updatedList.last().note.isEmpty()) {
                val newLast = updatedList.last().copy(pointType = "front-point")
                val newList = updatedList.dropLast(1) + newLast
                repository.insertPoints(newList)
            }
            recalculateWholeProject(projectName)
        }
    }

    fun editPoint(pointNumber: Int, newReading: Double) {
        val projectName = currentProjectName.value ?: return
        viewModelScope.launch {
            val currentList = currentPoints.value
            val index = pointNumber - 1
            if (index < 0 || index >= currentList.size) return@launch
            
            val updatedPoint = currentList[index].copy(reading = newReading)
            val updatedList = currentList.toMutableList()
            updatedList[index] = updatedPoint
            
            // Reapply layout and calculations
            var activeInstLevel = 0.0
            for (i in updatedList.indices) {
                val pt = updatedList[i]
                if (pt.pointType == "back-point") {
                    // It is a bench mark / setup height.
                    // Keep original elevation, update instrument level
                    val inst = pt.elevation + pt.reading
                    activeInstLevel = inst
                    updatedList[i] = pt.copy(instrumentLevel = inst)
                } else {
                    val elev = activeInstLevel - pt.reading
                    updatedList[i] = pt.copy(instrumentLevel = activeInstLevel, elevation = elev)
                }
            }
            
            repository.insertPoints(updatedList)
        }
    }

    private suspend fun recalculateWholeProject(name: String) {
        val points = repository.getPointsForProject(name).first()
        if (points.isEmpty()) return
        val updated = points.toMutableList()
        var activeInstLevel = 0.0
        for (i in updated.indices) {
            val pt = updated[i]
            if (pt.pointType == "back-point") {
                activeInstLevel = pt.elevation + pt.reading
                updated[i] = pt.copy(instrumentLevel = activeInstLevel)
            } else {
                val elev = activeInstLevel - pt.reading
                updated[i] = pt.copy(instrumentLevel = activeInstLevel, elevation = elev)
            }
        }
        repository.insertPoints(updated)
    }

    // Mathematical verification statistics
    fun verifyLevelingMetrics(points: List<PointEntity>): VerificationResult {
        var backCount = 0
        var frontCount = 0
        var backSum = 0.0
        var frontSum = 0.0

        for (i in points.indices) {
            val pt = points[i]
            if (pt.pointType == "back-point") {
                backCount++
                backSum += pt.reading
            } else if (i == points.size - 1 || (i < points.size - 1 && points[i + 1].pointType == "back-point")) {
                frontCount++
                frontSum += pt.reading
            }
        }

        val firstElevation = if (points.isNotEmpty()) points.first().elevation else 0.0
        val lastElevation = if (points.isNotEmpty()) points.last().elevation else 0.0

        return VerificationResult(
            backCount = backCount,
            backSum = backSum,
            frontCount = frontCount,
            frontSum = frontSum,
            lastElevation = lastElevation,
            firstElevation = firstElevation
        )
    }

    // Export & Sharing Methods
    fun exportToCSV(ctx: Context) {
        exportToCSV(ctx, currentPoints.value, true)
    }

    fun exportToPDF(ctx: Context) {
        exportToPDF(ctx, currentPoints.value, true)
    }

    fun exportToCSV(ctx: Context, points: List<PointEntity>, isLevelTable: Boolean) {
        if (points.isEmpty()) {
            Toast.makeText(ctx, if (language.value == "ar") "لا توجد بيانات للتصدير" else "No data to export", Toast.LENGTH_SHORT).show()
            return
        }

        val projectName = currentProjectName.value ?: "levix_calc"
        val csvHeader = if (isLevelTable) {
            if (language.value == "ar") "رقم النقطة,قراءة القامة,منسوب النقطة,منسوب الجهاز,الملاحظات\n"
            else "Point No,Reading,Elevation,Instrument Level,Notes\n"
        } else {
            if (language.value == "ar") "رقم النقطة,قراءة القامة,الارتفاع (+),الانخفاض (-),منسوب النقطة,الملاحظات\n"
            else "Point No,Reading,Rise (+),Fall (-),Elevation,Notes\n"
        }

        val csvContent = StringBuilder(csvHeader)
        for (i in points.indices) {
            val pt = points[i]
            if (isLevelTable) {
                csvContent.append("${pt.pointNumber},${String.format(Locale.US, "%.3f", pt.reading)},${String.format(Locale.US, "%.3f", pt.elevation)},${String.format(Locale.US, "%.3f", pt.instrumentLevel)},${pt.note}\n")
            } else {
                // Calculate Rise & Fall
                var rise = ""
                var fall = ""
                if (i > 0) {
                    val prev = points[i - 1].reading
                    val diff = prev - pt.reading
                    if (diff > 0) rise = String.format(Locale.US, "%.3f", diff)
                    else if (diff < 0) fall = String.format(Locale.US, "%.3f", -diff)
                }
                csvContent.append("${pt.pointNumber},${String.format(Locale.US, "%.3f", pt.reading)},$rise,$fall,${String.format(Locale.US, "%.3f", pt.elevation)},${pt.note}\n")
            }
        }

        try {
            val cacheFile = File(ctx.cacheDir, "$projectName.csv")
            FileOutputStream(cacheFile).use { fos ->
                fos.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte())) // BOM for Microsoft Excel Arabic support
                fos.write(csvContent.toString().toByteArray(Charsets.UTF_8))
            }

            val uri = FileProvider.getUriForFile(ctx, "com.aistudio.levix.bywfsm.fileprovider", cacheFile)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "$projectName Survey Data")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            ctx.startActivity(Intent.createChooser(intent, if (language.value == "ar") "تصدير الملف..." else "Export CSV via..."))
        } catch (e: Exception) {
            Toast.makeText(ctx, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    fun exportToPDF(ctx: Context, points: List<PointEntity>, isLevelTable: Boolean) {
        if (points.isEmpty()) {
            Toast.makeText(ctx, if (language.value == "ar") "لا توجد بيانات للتصدير" else "No data to export", Toast.LENGTH_SHORT).show()
            return
        }

        val projectName = currentProjectName.value ?: "LEVIX"
        val pdfDocument = PdfDocument()

        // Page definition: Standard A4 is 595 x 842
        var pageNum = 1
        var pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNum).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas

        // Paints
        val paintText = Paint().apply {
            color = Color.BLACK
            textSize = 12f
            isAntiAlias = true
        }

        val paintTitle = Paint().apply {
            color = Color.DKGRAY
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val paintHeaderBlock = Paint().apply {
            color = Color.rgb(59, 130, 246) // Elegant Blueprint Theme Blue
            style = Paint.Style.FILL
        }

        val paintTableGrid = Paint().apply {
            color = Color.rgb(180, 180, 180)
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        fun drawHeaderAndFoots(c: Canvas) {
            c.drawRect(30f, 30f, 565f, 75f, paintHeaderBlock)
            paintTitle.color = Color.WHITE
            val appTitle = "LEVIX SURVEY SOFTWARE"
            c.drawText(appTitle, 50f, 58f, paintTitle)
            
            paintText.color = Color.WHITE
            paintText.textSize = 10f
            val details = if (language.value == "ar") "المشروع: $projectName | الصفحة: $pageNum" else "Project: $projectName | Page: $pageNum"
            c.drawText(details, 565f - paintText.measureText(details) - 20f, 58f, paintText)
            
            // Draw footer signature
            paintText.color = Color.GRAY
            paintText.textSize = 8f
            val footText = "by Mahmoud Esmail"
            c.drawText(footText, 565f - paintText.measureText(footText), 815f, paintText)
        }

        drawHeaderAndFoots(canvas)

        // Draw Table Headings
        val startY = 110f
        val colWidths = if (isLevelTable) {
            listOf(60f, 100f, 110f, 110f, 125f) // Total 505
        } else {
            listOf(55f, 90f, 90f, 95f, 95f, 80f) // Total 505 (Point, Reading, Rise, Fall, Elev, Notes)
        }
        val colX = ArrayList<Float>()
        var xAcc = 45f
        colX.add(xAcc)
        for (w in colWidths) {
            xAcc += w
            colX.add(xAcc)
        }

        fun drawTableHeader(c: Canvas) {
            val headers = if (isLevelTable) {
                if (language.value == "ar") listOf("ملاحظات", "منسوب الجهاز", "منسوب النقطة", "قراءة القامة", "رقم النقطة")
                else listOf("No", "Reading", "Elevation", "IH Level", "Notes")
            } else {
                if (language.value == "ar") listOf("ملاحظات", "المنسوب", "الانخفاض (-)", "الارتفاع (+)", "القراءة", "الرقم")
                else listOf("No", "Reading", "Rise (+)", "Fall (-)", "Elev", "Notes")
            }

            paintText.color = Color.BLACK
            paintText.textSize = 10f
            paintText.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)

            val headingsDraw = if (language.value == "ar") headers.reversed() else headers

            for (i in headingsDraw.indices) {
                val cx = colX[i] + 5f
                c.drawText(headingsDraw[i], cx, startY - 8f, paintText)
            }
            c.drawRect(45f, startY - 22f, 550f, startY + 5f, paintTableGrid)
            // draw division lines
            for (i in colX.indices) {
                c.drawLine(colX[i], startY - 22f, colX[i], startY + 5f, paintTableGrid)
            }
        }

        drawTableHeader(canvas)

        paintText.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        var rowY = startY + 25f
        val rowHeight = 25f

        for (i in points.indices) {
            val pt = points[i]

            // If we are about to hit page border, open a new page
            if (rowY >= 780f) {
                pdfDocument.finishPage(page)
                pageNum++
                pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNum).create()
                page = pdfDocument.startPage(pageInfo)
                canvas = page.canvas
                drawHeaderAndFoots(canvas)
                drawTableHeader(canvas)
                rowY = startY + 25f
            }

            val cells = if (isLevelTable) {
                listOf(
                    pt.pointNumber.toString(),
                    String.format(Locale.US, "%.3f", pt.reading),
                    String.format(Locale.US, "%.3f", pt.elevation),
                    String.format(Locale.US, "%.3f", pt.instrumentLevel),
                    pt.note
                )
            } else {
                var rise = "-"
                var fall = "-"
                if (i > 0) {
                    val prev = points[i - 1].reading
                    val diff = prev - pt.reading
                    if (diff > 0) rise = String.format(Locale.US, "%.3f", diff)
                    else if (diff < 0) fall = String.format(Locale.US, "%.3f", -diff)
                }
                listOf(
                    pt.pointNumber.toString(),
                    String.format(Locale.US, "%.3f", pt.reading),
                    rise,
                    fall,
                    String.format(Locale.US, "%.3f", pt.elevation),
                    pt.note
                )
            }

            // Draw horizontal row box
            canvas.drawRect(45f, rowY - 18f, 550f, rowY + 7f, paintTableGrid)

            val rowCells = if (language.value == "ar") cells.reversed() else cells

            for (j in rowCells.indices) {
                val cx = colX[j] + 5f
                canvas.drawText(rowCells[j], cx, rowY - 4f, paintText)
                canvas.drawLine(colX[j], rowY - 18f, colX[j], rowY + 7f, paintTableGrid)
            }
            canvas.drawLine(colX.last(), rowY - 18f, colX.last(), rowY + 7f, paintTableGrid)

            rowY += rowHeight
        }

        pdfDocument.finishPage(page)

        try {
            val cacheFile = File(ctx.cacheDir, "$projectName.pdf")
            pdfDocument.writeTo(FileOutputStream(cacheFile))
            pdfDocument.close()

            val uri = FileProvider.getUriForFile(ctx, "com.aistudio.levix.bywfsm.fileprovider", cacheFile)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "$projectName Survey Report")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            ctx.startActivity(Intent.createChooser(intent, if (language.value == "ar") "فتح التقرير الـ PDF عبر..." else "Open PDF Report via..."))
        } catch (e: Exception) {
            Toast.makeText(ctx, "PDF Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    // Backup & Restore Database to JSON File
    fun backupAllData(ctx: Context) {
        viewModelScope.launch {
            try {
                // Read all projects and their corresponding points sequentially
                val activeList = activeProjects.value
                val deletedList = deletedProjects.value
                val totalList = activeList + deletedList

                val backupRoot = JSONObject()
                val projectsArray = JSONArray()

                for (proj in totalList) {
                    val projObj = JSONObject()
                    projObj.put("name", proj.name)
                    projObj.put("createdAt", proj.createdAt)
                    projObj.put("isDeleted", proj.isDeleted)
                    projObj.put("deletedAt", proj.deletedAt ?: 0L)

                    val pointsFlowOfProj = repository.getPointsForProject(proj.name)
                    val pointsList = pointsFlowOfProj.first()

                    val pointsArray = JSONArray()
                    for (pt in pointsList) {
                        val ptObj = JSONObject()
                        ptObj.put("number", pt.pointNumber)
                        ptObj.put("reading", pt.reading)
                        ptObj.put("elevation", pt.elevation)
                        ptObj.put("instrumentLevel", pt.instrumentLevel)
                        ptObj.put("note", pt.note)
                        ptObj.put("type", pt.pointType)
                        pointsArray.put(ptObj)
                    }
                    projObj.put("points", pointsArray)
                    projectsArray.put(projObj)
                }

                backupRoot.put("projects", projectsArray)
                val jsonString = backupRoot.toString(3)

                val cacheFile = File(ctx.cacheDir, "levix_backup.json")
                FileOutputStream(cacheFile).use { fos ->
                    fos.write(jsonString.toByteArray(Charsets.UTF_8))
                }

                val uri = FileProvider.getUriForFile(ctx, "com.aistudio.levix.bywfsm.fileprovider", cacheFile)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/json"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "LEVIX System Backup File")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                ctx.startActivity(Intent.createChooser(intent, if (language.value == "ar") "مشاركة ملف النسخة الاحتياطية..." else "Export System Backup File..."))
            } catch (e: Exception) {
                Toast.makeText(ctx, "Failure: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun restoreBackupData(ctx: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val inputStream = ctx.contentResolver.openInputStream(uri)
                val jsonString = inputStream?.bufferedReader().use { it?.readText() } ?: return@launch
                
                val rootObj = JSONObject(jsonString)
                val projectsArray = rootObj.optJSONArray("projects") ?: return@launch

                for (i in 0 until projectsArray.length()) {
                    val projObj = projectsArray.getJSONObject(i)
                    val projName = projObj.getString("name")
                    val createdAt = projObj.optLong("createdAt", System.currentTimeMillis())
                    val isDeleted = projObj.optBoolean("isDeleted", false)
                    val deletedAt = projObj.optLong("deletedAt", 0)

                    // Write project
                    repository.insertProject(projName)
                    repository.insertPoints(emptyList()) // Clean trigger

                    val databaseProj = database.projectDao()
                    databaseProj.insertProject(ProjectEntity(name = projName, createdAt = createdAt, isDeleted = isDeleted, deletedAt = if (deletedAt == 0L) null else deletedAt))

                    val pointsArray = projObj.optJSONArray("points") ?: continue
                    val pointsEntitiesToInsert = ArrayList<PointEntity>()

                    val pointsCountInDB = databaseProj.getPointCountForProject(projName)
                    if (pointsCountInDB > 0) {
                        databaseProj.deletePointsForProject(projName)
                    }

                    for (j in 0 until pointsArray.length()) {
                        val ptObj = pointsArray.getJSONObject(j)
                        val num = ptObj.getInt("number")
                        val reading = ptObj.getDouble("reading")
                        val elevation = ptObj.getDouble("elevation")
                        val instLevel = ptObj.getDouble("instrumentLevel")
                        val note = ptObj.getString("note")
                        val type = ptObj.getString("type")

                        pointsEntitiesToInsert.add(
                            PointEntity(
                                projectName = projName,
                                pointNumber = num,
                                reading = reading,
                                elevation = elevation,
                                instrumentLevel = instLevel,
                                note = note,
                                pointType = type
                            )
                        )
                    }
                    repository.insertPoints(pointsEntitiesToInsert)
                }

                Toast.makeText(ctx, if (language.value == "ar") "تمت استعادة البيانات بنجاح!" else "Backup restored successfully!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(ctx, "Restoration failure: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    // High performance Scientific Trigonometric Evaluator Engine
    fun evaluateScientific(expr: String): Double {
        val clean = expr.replace(" ", "")
            .replace("π", Math.PI.toString())
            .replace("e", Math.E.toString())
        return ScientificParser(clean).parse()
    }
}

class ScientificParser(private val clean: String) {
    private var pos = -1
    private var ch = 0

    private fun nextChar() {
        ch = if (++pos < clean.length) clean[pos].code else -1
    }

    private fun eat(charToEat: Int): Boolean {
        while (ch == ' '.code) nextChar()
        if (ch == charToEat) {
            nextChar()
            return true
        }
        return false
    }

    fun parse(): Double {
        nextChar()
        val r = parseExpression()
        if (pos < clean.length) throw IllegalArgumentException("Parse error at index $pos")
        return r
    }

    private fun parseExpression(): Double {
        var x = parseTerm()
        while (true) {
            if (eat('+'.code)) x += parseTerm()
            else if (eat('-'.code)) x -= parseTerm()
            else break
        }
        return x
    }

    private fun parseTerm(): Double {
        var x = parseFactor()
        while (true) {
            if (eat('*'.code)) x *= parseFactor()
            else if (eat('/'.code)) x /= parseFactor()
            else break
        }
        return x
    }

    private fun parseFactor(): Double {
        if (eat('+'.code)) return parseFactor()
        if (eat('-'.code)) return -parseFactor()

        var x: Double
        val startPos = pos
        if (eat('('.code)) {
            x = parseExpression()
            eat(')'.code)
        } else if ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) {
            while ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) nextChar()
            x = clean.substring(startPos, pos).toDouble()
        } else if (ch >= 'a'.code && ch <= 'z'.code || ch == '⁻'.code || ch == '¹'.code || ch == '√'.code) {
            while (ch >= 'a'.code && ch <= 'z'.code || ch == '⁻'.code || ch == '¹'.code || ch == '√'.code || ch == '('.code) {
                nextChar()
            }
            var func = clean.substring(startPos, pos)
            if (func.endsWith("(")) {
                func = func.dropLast(1)
                pos--
            }

            nextChar()
            val argument = parseExpression()
            eat(')'.code)

            x = when {
                func == "sin" -> sin(Math.toRadians(argument))
                func == "cos" -> cos(Math.toRadians(argument))
                func == "tan" -> tan(Math.toRadians(argument))
                func == "sin⁻¹" || func == "asin" -> Math.toDegrees(asin(argument))
                func == "cos⁻¹" || func == "acos" -> Math.toDegrees(acos(argument))
                func == "tan⁻¹" || func == "atan" -> Math.toDegrees(atan(argument))
                func == "sqrt" || func == "√" -> sqrt(argument)
                func == "log" -> log10(argument)
                func == "ln" -> ln(argument)
                else -> throw IllegalArgumentException("Unknown func: $func")
            }
        } else {
            throw IllegalArgumentException("Unknown token: " + ch.toChar())
        }

        if (eat('^'.code)) x = x.pow(parseFactor())

        return x
    }
}

// Verification result class
data class VerificationResult(
    val backCount: Int,
    val backSum: Double,
    val frontCount: Int,
    val frontSum: Double,
    val lastElevation: Double,
    val firstElevation: Double
) {
    val sumDifference: Double get() = backSum - frontSum
    val elevationDifference: Double get() = lastElevation - firstElevation
    val isCorrect: Boolean get() = abs(sumDifference - elevationDifference) < 0.0001
}

// Thread-safe observable state wrapper helper of Kotlin state flows
fun <T> mutableStateFlowOf(initialValue: T, observerAction: (T) -> Unit): MutableStateFlow<T> {
    val state = MutableStateFlow(initialValue)
    state.onEach { observerAction(it) }.launchIn(kotlinx.coroutines.GlobalScope)
    return state
}
