package com.muellmeister.muellmeister.ui.tonnen
import com.muellmeister.muellmeister.R

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.muellmeister.muellmeister.databinding.FragmentTonnenBinding
import android.widget.ImageView
import androidx.navigation.fragment.findNavController

class TonnenFragment : Fragment() {

    private var _binding: FragmentTonnenBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_tonnen, container, false)

        val imageViewAltkleider: ImageView = view.findViewById(R.id.image_altkleider)
        imageViewAltkleider.setOnClickListener {
            findNavController().navigate(R.id.action_nav_tonnen_to_fragment_altkleider)
        }
        val imageViewBatterien: ImageView = view.findViewById(R.id.image_batterien)
        imageViewBatterien.setOnClickListener {
            findNavController().navigate(R.id.action_nav_tonnen_to_batterienFragment)
        }
        val imageViewBio: ImageView = view.findViewById(R.id.image_bio)
        imageViewBio.setOnClickListener {
            findNavController().navigate(R.id.action_nav_tonnen_to_bioFragment)
        }
        val imageViewElektro: ImageView = view.findViewById(R.id.image_elektro)
        imageViewElektro.setOnClickListener {
            findNavController().navigate(R.id.action_nav_tonnen_to_elektroFragment)
        }
        val imageViewGelb: ImageView = view.findViewById(R.id.image_gelb)
        imageViewGelb.setOnClickListener {
            findNavController().navigate(R.id.action_nav_tonnen_to_gelbFragment)
        }
        val imageViewGlas: ImageView = view.findViewById(R.id.image_glas)
        imageViewGlas.setOnClickListener {
            findNavController().navigate(R.id.action_nav_tonnen_to_glasFragment)
        }
        val imageViewPapier: ImageView = view.findViewById(R.id.image_papier)
        imageViewPapier.setOnClickListener {
            findNavController().navigate(R.id.action_nav_tonnen_to_papierFragment)
        }
        val imageViewMehrweg: ImageView = view.findViewById(R.id.image_mehrweg)
        imageViewMehrweg.setOnClickListener {
            findNavController().navigate(R.id.action_nav_tonnen_to_mehrwegFragment)
        }
        val imageViewRest: ImageView = view.findViewById(R.id.image_rest)
        imageViewRest.setOnClickListener {
            findNavController().navigate(R.id.action_nav_tonnen_to_restFragment)
        }

        return view
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}