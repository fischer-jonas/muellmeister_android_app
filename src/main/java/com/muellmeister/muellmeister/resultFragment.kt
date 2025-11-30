package com.muellmeister.muellmeister

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.content.Context
import okhttp3.*
import java.io.IOException
import java.util.concurrent.TimeUnit
import android.content.SharedPreferences
import android.widget.Button
import android.widget.ImageView
import androidx.navigation.fragment.findNavController
import android.util.Log
import android.os.Handler
import android.os.Looper


class resultFragment : Fragment() {

    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }
    override fun onDestroyView() {
        super.onDestroyView()
        clearBarcodeFromSharedPreferences()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_result, container, false)

        val textView_ean: TextView = view.findViewById(R.id.textView_ean)
        val textView_api: TextView = view.findViewById(R.id.textView_api)
        val textViewEntsorgung: TextView = view.findViewById(R.id.textView_entsorgung_info)
        val textViewVerpackung: TextView = view.findViewById(R.id.textView_verpackung_info)

        sharedPreferences = requireActivity().getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
        var barcode = sharedPreferences.getString("barcode", "No Barcode Found")

        val buttonScanNeu: Button = view.findViewById(R.id.button_scanneu)
        buttonScanNeu.setOnClickListener {
            clearBarcodeFromSharedPreferences()
            findNavController().navigate(R.id.action_resultFragment_to_nav_scanner)
        }

        textView_ean.text = "Barcode: $barcode"
        Log.d("barcode", "Value is: $barcode")
        barcode = barcode ?: "Default Wert"

        // Hier wird die API-Anfrage gemacht und die TextViews werden aktualisiert,
        // sobald die Antwort zurückgegeben wird

        makeAPIRequest( barcode, sharedPreferences ) { apiResponse ->
            if (apiResponse == "Fehler") {
                textView_api.text = "Fehler"
                return@makeAPIRequest
            }

            val productInfo = parseProductInfo(apiResponse)
            Log.d("productInfo.detailname", "Value is: ${productInfo.detailName}")

            val produktname = getString(R.string.produktname)
            val fehlerstring = getString(R.string.fehlerstring)
            val fehlerstring2 = getString(R.string.fehlerstring2)
            if (productInfo.error != 0) {
                textView_api.text = "$fehlerstring ${productInfo.error} $fehlerstring2" // Fehler error ist aufgetreten
            }
           /* else if (productInfo.error == 5){
                makeAPIRequest(userid2, barcode, sharedPreferences ) { apiResponse ->
                    if (apiResponse == "Fehler") {
                        textView_api.text = "Fehler"
                        return@makeAPIRequest
                    }
                }

            }

            */
            else if (productInfo.name.isNullOrEmpty() && productInfo.description.isNullOrEmpty() && productInfo.detailName.isNullOrEmpty()) {
                textView_api.text = getString(R.string.nicht_gefunden)//"Das ist Produkt konnte leider nicht gefunden werden, sorry!"
                textViewEntsorgung.text = ""
                textViewVerpackung.text = ""
            } else {
                if (productInfo.name != null) {
                    textView_api.text = "$produktname ${productInfo.name}"
                } else if (productInfo.detailName != null) {
                    textView_api.text = "$produktname ${productInfo.detailName}"
                } else {
                    textView_api.text = "$produktname ${productInfo.description}"
                }
                textViewEntsorgung.text = ""
                textViewVerpackung.text = ""
            }

            if (productInfo.pack == 0) {
                textViewEntsorgung.text = getString(R.string.keineverpackung)//"Leider wurde keine Information über die Verpackung gefunden."
                textViewVerpackung.text = ""
            } else {
                val packagingInfo = decodePackagingFlags(productInfo.pack)

                val entsorgungList = getrecycleInfoList(packagingInfo)
                val entsorgungsstring = getString(R.string.entsorgungsstring)
                val entsorgungStringBuilder = StringBuilder() //"\nEntsorge die Verpackung hier:\n"
                for (entsorgung in entsorgungList) {
                    if (entsorgung.second) {
                        entsorgungStringBuilder.append("${entsorgung.first}\n")
                    }
                }
                textViewEntsorgung.text = entsorgungStringBuilder.toString()

                val verpackungList = getverpackungsgradInfoList(packagingInfo)

                val verpackungsstring = getString(R.string.verpackungsstring)
                val verpackungStringBuilder = StringBuilder() //"\nSo wird die Verpackung eingestuft:\n"
                for (verpackung in verpackungList) {
                    if (verpackung.second) {
                        verpackungStringBuilder.append("${verpackung.first}\n")
                    }
                }
                textViewVerpackung.text = verpackungStringBuilder.toString()

                val resultImageView: ImageView = view.findViewById(R.id.resultImageView)
                val packagingImageId = getPackagingImage(packagingInfo)
                val packaginglink = getPackagingLink(packagingInfo)
                if (packagingImageId != 0) {
                    resultImageView.setImageResource(packagingImageId)
                    resultImageView.setOnClickListener {
                        val action = packaginglink
                        action?.let { navAction ->
                            findNavController().navigate(navAction)
                        }
                    }
                } else {
                    // Wenn kein passendes Bild gefunden wurde, ein Standardbild setzen oder eine Fehlermeldung anzeigen
                    resultImageView.setImageResource(R.drawable.logo)
                }
            }
        }

        return view
    }
    fun makeAPIRequest(barcode: String, sharedPreferences: SharedPreferences, callback: (String) -> Unit) {
        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        val userid = "ADD your API key and remove the following line"
        val userid = "400000000"
        val url = "https://opengtindb.org/?ean=$barcode&cmd=query&queryid=$userid"

        val request = Request.Builder()
            .url(url)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                e.printStackTrace()
                val errorMessage = "Fehler"
                Handler(Looper.getMainLooper()).post {
                    callback(errorMessage)
                }
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    val responseBody = response.body?.string()
                    Log.d("responseBody", "Value is: $responseBody")
                    if (responseBody?.contains("error=5") == true) {
                        // Wenn API-Antwort Fehlercode 5 enthält, Request mit userid2 erneut ausführen
                        val url2 = "https://opengtindb.org/?ean=$barcode&cmd=query&queryid=$userid2"
                        val request2 = Request.Builder()
                            .url(url2)
                            .build()
                        client.newCall(request2).enqueue(object : Callback {
                            override fun onFailure(call: Call, e: IOException) {
                                e.printStackTrace()
                                val errorMessage = "Fehler"
                                Handler(Looper.getMainLooper()).post {
                                    callback(errorMessage)
                                }
                            }

                            override fun onResponse(call: Call, response: Response) {
                                if (response.isSuccessful) {
                                    val responseBody2 = response.body?.string()
                                    Log.d("responseBody2", "Value is: $responseBody2")
                                    Handler(Looper.getMainLooper()).post {
                                        callback(responseBody2 ?: "")
                                    }
                                } else {
                                    Log.d("responseBody2","API Request failed: ${response.code}")
                                    val errorMessage = "Fehler"
                                    Handler(Looper.getMainLooper()).post {
                                        callback(errorMessage)
                                    }
                                }
                            }
                        })
                    } else {
                        // Kein Fehlercode 5 in der API-Antwort, Callback aufrufen mit ursprünglicher Antwort
                        Handler(Looper.getMainLooper()).post {
                            callback(responseBody ?: "")
                        }
                    }
                } else {
                    Log.d("responseBody","API Request failed: ${response.code}")
                    val errorMessage = "Fehler"
                    Handler(Looper.getMainLooper()).post {
                        callback(errorMessage)
                    }
                }
            }
        })
    }



    fun saveApiResponseToSharedPreferences(apiResponse: String?, sharedPreferences: SharedPreferences) {
        // Speichere die API-Antwort in den SharedPreferences
        with(sharedPreferences.edit()) {
            putString("apiResponse", apiResponse)
            apply()
        }
    }

    fun parseProductInfo(apiResponse: String): ProductInfo {
        val lines = apiResponse.trim().split(Regex("[\n,]"))
        val infoMap = mutableMapOf<String, String>()

        for (line in lines) {
            val parts = line.split("=")
            if (parts.size == 2) {
                infoMap[parts[0].trim()] = parts[1].trim()
            }
        }

        return ProductInfo(
            error = infoMap["error"]?.toIntOrNull() ?: 0,
            asin = infoMap["asin"] ?: "",
            name = infoMap["name"] ?: "",
            detailName = infoMap["detailname"] ?: "",
            vendor = infoMap["vendor"] ?: "",
            mainCategory = infoMap["maincat"] ?: "",
            subCategory = infoMap["subcat"] ?: "",
            mainCategoryNumber = infoMap["maincatnum"]?.toIntOrNull() ?: 0,
            subCategoryNumber = infoMap["subcatnum"]?.toIntOrNull() ?: 0,
            contents = infoMap["contents"]?.toIntOrNull() ?: 0,
            pack = infoMap["pack"]?.toIntOrNull() ?: 0,
            origin = infoMap["origin"] ?: "",
            description = infoMap["descr"] ?: "",
            nameEn = infoMap["name_en"] ?: "",
            detailNameEn = infoMap["detailname_en"] ?: "",
            descriptionEn = infoMap["descr_en"] ?: "",
            validated = infoMap["validated"] ?: ""
        )
    }
    fun decodePackagingFlags(pack: Int): PackagingInfo {
        val plastic = (pack and 1) != 0
        val composite = (pack and 2) != 0
        val paper = (pack and 4) != 0
        val glass = (pack and 8) != 0
        val metal = (pack and 16) != 0
        val unpacked = (pack and 32) != 0
        val plasticFree = (pack and 64) != 0
        val overlyPackaged = (pack and 128) != 0
        val appropriatelyPackaged = (pack and 256) != 0
        val reusablePackaging = (pack and 512) != 0

        return PackagingInfo(plastic, composite, paper, glass, metal, unpacked, plasticFree, overlyPackaged, appropriatelyPackaged, reusablePackaging)
    }

    private fun getPackagingInfoList(pack: PackagingInfo): List<Pair<String, Boolean>> {
        return listOf(
            getString(R.string.plastik) to pack.plastic,
            getString(R.string.verbundmaterial) to pack.composite,
            getString(R.string.papier2) to pack.paper,
            getString(R.string.glas2) to pack.glass,
            getString(R.string.metall) to pack.metal,
            getString(R.string.unverpackt) to pack.unpacked,
            getString(R.string.plastikfrei) to pack.plasticFree,
            getString(R.string.starkverpackt) to pack.overlyPackaged,
            getString(R.string.angemessenverpackt) to pack.appropriatelyPackaged,
            getString(R.string.mehrweg) to pack.reusablePackaging
        )
    }

    private fun getrecycleInfoList(pack: PackagingInfo): List<Pair<String, Boolean>> {
        return listOf(
            getString(R.string.gelb) to pack.plastic,
            getString(R.string.rest) to pack.composite,
            getString(R.string.papier) to pack.paper,
            getString(R.string.glas) to pack.glass,
            getString(R.string.rest) to pack.metal,
            getString(R.string.mehrweg) to pack.reusablePackaging
        )
    }
    private fun getverpackungsgradInfoList(pack: PackagingInfo): List<Pair<String, Boolean>> {
        return listOf(
            getString(R.string.unverpackt) to pack.unpacked,
            getString(R.string.plastikfrei) to pack.plasticFree,
            getString(R.string.starkverpackt) to pack.overlyPackaged,
            getString(R.string.angemessenverpackt) to pack.appropriatelyPackaged,
        )
    }
    private fun getPackagingImage(packagingInfo: PackagingInfo): Int {
        // Annahme: Die Bilder sind als Ressourcen mit den Namen "packaging_*" gespeichert
        val imageName = when {
            packagingInfo.plastic -> "gelb"
            packagingInfo.composite -> "rest"
            packagingInfo.paper -> "papier"
            packagingInfo.glass -> "glas"
            packagingInfo.metal -> "rest"
            packagingInfo.reusablePackaging -> "Mehrweg"
            else -> "logo"
        }
        return resources.getIdentifier(imageName, "drawable", requireContext().packageName)
    }
    private fun getPackagingLink(packagingInfo: PackagingInfo): Int {
        val link = when {
            packagingInfo.plastic -> R.id.action_resultFragment_to_gelbFragment
            packagingInfo.composite -> R.id.action_resultFragment_to_restFragment
            packagingInfo.paper -> R.id.action_resultFragment_to_papierFragment
            packagingInfo.glass -> R.id.action_resultFragment_to_glasFragment
            packagingInfo.metal ->  R.id.action_resultFragment_to_restFragment
            packagingInfo.reusablePackaging -> R.id.action_resultFragment_to_restFragment //TODO: change to mehrweg
            else -> R.id.action_resultFragment_to_nav_tonnen
        }
        return link
    }
    private fun clearBarcodeFromSharedPreferences() {
        val sharedPref = activity?.getPreferences(Context.MODE_PRIVATE) ?: return
        with(sharedPref.edit()) {
            remove("barcode")
            remove("apiResponse")
            apply()
        }
    }



}