package com.project.kavyam2p1

import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputLayout

class FormAdapter(
    private val formFields: List<FormField>,
    private val listener: FormSubmitListener
) : RecyclerView.Adapter<FormAdapter.FormViewHolder>() {

    private val formData = mutableMapOf<String, String>()

    interface FormSubmitListener {
        fun onFormFieldChanged(field:FormField, value: String)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FormViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(project.kavyam2p1.R.layout.item_form_field, parent, false)
        return FormViewHolder(view)
    }

    override fun onBindViewHolder(holder: FormViewHolder, position: Int) {
        holder.bind(formFields[position])
    }

    override fun getItemCount(): Int = formFields.size

    fun getFormData(): Map<String, String> = formData

    inner class FormViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val labelTextView: TextView = itemView.findViewById(project.kavyam2p1.R.id.labelTextView)
        private val inputEditText: EditText = itemView.findViewById(project.kavyam2p1.R.id.inputEditText)
        private val dropdownSpinner: Spinner = itemView.findViewById(project.kavyam2p1.R.id.dropdownSpinner)
        private val checkbox: CheckBox = itemView.findViewById(project.kavyam2p1.R.id.checkbox)
        private val textInputLayout: TextInputLayout =
            itemView.findViewById(project.kavyam2p1.R.id.textInputLayout)
        private val requiredIndicator: TextView =
            itemView.findViewById(project.kavyam2p1.R.id.requiredIndicator)

        fun bind(field: FormField) {

            labelTextView.text = field.label
            requiredIndicator.visibility =
                if (field.isRequired) View.VISIBLE else View.GONE

            textInputLayout.hint = field.hint
            inputEditText.hint = field.hint

            when (field.fieldType) {

                "text", "email", "number" -> {
                    showTextInput()

                    inputEditText.inputType = when (field.fieldType) {
                        "email" -> android.text.InputType.TYPE_CLASS_TEXT or
                                android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                        "number" -> android.text.InputType.TYPE_CLASS_NUMBER
                        else -> android.text.InputType.TYPE_CLASS_TEXT
                    }

                    inputEditText.setText(field.defaultValue ?: "")

                    inputEditText.addTextChangedListener(object : TextWatcher {
                        override fun beforeTextChanged(
                            s: CharSequence?, start: Int, count: Int, after: Int
                        ) {}

                        override fun onTextChanged(
                            s: CharSequence?, start: Int, before: Int, count: Int
                        ) {}

                        override fun afterTextChanged(s: Editable?) {
                            val value = s.toString()
                            formData[field.label] = value
                            listener.onFormFieldChanged(field, value)
                        }
                    })
                }

                "dropdown" -> {
                    showDropdown()

                    val options = field.options ?: emptyList()

                    val adapter = ArrayAdapter(
                        itemView.context,
                        android.R.layout.simple_spinner_item,
                        options
                    )
                    adapter.setDropDownViewResource(
                        android.R.layout.simple_spinner_dropdown_item
                    )
                    dropdownSpinner.adapter = adapter

                    dropdownSpinner.onItemSelectedListener =
                        object : AdapterView.OnItemSelectedListener {
                            override fun onItemSelected(
                                parent: AdapterView<*>?,
                                view: View?,
                                position: Int,
                                id: Long
                            ) {
                                val value = options[position]
                                formData[field.label] = value
                                listener.onFormFieldChanged(field, value)
                            }

                            override fun onNothingSelected(parent: AdapterView<*>?) {}
                        }
                }

                "checkbox" -> {
                    showCheckbox()

                    checkbox.text = field.label
                    checkbox.isChecked = field.defaultValue?.toBoolean() ?: false

                    checkbox.setOnCheckedChangeListener { _, isChecked ->
                        val value = isChecked.toString()
                        formData[field.label] = value
                        listener.onFormFieldChanged(field, value)
                    }
                }
            }
        }

        private fun showTextInput() {
            inputEditText.visibility = View.VISIBLE
            textInputLayout.visibility = View.VISIBLE
            dropdownSpinner.visibility = View.GONE
            checkbox.visibility = View.GONE
        }

        private fun showDropdown() {
            inputEditText.visibility = View.GONE
            textInputLayout.visibility = View.GONE
            dropdownSpinner.visibility = View.VISIBLE
            checkbox.visibility = View.GONE
        }

        private fun showCheckbox() {
            inputEditText.visibility = View.GONE
            textInputLayout.visibility = View.GONE
            dropdownSpinner.visibility = View.GONE
            checkbox.visibility = View.VISIBLE
        }
    }
}
