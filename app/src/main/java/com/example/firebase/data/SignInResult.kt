package com.example.firebase.data

import com.example.firebase.data.model.UserData

data class SignInResult(
    val data: UserData?,
    val errorMessage: String?
)