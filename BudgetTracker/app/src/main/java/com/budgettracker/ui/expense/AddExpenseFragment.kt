package com.budgettracker.ui.expense

import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.*
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.budgettracker.data.entity.Expense
import com.budgettracker.databinding.FragmentAddExpenseBinding
import com.budgettracker.viewmodel.BudgetViewModel
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

class AddExpenseFragment : Fragment() {

    private var _b: FragmentAddExpenseBinding? = null
    private val b get() = _b!!
    private val vm: BudgetViewModel by activityViewModels()

    private var selectedDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
    private var startTime = ""
    private var endTime = ""
    private var photoPath: String? = null

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        if (r.resultCode == Activity.RESULT_OK) {
            photoPath?.let {
                b.ivPhoto.setImageURI(Uri.fromFile(File(it)))
                b.ivPhoto.visibility = View.VISIBLE
                b.tvPhotoStatus.text = "✓ Photo captured"
            }
        }
    }
    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            photoPath = it.toString()
            b.ivPhoto.setImageURI(it)
            b.ivPhoto.visibility = View.VISIBLE
            b.tvPhotoStatus.text = "✓ Photo selected"
        }
    }

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentAddExpenseBinding.inflate(i, c, false); return b.root
    }

    override fun onViewCreated(view: View, s: Bundle?) {
        super.onViewCreated(view, s)
        b.tvDate.text = selectedDate

        // Load categories into spinner
        lifecycleScope.launch {
            val cats = vm.categoriesSync()
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, cats.map { it.name })
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            b.spinnerCategory.adapter = adapter
        }

        b.btnPickDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(requireContext(), { _, y, m, d ->
                selectedDate = "%04d-%02d-%02d".format(y, m + 1, d)
                b.tvDate.text = selectedDate
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        b.btnPickStartTime.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(requireContext(), { _, h, m ->
                startTime = "%02d:%02d".format(h, m)
                b.tvStartTime.text = "Start: $startTime"
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
        }

        b.btnPickEndTime.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(requireContext(), { _, h, m ->
                endTime = "%02d:%02d".format(h, m)
                b.tvEndTime.text = "End: $endTime"
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
        }

        b.btnCamera.setOnClickListener { takePicture() }
        b.btnGallery.setOnClickListener { galleryLauncher.launch("image/*") }
        b.btnSave.setOnClickListener { saveExpense() }
        b.btnCancel.setOnClickListener { parentFragmentManager.popBackStack() }
    }

    private fun takePicture() {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val file = File(requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES), "IMG_$stamp.jpg")
        photoPath = file.absolutePath
        val uri = FileProvider.getUriForFile(requireContext(), "${requireContext().packageName}.fileprovider", file)
        cameraLauncher.launch(Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply { putExtra(MediaStore.EXTRA_OUTPUT, uri) })
    }

    private fun saveExpense() {
        val desc = b.etDescription.text.toString().trim()
        val amtStr = b.etAmount.text.toString().trim()
        if (desc.isEmpty() || amtStr.isEmpty()) {
            Toast.makeText(requireContext(), "Description and amount are required", Toast.LENGTH_SHORT).show(); return
        }
        if (startTime.isEmpty() || endTime.isEmpty()) {
            Toast.makeText(requireContext(), "Please select start and end times", Toast.LENGTH_SHORT).show(); return
        }
        val amount = amtStr.toDoubleOrNull() ?: run {
            Toast.makeText(requireContext(), "Invalid amount", Toast.LENGTH_SHORT).show(); return
        }

        lifecycleScope.launch {
            val cats = vm.categoriesSync()
            if (cats.isEmpty()) {
                Toast.makeText(requireContext(), "Please create a category first", Toast.LENGTH_SHORT).show(); return@launch
            }
            val cat = cats[b.spinnerCategory.selectedItemPosition]
            vm.addExpense(Expense(
                userId = vm.getUserId(), categoryId = cat.id,
                amount = amount, date = selectedDate,
                startTime = startTime, endTime = endTime,
                description = desc, photoPath = photoPath
            ))
            Toast.makeText(requireContext(), "Expense saved!", Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
