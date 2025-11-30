package com.muellmeister.muellmeister

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import com.journeyapps.barcodescanner.camera.CameraManager
import com.journeyapps.barcodescanner.camera.CameraSettings
import android.content.Context

class ScannerFragment : Fragment() {

    private lateinit var barcodeView: DecoratedBarcodeView
    private val CAMERA_PERMISSION_REQUEST_CODE = 1001 // Arbitrary number
    var ean = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_scanner, container, false)
        clearBarcodeFromSharedPreferences()


        barcodeView = view.findViewById(R.id.barcode_scanner)
        checkCameraPermission()

        return view
    }

    private fun checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.CAMERA),
                CAMERA_PERMISSION_REQUEST_CODE
            )
        } else {
            initializeCamera()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, initialize your scanner here
                initializeCamera()
            } else {
                // Permission denied, show a message or request again
                Toast.makeText(requireContext(), "Camera permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun initializeCamera() {
        val cameraManager = CameraManager(requireContext())
        val cameraSettings = CameraSettings()
        barcodeView.barcodeView.cameraSettings = cameraSettings
        barcodeView.initializeFromIntent(requireActivity().intent)
        barcodeView.decodeSingle { barcodeResult ->
            handleBarcodeResult(barcodeResult)
        }
    }

    private fun handleBarcodeResult(barcodeResult: BarcodeResult) {
        ean = barcodeResult.text
      //  Toast.makeText(requireContext(), "Barcode: ${ean}", Toast.LENGTH_SHORT).show()
        saveBarcode(ean)
        findNavController().navigate(R.id.action_nav_scanner_to_resultFragment)
    }

    private fun saveBarcode(barcode: String) {
       // val sharedPref = activity?.getPreferences("MyPrefs",Context.MODE_PRIVATE) ?: return
        val sharedPreferences = requireActivity().getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
        with (sharedPreferences.edit()) {
            putString("barcode", barcode)
            apply()
        }
    }
    override fun onResume() {
        super.onResume()
        barcodeView.resume()
    }

    override fun onPause() {
        super.onPause()
        barcodeView.pause()
    }

    private fun clearBarcodeFromSharedPreferences() {
       // val sharedPref = activity?.getPreferences(Context.MODE_PRIVATE) ?: return
        val sharedPreferences = requireActivity().getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
        with(sharedPreferences.edit()) {
            remove("barcode")
            remove("apiresponse")
            apply()
        }
    }
}
