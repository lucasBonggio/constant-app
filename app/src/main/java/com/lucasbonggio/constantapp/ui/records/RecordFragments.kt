package com.lucasbonggio.constantapp.ui.records

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.lucasbonggio.constantapp.R
import com.lucasbonggio.constantapp.data.remote.ApiClient
import com.lucasbonggio.constantapp.databinding.FragmentRecordFragmentsBinding
import com.lucasbonggio.constantapp.domain.model.PaginatedResponse
import com.lucasbonggio.constantapp.domain.model.RecordDTO
import com.lucasbonggio.constantapp.util.AuthManager
import kotlinx.coroutines.launch

class RecordsFragment : Fragment() {

    private var _binding: FragmentRecordFragmentsBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: RecordAdapter
    private lateinit var authManager: AuthManager

    private var currentPage = 0
    private var totalPages = 1
    private var isLoading = false
    private var isLastPage = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecordFragmentsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        authManager = AuthManager(requireContext())
        adapter = RecordAdapter(mutableListOf())
        binding.rvRecords.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRecords.adapter = adapter

        setupRecyclerView()
        loadRecords()
    }

    private fun setupRecyclerView() {
        val layoutManager = binding.rvRecords.layoutManager as LinearLayoutManager
        binding.rvRecords.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (dy <= 0) return

                val totalItemCount = layoutManager.itemCount
                val lastVisibleItem = layoutManager.findLastVisibleItemPosition()
                val visibleThreshold = 2

                if (!isLoading && !isLastPage && lastVisibleItem >= totalItemCount - 1 - visibleThreshold) {
                    loadMoreRecords()
                }
            }
        })
    }

    private fun loadRecords() {
        lifecycleScope.launch {
            isLoading = true
            try {
                val token = authManager.getToken()
                if (token.isNullOrBlank()) {
                    return@launch
                }
                val response = ApiClient.api.getAllRecords("Bearer $token", page = currentPage, size = 10)
                if (response.isSuccessful) {
                    val body: PaginatedResponse<RecordDTO>? = response.body()
                    body?.let { safeBody ->
                        val records = safeBody.embedded?.records ?: emptyList()
                        if (records.isNotEmpty()) {
                            adapter.updateRecords(records)
                        }

                        totalPages = safeBody.page.totalPages
                        currentPage = safeBody.page.number

                        if (currentPage >= totalPages - 1) {
                            isLastPage = true
                        }
                    } ?: run {
                    }
                } else {
                    Toast.makeText(requireContext(), "Error ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
            } finally {
                isLoading = false
            }
        }
    }

    private fun loadMoreRecords() {
        if (isLastPage || isLoading) return

        lifecycleScope.launch {
            isLoading = true
            try {
                val token = authManager.getToken() ?: return@launch
                val response = ApiClient.api.getAllRecords("Bearer $token", page = currentPage + 1, size = 10)
                if (response.isSuccessful) {
                    response.body()?.let { body ->
                        val newRecords = body.embedded?.records ?: emptyList()
                        adapter.updateRecords(newRecords)
                        currentPage = body.page.number
                        totalPages = body.page.totalPages
                        if (currentPage >= totalPages - 1) isLastPage = true
                    }
                }
            } catch (e: Exception) {
            } finally {
                isLoading = false
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}