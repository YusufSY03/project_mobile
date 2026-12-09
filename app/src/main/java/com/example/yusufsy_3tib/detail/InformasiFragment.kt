package com.example.yusufsy_3tib.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.yusufsy_3tib.databinding.FragmentDetailInformasiBinding
import com.example.yusufsy_3tib.util.Konstanta

class InformasiFragment : Fragment() {
    private var _binding: FragmentDetailInformasiBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailInformasiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val deskripsi = requireActivity().intent.getStringExtra(Konstanta.EXTRA_DESKRIPSI)
            ?: "Deskripsi tidak tersedia."

        binding.tvDeskripsi.text = deskripsi
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}