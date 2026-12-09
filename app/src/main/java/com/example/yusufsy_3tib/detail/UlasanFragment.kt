package com.example.yusufsy_3tib.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.yusufsy_3tib.data.dummy.dataUlasanDestinasi
import com.example.yusufsy_3tib.data.dummy.ulasanDefault
import com.example.yusufsy_3tib.databinding.FragmentDetailUlasanBinding
import com.example.yusufsy_3tib.util.Konstanta

class UlasanFragment : Fragment() {
    private var _binding: FragmentDetailUlasanBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailUlasanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val namaDestinasi = requireActivity().intent.getStringExtra(Konstanta.EXTRA_NAMA) ?: ""
        val daftarUlasan = dataUlasanDestinasi[namaDestinasi] ?: ulasanDefault

        val ulasanAdapter = UlasanAdapter(daftarUlasan) { selectedItem ->
            Toast.makeText(
                requireContext(),
                "Ulasan dari ${selectedItem.namaPengunjung} (${selectedItem.rating})",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.rvUlasan.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = ulasanAdapter
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}