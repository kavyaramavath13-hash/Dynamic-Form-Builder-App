package com.project.kavyam2p1

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.project.kavyam2p1.FormAdapter
import com.project.kavyam2p1.FormField

class MainActivity : AppCompatActivity(),com.project.kavyam2p1.FormAdapter.FormSubmitListener {

    private lateinit var formAdapter: com.project.kavyam2p1.FormAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var submitButton: Button
    private lateinit var resultTextView: TextView
    private val formFields = mutableListOf<FormField>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(project.kavyam2p1.R.layout.activity_main)

        // Initialize views
        recyclerView = findViewById(project.kavyam2p1.R.id.formRecyclerView)
        submitButton = findViewById(project.kavyam2p1.R.id.submitButton)
        resultTextView = findViewById(project.kavyam2p1.R.id.resultTextView)

        setupRecyclerView()
        loadFormConfiguration()
        setupSubmitButton()
    }

    private fun setupRecyclerView() {
        formAdapter = FormAdapter(formFields, this)
        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = formAdapter
            setHasFixedSize(true)
        }
    }

    private fun loadFormConfiguration() {
        try {
            val jsonString = assets.open("form_config.json").bufferedReader().use { it.readText() }
            val type = object : TypeToken<List<FormField>>() {}.type
            val fields = Gson().fromJson<List<FormField>>(jsonString, type)

            formFields.clear()
            formFields.addAll(fields)
            formAdapter.notifyDataSetChanged()

        } catch (e: Exception) {
            Toast.makeText(this, "Error loading form configuration: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }

    private fun setupSubmitButton() {
        submitButton.setOnClickListener {
            validateAndSubmitForm()
        }
    }

    private fun validateAndSubmitForm() {
        val formData = formAdapter.getFormData()

        for (field in formFields) {
            val value = formData[field.fieldId] ?: ""

            if (field.isRequired && value.isBlank()) {
                Toast.makeText(
                    this,
                    "${field.label} is required",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
        }

        // Display results
        val jsonData = Gson().toJson(formData)
        resultTextView.text = "Form Data:\n$jsonData"
        resultTextView.visibility = android.view.View.VISIBLE
    }

    override fun onFormFieldChanged(field: FormField, value: String) {
        // Handle individual field changes
    }
}
