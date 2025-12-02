package bilal.com.pdf_excel_export

import android.annotation.SuppressLint
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import org.w3c.dom.Element
import java.io.File
import java.io.FileOutputStream
import javax.xml.parsers.DocumentBuilderFactory

class MainActivity : AppCompatActivity() {

    private lateinit var textViewOutput: TextView
    private var jsonData: JSONObject? = null
    private var xmlData: Element? = null

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val buttonLoadJson = findViewById<Button>(R.id.buttonLoadJson)
        val buttonLoadXml = findViewById<Button>(R.id.buttonLoadXml)
        val buttonExportPDF = findViewById<Button>(R.id.buttonExportPDF)
        val buttonExportCSV = findViewById<Button>(R.id.buttonExportCSV)
        textViewOutput = findViewById(R.id.textViewOutput)

        // Charger JSON
        buttonLoadJson.setOnClickListener {
            try {
                val jsonString = assets.open("data.json").bufferedReader().use { it.readText() }
                jsonData = JSONObject(jsonString)
                textViewOutput.text = "JSON chargé : ${jsonData!!.getJSONObject("entreprise").getString("nom")}"
                Toast.makeText(this, "JSON chargé avec succès !", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Erreur JSON: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }

        // Charger XML
        buttonLoadXml.setOnClickListener {
            try {
                val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(assets.open("data.xml"))
                xmlData = doc.documentElement
                val entreprise = xmlData!!.getElementsByTagName("entreprise").item(0) as Element
                textViewOutput.text = "XML chargé : ${entreprise.getElementsByTagName("nom").item(0).textContent}"
                Toast.makeText(this, "XML chargé avec succès !", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Erreur XML: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }

        // Export PDF
        buttonExportPDF.setOnClickListener { exportPDF() }

        // Export CSV
        buttonExportCSV.setOnClickListener { exportCSV() }
    }

    private fun exportPDF() {
        if (jsonData == null && xmlData == null) {
            Toast.makeText(this, "Chargez les données JSON ou XML d'abord !", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val pdf = PdfDocument()
            val page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
            val canvas = page.canvas
            val paint = android.graphics.Paint()
            paint.textSize = 16f

            // JSON
            jsonData?.let {
                val entreprise = it.getJSONObject("entreprise")
                canvas.drawText("JSON Entreprise: ${entreprise.getString("nom")}", 50f, 50f, paint)
                canvas.drawText("Date rapport: ${entreprise.getString("date_rapport")}", 50f, 80f, paint)
            }

            // XML
            xmlData?.let {
                val entreprise = it.getElementsByTagName("entreprise").item(0) as Element
                canvas.drawText("XML Entreprise: ${entreprise.getElementsByTagName("nom").item(0).textContent}", 50f, 120f, paint)
                canvas.drawText("Date rapport: ${entreprise.getElementsByTagName("date_rapport").item(0).textContent}", 50f, 150f, paint)
            }

            pdf.finishPage(page)

            val downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val file = File(downloads, "rapport.pdf")
            pdf.writeTo(FileOutputStream(file))
            pdf.close()

            Toast.makeText(this, "PDF exporté dans Downloads : ${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Erreur PDF: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun exportCSV() {
        if (jsonData == null && xmlData == null) {
            Toast.makeText(this, "Chargez les données JSON ou XML d'abord !", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val csvBuilder = StringBuilder()
            csvBuilder.append("Source,Nom Entreprise,Date Rapport\n")

            jsonData?.let {
                val entreprise = it.getJSONObject("entreprise")
                csvBuilder.append("JSON,${entreprise.getString("nom")},${entreprise.getString("date_rapport")}\n")
            }

            xmlData?.let {
                val entreprise = it.getElementsByTagName("entreprise").item(0) as Element
                val nom = entreprise.getElementsByTagName("nom").item(0).textContent
                val date = entreprise.getElementsByTagName("date_rapport").item(0).textContent
                csvBuilder.append("XML,$nom,$date\n")
            }

            val downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val file = File(downloads, "rapport.csv")
            file.writeText(csvBuilder.toString())

            Toast.makeText(this, "CSV exporté dans Downloads : ${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Erreur CSV: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
