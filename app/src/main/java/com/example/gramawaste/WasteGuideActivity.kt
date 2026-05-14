package com.example.gramawaste

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.gramawaste.databinding.ActivityGuideBinding

class WasteGuideActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityGuideBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnDone.setOnClickListener { finish() }
    }
}
