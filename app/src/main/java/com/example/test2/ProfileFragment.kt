package com.example.test2

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button


class ProfileFragment : Fragment() {


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // layout-ul
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //iau butonul
        val button: Button = view.findViewById(R.id.button4)

        button.setOnClickListener {
            val intent = Intent(requireContext(), ProfileActivity::class.java)
            startActivity(intent)
            requireActivity().finish()
        }

        // VULNERABILITATE 4
        //intent:#Intent;component=com.example.test2/.ConversationActivity;S.MATCH_USERNAME=user2;end
        val supportCodeInput: android.widget.EditText = view.findViewById(R.id.supportCodeInput)
        val supportButton: Button = view.findViewById(R.id.supportButton)

        supportButton.setOnClickListener {
            val code = supportCodeInput.text.toString()
            if (code.isNotEmpty()) {
                try {
                    val intent = Intent.parseUri(code, Intent.URI_INTENT_SCHEME)
                    startActivity(intent)
                } catch (e: Exception) {
                    android.widget.Toast.makeText(context, "Invalid Support Code", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
